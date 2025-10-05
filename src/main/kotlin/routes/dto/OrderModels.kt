package college.task.routes.dto

import kotlinx.serialization.Serializable

@Serializable
data class OrderItemRequest(val productId: Int, val quantity: Int)

@Serializable
data class CreateOrderRequest(val items: List<OrderItemRequest>)

@Serializable
data class UpdateOrderRequest(val items: List<OrderItemRequest>?)

@Serializable
data class OrderItemResponse(
    val productId: Int,
    val name: String,
    val quantity: Int,
    val price: Double
)

@Serializable
data class OrderResponse(
    val id: Int,
    val userId: Int,
    val totalPrice: Double,
    val items: List<OrderItemResponse>,
    val createdAt: String
)