package college.task.services

import at.favre.lib.crypto.bcrypt.BCrypt
import college.task.auth.JwtConfig
import college.task.models.Users
import college.task.routes.dto.AuthResponse
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.transaction
import java.util.*

class AuthService {

    fun authenticateUser(email: String, password: String): Int? {
        return transaction {
            Users.select { Users.email eq email }.singleOrNull()?.let { user ->
                val passwordValid = BCrypt.verifyer()
                    .verify(password.toCharArray(), user[Users.password])
                    .verified

                if (passwordValid) user[Users.id] else null
            }
        }
    }

    fun validateRefreshToken(refreshToken: String): Int? {
        val parts = refreshToken.split(":")
        if (parts.size != 2) return null

        val userId = parts[0].toIntOrNull() ?: return null

        return transaction {
            Users.select { Users.id eq userId }.singleOrNull()?.let { user ->
                userId
            }
        }
    }

    fun generateTokens(userId: Int): AuthResponse {
        val accessToken = JwtConfig.makeToken(userId)
        val refreshToken = "$userId:${UUID.randomUUID()}"

        return AuthResponse(
            access_token = accessToken,
            refresh_token = refreshToken
        )
    }

    fun userExists(userId: Int): Boolean {
        return transaction {
            Users.select { Users.id eq userId }.singleOrNull() != null
        }
    }
}