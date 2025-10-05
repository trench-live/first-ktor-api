package college.task.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.openapi.*
import io.ktor.server.plugins.swagger.*
import io.ktor.server.routing.*

fun Application.configureSwagger() {
    routing {
        // Простая настройка Swagger UI
        swaggerUI(path = "swagger", swaggerFile = "openapi/documentation.yaml")
    }
}