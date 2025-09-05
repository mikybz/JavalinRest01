package com.example.javalinrest.controller

import com.example.javalinrest.model.CreateUserRequest
import com.example.javalinrest.model.UpdateUserRequest
import com.example.javalinrest.model.User
import com.example.javalinrest.service.UserService
import io.javalin.Javalin
import io.javalin.http.Context
import io.javalin.http.HttpStatus
import io.javalin.openapi.*

class UserController(private val userService: UserService) {

    fun registerRoutes(app: Javalin) {
        app.get("/api/users", ::getAllUsers)
        app.post("/api/users", ::createUser)
        app.get("/api/users/{id}", ::getUser)
        app.put("/api/users/{id}", ::updateUser)
        app.delete("/api/users/{id}", ::deleteUser)
    }

    @OpenApi(
        summary = "Get all users",
        operationId = "getAllUsers",
        tags = ["Users"],
        path = "/api/users",
        methods = [HttpMethod.GET],
        responses = [
            OpenApiResponse(
                status = "200",
                description = "List of users",
                content = [OpenApiContent(from = Array<User>::class)]
            )
        ]
    )
    private fun getAllUsers(ctx: Context) {
        ctx.json(userService.getAllUsers())
    }

    @OpenApi(
        summary = "Get user by ID",
        operationId = "getUserById",
        tags = ["Users"],
        path = "/api/users/{id}",
        methods = [HttpMethod.GET],
        pathParams = [
            OpenApiParam(name = "id", description = "User ID", required = true)
        ],
        responses = [
            OpenApiResponse(
                status = "200",
                description = "User found",
                content = [OpenApiContent(from = User::class)]
            ),
            OpenApiResponse(
                status = "404",
                description = "User not found"
            )
        ]
    )
    private fun getUser(ctx: Context) {
        val id = ctx.pathParam("id")
        userService.getUser(id)?.let {
            ctx.json(it)
        } ?: ctx.status(HttpStatus.NOT_FOUND).json(mapOf("error" to "User not found"))
    }

    @OpenApi(
        summary = "Create a new user",
        operationId = "createUser",
        tags = ["Users"],
        path = "/api/users",
        methods = [HttpMethod.POST],
        requestBody = OpenApiRequestBody(
            content = [OpenApiContent(from = CreateUserRequest::class)],
            required = true
        ),
        responses = [
            OpenApiResponse(
                status = "201",
                description = "User created",
                content = [OpenApiContent(from = User::class)]
            ),
            OpenApiResponse(
                status = "400",
                description = "Invalid input"
            )
        ]
    )
    private fun createUser(ctx: Context) {
        val request = ctx.bodyAsClass<CreateUserRequest>()
        val user = userService.createUser(request)
        ctx.status(HttpStatus.CREATED).json(user)
    }

    @OpenApi(
        summary = "Update an existing user",
        operationId = "updateUser",
        tags = ["Users"],
        path = "/api/users/{id}",
        methods = [HttpMethod.PUT],
        pathParams = [
            OpenApiParam(name = "id", description = "User ID", required = true)
        ],
        requestBody = OpenApiRequestBody(
            content = [OpenApiContent(from = UpdateUserRequest::class)],
            required = true
        ),
        responses = [
            OpenApiResponse(
                status = "200",
                description = "User updated",
                content = [OpenApiContent(from = User::class)]
            ),
            OpenApiResponse(
                status = "404",
                description = "User not found"
            )
        ]
    )
    private fun updateUser(ctx: Context) {
        val id = ctx.pathParam("id")
        val request = ctx.bodyAsClass<UpdateUserRequest>()
        userService.updateUser(id, request)?.let {
            ctx.json(it)
        } ?: ctx.status(HttpStatus.NOT_FOUND).json(mapOf("error" to "User not found"))
    }

    @OpenApi(
        summary = "Delete a user",
        operationId = "deleteUser",
        tags = ["Users"],
        path = "/api/users/{id}",
        methods = [HttpMethod.DELETE],
        pathParams = [
            OpenApiParam(name = "id", description = "User ID", required = true)
        ],
        responses = [
            OpenApiResponse(
                status = "204",
                description = "User deleted"
            ),
            OpenApiResponse(
                status = "404",
                description = "User not found"
            )
        ]
    )
    private fun deleteUser(ctx: Context) {
        val id = ctx.pathParam("id")
        if (userService.deleteUser(id)) {
            ctx.status(HttpStatus.NO_CONTENT)
        } else {
            ctx.status(HttpStatus.NOT_FOUND).json(mapOf("error" to "User not found"))
        }
    }
}