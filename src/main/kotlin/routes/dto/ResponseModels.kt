package college.task.routes.dto

import io.swagger.v3.oas.annotations.media.Schema
import kotlinx.serialization.Serializable

@Serializable
@Schema(description = "Generic message response")
data class MessageResponse(
    @Schema(description = "Response message", example = "Operation completed successfully")
    val message: String
)

@Serializable
data class ErrorResponse(
    val error: String,
    val details: String? = null
)

@Serializable
data class PaginatedResponse<T>(
    val data: List<T>,
    val total: Int,
    val page: Int,
    val pageSize: Int
)