package college.task.plugins

import at.favre.lib.crypto.bcrypt.BCrypt
import college.task.models.*
import college.task.models.BlacklistedTokens
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import io.ktor.server.application.*

fun Application.configureDatabase() {
    Database.connect("jdbc:sqlite:database.db", driver = "org.sqlite.JDBC")

    transaction {
        SchemaUtils.create(Users, Products, Orders, OrderProducts, BlacklistedTokens)

        if (Users.selectAll().empty()) {
            val hashedPassword = BCrypt.withDefaults().hashToString(12, "admin123".toCharArray())
            Users.insert {
                it[name] = "Admin User"
                it[email] = "admin@example.com"
                it[password] = hashedPassword
            }
        }
    }
}