package college.task.routes

import college.task.routes.dto.CreateUserRequest
import college.task.routes.dto.MessageResponse
import college.task.routes.dto.UpdateUserRequest
import college.task.routes.messages.Messages.ALL_FIELDS_REQUIRED
import college.task.routes.messages.Messages.EMAIL_ALREADY_EXISTS
import college.task.routes.messages.Messages.INVALID_REQUEST
import college.task.routes.messages.Messages.INVALID_USER_ID
import college.task.routes.messages.Messages.USER_ALREADY_EXISTS
import college.task.routes.messages.Messages.USER_DELETED
import college.task.routes.messages.Messages.USER_NOT_FOUND
import college.task.routes.messages.Messages.USER_UPDATED
import college.task.services.UserService
import college.task.utils.AuthHelpers
import college.task.utils.RequestHelpers
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.userRoutes(
    userService: UserService = UserService()
) {
    route("/users") {
        post {
            handleCreateUser(call, userService)
        }

        get {
            handleGetUsers(call, userService)
        }

        get("/{id}") {
            handleGetUserById(call, userService)
        }

        authenticate("auth-jwt") {
            put("/{id}") {
                handleUpdateUser(call, userService)
            }

            delete("/{id}") {
                handleDeleteUser(call, userService)
            }
        }
    }
}

private suspend fun handleCreateUser(call: ApplicationCall, userService: UserService) {
    try {
        val jsonText = call.receiveText()
        val cleanedJson = RequestHelpers.cleanJson(jsonText)
        val request = RequestHelpers.parseJson<CreateUserRequest>(cleanedJson)

        if (request.name.isBlank() || request.email.isBlank() || request.password.isBlank()) {
            call.respond(HttpStatusCode.BadRequest, MessageResponse(ALL_FIELDS_REQUIRED))
            return
        }

        if (userService.emailExists(request.email)) {
            call.respond(HttpStatusCode.Conflict, MessageResponse(USER_ALREADY_EXISTS))
            return
        }

        val userResponse = userService.createUser(
            name = request.name,
            email = request.email,
            password = request.password
        )

        call.respond(HttpStatusCode.Created, userResponse)

    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, MessageResponse("${INVALID_REQUEST}: ${e.message}"))
    }
}

private suspend fun handleGetUsers(call: ApplicationCall, userService: UserService) {
    val page = call.request.queryParameters["page"]?.toIntOrNull() ?: 1
    val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 10

    val users = userService.getAllUsers(page, limit)
    call.respond(users)
}

private suspend fun handleGetUserById(call: ApplicationCall, userService: UserService) {
    val userId = call.parameters["id"]?.toIntOrNull()
        ?: return call.respond(HttpStatusCode.BadRequest, MessageResponse(INVALID_USER_ID))

    val user = userService.getUserById(userId)
        ?: return call.respond(HttpStatusCode.NotFound, MessageResponse(USER_NOT_FOUND))

    call.respond(user)
}

private suspend fun handleUpdateUser(call: ApplicationCall, userService: UserService) {
    try {
        val userId = call.parameters["id"]?.toIntOrNull()
            ?: return call.respond(HttpStatusCode.BadRequest, MessageResponse(INVALID_USER_ID))

        val currentUserId = AuthHelpers.getUserIdFromPrincipal(call)
        if (AuthHelpers.respondIfUnauthorized(call, currentUserId)) return

        val jsonText = call.receiveText()
        val cleanedJson = RequestHelpers.cleanJson(jsonText)
        val request = RequestHelpers.parseJson<UpdateUserRequest>(cleanedJson)

        // Проверяем, что email не занят другими пользователями
        if (request.email != null && userService.emailExists(request.email, excludeUserId = userId)) {
            call.respond(HttpStatusCode.Conflict, MessageResponse(EMAIL_ALREADY_EXISTS))
            return
        }

        val updated = userService.updateUser(
            id = userId,
            name = request.name,
            email = request.email
        )

        if (updated) {
            call.respond(MessageResponse(USER_UPDATED))
        } else {
            call.respond(HttpStatusCode.NotFound, MessageResponse(USER_NOT_FOUND))
        }

    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, MessageResponse("${INVALID_REQUEST}: ${e.message}"))
    }
}

private suspend fun handleDeleteUser(call: ApplicationCall, userService: UserService) {
    val userId = call.parameters["id"]?.toIntOrNull()
        ?: return call.respond(HttpStatusCode.BadRequest, MessageResponse(INVALID_USER_ID))

    val currentUserId = AuthHelpers.getUserIdFromPrincipal(call)
    if (AuthHelpers.respondIfUnauthorized(call, currentUserId)) return

    val deleted = userService.deleteUser(userId)
    if (deleted) {
        call.respond(MessageResponse(USER_DELETED))
    } else {
        call.respond(HttpStatusCode.NotFound, MessageResponse(USER_NOT_FOUND))
    }
}