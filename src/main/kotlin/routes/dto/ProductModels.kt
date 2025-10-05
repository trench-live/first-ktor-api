package college.task.routes.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateProductRequest(val name: String, val description: String, val price: Double)

@Serializable
data class UpdateProductRequest(val name: String?, val description: String?, val price: Double?)

@Serializable
data class ProductResponse(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val createdAt: String
)