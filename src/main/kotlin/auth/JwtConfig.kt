package college.task.auth

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.application.*
import java.util.*

object JwtConfig {
    const val SECRET = "secret-key"
    const val ISSUER = "college-task-api"
    const val AUDIENCE = "postman-client"
    const val REALM = "College Task API"

    private val algorithm = Algorithm.HMAC256(SECRET)

    fun makeToken(userId: Int): String {
        return JWT.create()
            .withIssuer(ISSUER)
            .withAudience(AUDIENCE)
            .withClaim("userId", userId)
            .withExpiresAt(Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000)) // 24 часа
            .sign(algorithm)
    }

    fun verifyToken(token: String): Int? {
        return try {
            val verifier = JWT.require(algorithm)
                .withIssuer(ISSUER)
                .withAudience(AUDIENCE)
                .build()

            val decoded = verifier.verify(token.replace("Bearer ", ""))
            decoded.getClaim("userId").asInt()
        } catch (e: Exception) {
            null
        }
    }
}