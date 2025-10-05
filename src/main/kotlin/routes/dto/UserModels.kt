package college.task.routes.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateUserRequest(val name: String, val email: String, val password: String)

@Serializable
data class UpdateUserRequest(val name: String?, val email: String?)

@Serializable
data class UserResponse(val id: Int, val name: String, val email: String, val createdAt: String)

@Serializable
data class PaginatedUsersResponse(
    val users: List<UserResponse>,
    val page: Int,
    val limit: Int,
    val total: Int
)