package com.example.service

import com.example.auth.JwtConfig
import com.example.auth.TokenBlackList
import com.example.dto.AuthResponse
import com.example.dto.ForgotPasswordRequest
import com.example.dto.LoginRequest
import com.example.dto.LogoutRequest
import com.example.dto.RefreshRequest
import com.example.dto.RegisterRequest
import com.example.dto.ResetPasswordRequest
import com.example.dto.UserSummary
import com.example.dto.VerifyEmailRequest
import com.example.email.EmailService
import com.example.exceptions.ConflictException
import com.example.exceptions.ForbiddenException
import com.example.exceptions.UnauthorizedException
import com.example.exceptions.ValidationException
import com.example.model.User
import com.example.model.VerificationTokenType
import com.example.repository.RefreshTokenRepo
import com.example.repository.UserRepo
import com.example.repository.VerificationTokenRepo
import com.example.utils.TokenGenerator
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import org.mindrot.jbcrypt.BCrypt
import java.time.Year
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours

class AuthService(private val userRepo: UserRepo, private val refreshTokenRepo: RefreshTokenRepo, private val verificationTokenRepo: VerificationTokenRepo, private val emailService: EmailService) {

    suspend fun register(request: RegisterRequest){
        if (request.name.isBlank()) throw ValidationException("Name can not be empty!")
        if (request.name.length < 2) throw ValidationException("Name must be at least 2 characters long!")
        if (request.email.isBlank()) throw ValidationException("Email can not be blank!")
        if (!request.email.contains('@')) throw ValidationException("Invalid Email format!")
        if (request.password.isBlank()) throw ValidationException("Password can not be blank!")
        if (request.password.length  < 8) throw ValidationException("Password must be at least 8 characters long!")
        val emailExists = userRepo.checkEmailExists(request.email)
        if (emailExists) throw ConflictException("Email is already registered, use another email!")
        val membershipNumber = generateMembershipNumber()
        val hashedPassword = BCrypt.hashpw(request.password, BCrypt.gensalt())
        val user = userRepo.create(
            name = request.name,
            email = request.email.trim().lowercase(),
            password = hashedPassword,
            membershipNumber = membershipNumber
        )
        sendVerificationEmail(user)
    }
    suspend fun verifyEmail(request: VerifyEmailRequest){
        if (request.token.isBlank()) throw ValidationException("Token can not be blank!")
        val tokenHash = TokenGenerator.sha256(request.token)
        val dbRecord = verificationTokenRepo.findByValidHashAndType(
            tokenType = VerificationTokenType.EMAIL_VERIFICATION,
            tokenHash = tokenHash
        ) ?: throw ValidationException("Invalid or expired Token!")
        verificationTokenRepo.markTokenUsed(dbRecord.id)
        userRepo.markVerified(dbRecord.userId)

    }

    suspend fun login(request: LoginRequest): AuthResponse {
        if (request.email.isBlank()) throw ValidationException("Email can not be blank!")
        if (!request.email.contains('@')) throw ValidationException("Invalid email format!")
        if (request.password.isBlank()) throw ValidationException("Password can not be blank!")
        if (request.password.length < 8) throw ValidationException("Password must be at least 8 characters long!")
        val user = userRepo.findByEmail(request.email) ?: throw ValidationException("Invalid email or password!")
        val validPassword = BCrypt.checkpw(request.password, user.password)
        if (!validPassword) throw ValidationException("Invalid email or password!")
        if (!user.isActive) throw ForbiddenException("Your account has been deactivated, please contact the library administrator!")
        if (!user.isEmailVerified) throw ForbiddenException("Please verify your email before logging in!")
       return issueTokenPair(user)
    }

