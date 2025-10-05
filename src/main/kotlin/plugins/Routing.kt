package college.task.plugins

import college.task.routes.authRoutes
import college.task.routes.orderRoutes
import college.task.routes.userRoutes
import io.ktor.server.application.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import college.task.routes.productRoutes

fun Application.configureRouting() {
    routing {
        get("/") {
            call.respond(mapOf("message" to "Welcome to College Task API!"))
        }

        route("/api") {
            authRoutes()
            userRoutes()
            productRoutes()
            orderRoutes()
        }
    }
}