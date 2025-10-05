package college.task.routes

import college.task.routes.dto.CreateProductRequest
import college.task.routes.dto.MessageResponse
import college.task.routes.dto.UpdateProductRequest
import college.task.routes.messages.Messages.INVALID_PRODUCT_ID
import college.task.routes.messages.Messages.INVALID_REQUEST
import college.task.routes.messages.Messages.PRICE_MUST_BE_POSITIVE
import college.task.routes.messages.Messages.PRODUCT_DELETED
import college.task.routes.messages.Messages.PRODUCT_NAME_REQUIRED
import college.task.routes.messages.Messages.PRODUCT_NOT_FOUND
import college.task.routes.messages.Messages.PRODUCT_UPDATED
import college.task.services.ProductService
import college.task.utils.RequestHelpers
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.productRoutes(
    productService: ProductService = ProductService()
) {
    route("/products") {
        authenticate("auth-jwt") {
            post {
                handleCreateProduct(call, productService)
            }

            put("/{id}") {
                handleUpdateProduct(call, productService)
            }

            delete("/{id}") {
                handleDeleteProduct(call, productService)
            }
        }

        get {
            handleGetProducts(call, productService)
        }

        get("/{id}") {
            handleGetProductById(call, productService)
        }
    }
}

private suspend fun handleCreateProduct(call: ApplicationCall, productService: ProductService) {
    try {
        val jsonText = call.receiveText()
        val cleanedJson = RequestHelpers.cleanJson(jsonText)
        val request = RequestHelpers.parseJson<CreateProductRequest>(cleanedJson)

        if (request.name.isBlank()) {
            call.respond(HttpStatusCode.BadRequest, MessageResponse(PRODUCT_NAME_REQUIRED))
            return
        }

        if (request.price <= 0) {
            call.respond(HttpStatusCode.BadRequest, MessageResponse(PRICE_MUST_BE_POSITIVE))
            return
        }

        val productResponse = productService.createProduct(
            name = request.name,
            description = request.description,
            price = request.price
        )

        call.respond(HttpStatusCode.Created, productResponse)

    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, MessageResponse("${INVALID_REQUEST}: ${e.message}"))
    }
}

private suspend fun handleGetProducts(call: ApplicationCall, productService: ProductService) {
    val nameFilter = call.request.queryParameters["name"]
    val products = productService.getAllProducts(nameFilter)
    call.respond(products)
}

private suspend fun handleGetProductById(call: ApplicationCall, productService: ProductService) {
    val productId = call.parameters["id"]?.toIntOrNull()
        ?: return call.respond(HttpStatusCode.BadRequest, MessageResponse(INVALID_PRODUCT_ID))

    val product = productService.getProductById(productId)
        ?: return call.respond(HttpStatusCode.NotFound, MessageResponse(PRODUCT_NOT_FOUND))

    call.respond(product)
}

private suspend fun handleUpdateProduct(call: ApplicationCall, productService: ProductService) {
    try {
        val productId = call.parameters["id"]?.toIntOrNull()
            ?: return call.respond(HttpStatusCode.BadRequest, MessageResponse(INVALID_PRODUCT_ID))

        val jsonText = call.receiveText()
        val cleanedJson = RequestHelpers.cleanJson(jsonText)
        val request = RequestHelpers.parseJson<UpdateProductRequest>(cleanedJson)

        val updated = productService.updateProduct(
            id = productId,
            name = request.name,
            description = request.description,
            price = request.price
        )

        if (updated) {
            call.respond(MessageResponse(PRODUCT_UPDATED))
        } else {
            call.respond(HttpStatusCode.NotFound, MessageResponse(PRODUCT_NOT_FOUND))
        }

    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, MessageResponse("${INVALID_REQUEST}: ${e.message}"))
    }
}

private suspend fun handleDeleteProduct(call: ApplicationCall, productService: ProductService) {
    val productId = call.parameters["id"]?.toIntOrNull()
        ?: return call.respond(HttpStatusCode.BadRequest, MessageResponse(INVALID_PRODUCT_ID))

    val deleted = productService.deleteProduct(productId)
    if (deleted) {
        call.respond(MessageResponse(PRODUCT_DELETED))
    } else {
        call.respond(HttpStatusCode.NotFound, MessageResponse(PRODUCT_NOT_FOUND))
    }
}