    suspend fun refresh(request: RefreshRequest): AuthResponse{
        if (request.refreshToken.isBlank()) throw ValidationException("Refresh Token can not be blank!")
        val tokenHash = TokenGenerator.sha256(request.refreshToken)
        val dbRecord = refreshTokenRepo.findByValidHash(tokenHash) ?: throw ValidationException("Invalid or expired token!")
        val user = userRepo.findById(dbRecord.userId) ?: throw UnauthorizedException("User not found!")
        if (!user.isActive) throw ForbiddenException("Your account has been deactivated!")
        return issueTokenPair(user)
    }
    suspend fun logout(request: LogoutRequest, accessTokenJti: String? , accessTokenExpiresAtMillis: Long? ){
        if (request.refreshToken.isBlank()) throw ValidationException("Refresh Token can not be blank!")
        val tokenHash = TokenGenerator.sha256(request.refreshToken)
        refreshTokenRepo.revokeByHash(tokenHash)
        if (accessTokenJti != null && accessTokenExpiresAtMillis != null)
            TokenBlackList.add(accessTokenJti, accessTokenExpiresAtMillis)

    }
    suspend fun forgotPassword(request: ForgotPasswordRequest){
        if (request.email.isBlank()) throw ValidationException("Email can not be blank!")
        val user = userRepo.findByEmail(request.email.trim().lowercase()) ?: return
        sendPasswordResetEmail(user)
    }

    suspend fun resetPassword(request: ResetPasswordRequest){
        if (request.token.isBlank()) throw ValidationException("Reset password token can not be blank!")
        if (request.newPassword.isBlank()) throw ValidationException("Password can not be blank!")
        if (request.newPassword.length < 8) throw ValidationException("Password must be at least 8 characters long!")
        val tokenHash = TokenGenerator.sha256(request.token)
        val dbRecord = verificationTokenRepo.findByValidHashAndType(tokenHash = tokenHash, tokenType = VerificationTokenType.PASSWORD_RESET) ?: throw ValidationException("Invalid or expired token!")
        val user = userRepo.findById(dbRecord.userId) ?: throw UnauthorizedException("User Not Found!")
        verificationTokenRepo.create(
            userId = user.id,
            tokenHash = tokenHash,
            tokenType = VerificationTokenType.PASSWORD_RESET,
            expiresAt = Clock.System.now().plus(1.hours)
        )
        userRepo.updatePassword(
            userId = user.id,
            password = request.newPassword
        )
        verificationTokenRepo.markTokenUsed(dbRecord.id)
        refreshTokenRepo.revokeAllForUser(user.id)
    }


//    helper methods
private suspend fun generateMembershipNumber(): String {
    val membershipSequence = userRepo.nextMembershipSequence()
    val year = Year.now().value
    val membershipNumber = "LIB-$year-" + membershipSequence.toString().padStart(5, '0')
    return membershipNumber
}

    private suspend fun sendVerificationEmail(user: User){
        val rawToken = TokenGenerator.generateSecureToken()
        val tokenHash = TokenGenerator.sha256(rawToken)
        val expiresAt = Clock.System.now() + 24.hours

        verificationTokenRepo.create(
            userId = user.id,
            tokenHash = tokenHash,
            tokenType = VerificationTokenType.EMAIL_VERIFICATION,
            expiresAt = expiresAt
        )

        emailService.sendVerificationEmail(
            to = user.email,
            name = user.name,
            token = rawToken
        )
    }

    private suspend fun issueTokenPair(user: User): AuthResponse{
        val accessToken = JwtConfig.generateAccessToken(
            userId = user.id,
            role = user.role
        )
        val refreshToken = TokenGenerator.generateSecureToken()
        val refreshTokenHash = TokenGenerator.sha256(refreshToken)
        val refreshTokenExpiresAt = Clock.System.now().plus(JwtConfig.refreshTokenExpiresIn, DateTimeUnit.MILLISECOND)
        refreshTokenRepo.create(
            userId = user.id,
            tokenHash = refreshTokenHash,
            expiresAt = refreshTokenExpiresAt
        )
        val userSummary = UserSummary(
            id = user.id,
            name = user.name,
            email = user.email,
            role = user.role,
            membershipNumber = user.membershipNumber
        )
        return AuthResponse(
            accessToken = accessToken,
            refreshToken = refreshToken,
            user = userSummary
        )

    }

    private suspend fun sendPasswordResetEmail(user: User){
        val rawToken  = TokenGenerator.generateSecureToken()
        val tokenHash = TokenGenerator.sha256(rawToken)
        val tokenExpiresAt = Clock.System.now().plus(1.hours)
        verificationTokenRepo.create(
            userId = user.id,
            tokenHash = tokenHash,
            tokenType = VerificationTokenType.PASSWORD_RESET,
            expiresAt = tokenExpiresAt
        )
        emailService.sendPasswordResetEmail(
            to = user.email,
            name = user.name,
            token = rawToken
        )
    }
}