package college.task.routes

import college.task.routes.dto.LoginRequest
import college.task.routes.dto.MessageResponse
import college.task.routes.dto.RefreshTokenRequest
import college.task.routes.messages.Messages.EMAIL_PASSWORD_REQUIRED
import college.task.routes.messages.Messages.INVALID_CREDENTIALS
import college.task.routes.messages.Messages.INVALID_REFRESH_TOKEN
import college.task.routes.messages.Messages.INVALID_REQUEST
import college.task.routes.messages.Messages.LOGOUT_FAILED
import college.task.routes.messages.Messages.LOGOUT_SUCCESS
import college.task.routes.messages.Messages.REFRESH_TOKEN_REQUIRED
import college.task.routes.messages.Messages.TOKEN_REQUIRED
import college.task.services.AuthService
import college.task.services.TokenBlacklistService
import college.task.utils.RequestHelpers
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.authRoutes(
    authService: AuthService = AuthService(),
    tokenBlacklistService: TokenBlacklistService = TokenBlacklistService()
) {
    route("/auth") {
        post("/login") {
            handleLogin(call, authService)
        }

        post("/refresh") {
            handleRefreshToken(call, authService)
        }

        authenticate("auth-jwt") {
            post("/logout") {
                handleLogout(call, tokenBlacklistService)
            }
        }
    }
}

private suspend fun handleLogin(call: ApplicationCall, authService: AuthService) {
    try {
        val jsonText = call.receiveText()
        val cleanedJson = RequestHelpers.cleanJson(jsonText)
        val request = RequestHelpers.parseJson<LoginRequest>(cleanedJson)

        if (request.email.isBlank() || request.password.isBlank()) {
            call.respond(HttpStatusCode.BadRequest, MessageResponse(EMAIL_PASSWORD_REQUIRED))
            return
        }

        val userId = authService.authenticateUser(request.email, request.password)
        if (userId == null) {
            call.respond(HttpStatusCode.Unauthorized, MessageResponse(INVALID_CREDENTIALS))
            return
        }

        val tokens = authService.generateTokens(userId)
        call.respond(tokens)

    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, MessageResponse("${INVALID_REQUEST}: ${e.message}"))
    }
}

private suspend fun handleRefreshToken(call: ApplicationCall, authService: AuthService) {
    try {
        val jsonText = call.receiveText()
        val cleanedJson = RequestHelpers.cleanJson(jsonText)
        val request = RequestHelpers.parseJson<RefreshTokenRequest>(cleanedJson)

        if (request.refresh_token.isBlank()) {
            call.respond(HttpStatusCode.BadRequest, MessageResponse(REFRESH_TOKEN_REQUIRED))
            return
        }

        val userId = authService.validateRefreshToken(request.refresh_token)
        if (userId == null) {
            call.respond(HttpStatusCode.Unauthorized, MessageResponse(INVALID_REFRESH_TOKEN))
            return
        }

        val tokens = authService.generateTokens(userId)
        call.respond(tokens)

    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, MessageResponse("${INVALID_REQUEST}: ${e.message}"))
    }
}

private suspend fun handleLogout(call: ApplicationCall, tokenBlacklistService: TokenBlacklistService) {
    try {
        val token = RequestHelpers.extractTokenFromHeader(call) ?: run {
            call.respond(HttpStatusCode.BadRequest, MessageResponse(TOKEN_REQUIRED))
            return
        }

        tokenBlacklistService.addToBlacklist(token)
        call.respond(MessageResponse(LOGOUT_SUCCESS))

    } catch (e: Exception) {
        call.respond(HttpStatusCode.BadRequest, MessageResponse("${LOGOUT_FAILED}: ${e.message}"))
    }
}