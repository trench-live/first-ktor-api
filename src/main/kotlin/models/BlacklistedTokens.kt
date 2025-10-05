package college.task.models

import org.jetbrains.exposed.sql.Table

object BlacklistedTokens : Table("blacklisted_tokens") {
    val token = varchar("token", 500).uniqueIndex()
    val expiresAt = long("expires_at")
}