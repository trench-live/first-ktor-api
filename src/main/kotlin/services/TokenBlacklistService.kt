package college.task.services

import college.task.models.BlacklistedTokens
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.transaction

class TokenBlacklistService {

    fun addToBlacklist(token: String) {
        transaction {
            val expiresAt = System.currentTimeMillis() + 24 * 60 * 60 * 1000

            try {
                BlacklistedTokens.insert {
                    it[BlacklistedTokens.token] = token
                    it[BlacklistedTokens.expiresAt] = expiresAt
                }
            } catch (e: Exception) {
                // Token already blacklisted, ignore
            }
        }
    }

    fun isTokenBlacklisted(token: String): Boolean {
        return transaction {
            BlacklistedTokens.select { BlacklistedTokens.token eq token }.singleOrNull() != null
        }
    }
}