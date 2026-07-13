package com.example.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.config.ApplicationConfig
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.v1.jdbc.Database

object DatabaseFactory {
    fun init(config: ApplicationConfig){
        val dbConfig = config.config("storage")
        val hikariConfig = HikariConfig().apply {
            driverClassName = dbConfig.property("driverClassName").getString()
            username = dbConfig.property("username").getString()
            password = dbConfig.property("password").getString()
            jdbcUrl = dbConfig.property("jdbcUrl").getString()
            maximumPoolSize = 10
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }
        val hikariDataSource = HikariDataSource(hikariConfig)
        runMigrations(hikariDataSource)
        Database.connect(hikariDataSource)
    }

    private fun runMigrations(dataSource: HikariDataSource){
        Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .baselineOnMigrate(true)
            .load()
            .migrate()
    }
}