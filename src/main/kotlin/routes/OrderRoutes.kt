package college.task.routes

import college.task.routes.dto.CreateOrderRequest
import college.task.routes.dto.MessageResponse
import college.task.routes.dto.UpdateOrderRequest
import college.task.routes.messages.Messages.INVALID_ORDER_ID
import college.task.routes.messages.Messages.INVALID_REQUEST
import college.task.routes.messages.Messages.ORDER_DELETED
import college.task.routes.messages.Messages.ORDER_MUST_CONTAIN_ITEMS
import college.task.routes.messages.Messages.ORDER_NOT_FOUND
import college.task.services.OrderService
import college.task.utils.AuthHelpers
import college.task.utils.RequestHelpers
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.orderRoutes(
    orderService: OrderService = OrderService()
) {
    route("/orders") {
        authenticate("auth-jwt") {
            post {
                handleCreateOrder(call, orderService)
            }

            get {
                handleGetUserOrders(call, orderService)
            }

            get("/{id}") {
                handleGetOrderById(call, orderService)
            }

            put("/{id}") {
                handleUpdateOrder(call, orderService)
            }

            delete("/{id}") {
                handleDeleteOrder(call, orderService)
            }
        }
    }
}

private suspend fun handleCreateOrder(call: ApplicationCall, orderService: OrderService) {
    try {
        val userId = AuthHelpers.getUserIdFromPrincipal(call)
        if (AuthHelpers.respondIfUnauthorized(call, userId)) return

        val jsonText = call.receiveText()
        val cleanedJson = RequestHelpers.cleanJson(jsonText)
        val request = RequestHelpers.parseJson<CreateOrderRequest>(cleanedJson)

        if (request.items.isEmpty()) {
            call.respond(HttpStatusCode.BadRequest, MessageResponse(ORDER_MUST_CONTAIN_ITEMS))
            return
        }

        val orderItems = request.items.map { it.productId to it.quantity }
        val orderResponse = orderService.createOrder(userId!!, orderItems)

        call.respond(HttpStatusCode.Created, orderResponse)

    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, MessageResponse("${INVALID_REQUEST}: ${e.message}"))
    }
}

private suspend fun handleGetUserOrders(call: ApplicationCall, orderService: OrderService) {
    val userId = AuthHelpers.getUserIdFromPrincipal(call)
    if (AuthHelpers.respondIfUnauthorized(call, userId)) return

    val orders = orderService.getUserOrders(userId!!)
    call.respond(orders)
}

private suspend fun handleGetOrderById(call: ApplicationCall, orderService: OrderService) {
    val userId = AuthHelpers.getUserIdFromPrincipal(call)
    if (AuthHelpers.respondIfUnauthorized(call, userId)) return

    val orderId = call.parameters["id"]?.toIntOrNull()
        ?: return call.respond(HttpStatusCode.BadRequest, MessageResponse(INVALID_ORDER_ID))

    val order = orderService.getUserOrder(userId!!, orderId)
        ?: return call.respond(HttpStatusCode.NotFound, MessageResponse(ORDER_NOT_FOUND))

    call.respond(order)
}

private suspend fun handleUpdateOrder(call: ApplicationCall, orderService: OrderService) {
    try {
        val userId = AuthHelpers.getUserIdFromPrincipal(call)
        if (AuthHelpers.respondIfUnauthorized(call, userId)) return

        val orderId = call.parameters["id"]?.toIntOrNull()
            ?: return call.respond(HttpStatusCode.BadRequest, MessageResponse(INVALID_ORDER_ID))

        val jsonText = call.receiveText()
        val cleanedJson = RequestHelpers.cleanJson(jsonText)
        val request = RequestHelpers.parseJson<UpdateOrderRequest>(cleanedJson)

        val orderItems = request.items?.map { it.productId to it.quantity }
        val updatedOrder = orderService.updateOrder(userId!!, orderId, orderItems)
            ?: return call.respond(HttpStatusCode.NotFound, MessageResponse(ORDER_NOT_FOUND))

        call.respond(updatedOrder)

    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, MessageResponse("${INVALID_REQUEST}: ${e.message}"))
    }
}

private suspend fun handleDeleteOrder(call: ApplicationCall, orderService: OrderService) {
    val userId = AuthHelpers.getUserIdFromPrincipal(call)
    if (AuthHelpers.respondIfUnauthorized(call, userId)) return

    val orderId = call.parameters["id"]?.toIntOrNull()
        ?: return call.respond(HttpStatusCode.BadRequest, MessageResponse(INVALID_ORDER_ID))

    val deleted = orderService.deleteOrder(userId!!, orderId)
    if (!deleted) {
        return call.respond(HttpStatusCode.NotFound, MessageResponse(ORDER_NOT_FOUND))
    }

    call.respond(MessageResponse(ORDER_DELETED))
}