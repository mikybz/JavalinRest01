package com.example.javalinrest

import com.example.javalinrest.controller.UserController
import com.example.javalinrest.repository.UserRepository
import com.example.javalinrest.service.UserService
import io.javalin.Javalin
import io.javalin.json.JavalinJackson
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import io.javalin.openapi.plugin.OpenApiPlugin
import io.javalin.openapi.plugin.swagger.SwaggerPlugin

fun main() {
    val app = createApp()
    app.start(8080)
}

fun createApp(): Javalin {
    // Configure Jackson
    val objectMapper = ObjectMapper().apply {
        registerModule(KotlinModule.Builder().build())
        registerModule(JavaTimeModule())
    }

    // Initialize dependencies
    val userRepository = UserRepository()
    val userService = UserService(userRepository)
    val userController = UserController(userService)

    // Create and configure Javalin
    val app = Javalin.create { config ->
        config.jsonMapper(JavalinJackson(objectMapper))

        // OpenAPI/Swagger configuration
        config.plugins.register(OpenApiPlugin { openApiConfig ->
            openApiConfig.withDefinitionConfiguration { _, definition ->
                definition.withInfo { info ->
                    info.title = "JavalinRest API"
                    info.version = "1.0.0"
                    info.description = "Minimal REST API with Javalin"
                }
                definition.withServer { server ->
                    server.url = "http://localhost:8080"
                    server.description = "Local server"
                }
            }
        })

        config.plugins.register(SwaggerPlugin { swaggerConfig ->
            swaggerConfig.uiPath = "/swagger"
            swaggerConfig.documentationPath = "/openapi"
        })

        config.bundledPlugins.enableCors { cors ->
            cors.addRule {
                it.anyHost()
            }
        }
    }

    // Register routes
    app.apply {
        get("/health") { ctx ->
            ctx.json(mapOf("status" to "UP"))
        }

        routes {
            userController.registerRoutes(this)
        }

        exception(Exception::class.java) { e, ctx ->
            ctx.status(500).json(mapOf("error" to (e.message ?: "Internal server error")))
        }
    }

    return app
}