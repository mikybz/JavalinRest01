package com.example.javalinrest

import com.example.javalinrest.controller.UserController
import com.example.javalinrest.repository.UserRepository
import com.example.javalinrest.service.UserService
import com.example.javalinrest.openapi.OpenApiDocumentation
import io.javalin.Javalin
import io.javalin.json.JavalinJackson
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import io.javalin.plugin.bundled.CorsPluginConfig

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
    val openApiDoc = OpenApiDocumentation()
    
    // Create and configure Javalin
    val app = Javalin.create { config ->
        config.jsonMapper(JavalinJackson(objectMapper))
        
        // Enable CORS
        config.bundledPlugins.enableCors { cors ->
            cors.addRule(CorsPluginConfig.CorsRule::anyHost)
        }
        
        // Simple request logging
        config.requestLogger.http { ctx, ms ->
            println("${ctx.method()} ${ctx.path()} took ${ms}ms")
        }
    }
    
    // Register routes
    app.get("/") { ctx ->
        ctx.json(mapOf(
            "message" to "JavalinRest API",
            "version" to "1.0.0",
            "endpoints" to mapOf(
                "health" to "/health",
                "users" to "/api/users",
                "swagger" to "/swagger",
                "openapi" to "/openapi"
            )
        ))
    }
    
    app.get("/health") { ctx ->
        ctx.json(mapOf("status" to "UP"))
    }
    
    // OpenAPI JSON endpoint
    app.get("/openapi") { ctx ->
        ctx.contentType("application/json")
        ctx.result(openApiDoc.getOpenApiJson())
    }
    
    // Swagger UI endpoint
    app.get("/swagger") { ctx ->
        ctx.html(openApiDoc.getSwaggerUiHtml())
    }
    
    // Register user routes
    userController.registerRoutes(app)
    
    // Global exception handler
    app.exception(Exception::class.java) { e, ctx ->
        ctx.status(500).json(mapOf("error" to (e.message ?: "Internal server error")))
    }
    
    return app
}