package com.example.javalinrest.model.com.example.javalinrest.controller


import com.example.javalinrest.model.CreateUserRequest
import com.example.javalinrest.model.UpdateUserRequest
import com.example.javalinrest.service.UserService
import io.javalin.apibuilder.ApiBuilder.*
import io.javalin.http.Context
import io.javalin.http.HttpStatus
import io.javalin.openapi.*

class UserController(private val userService: UserService) {

    fun registerRoutes(app: io.javalin.apibuilder.EndpointGroup) {
        app.apply {
            path("/api/users") {
                get(::getAllUsers)
                post(::createUser)
                path("/{id}") {
                    get(::getUser)
                    put(::updateUser)
                    delete(::deleteUser)
                }
            }
        }
    }

    @OpenApi(
        summary = "Get all users",
        operationId = "getAllUsers",
        tags = ["User"],
        responses = [
            OpenApiResponse("200", [OpenApiContent(Array<com.example.javalinrest.model.User>::class)])
        ]
    )
    private fun getAllUsers(ctx: Context) {
        ctx.json(userService.getAllUsers())
    }

    @OpenApi(
        summary = "Get user by ID",
        operationId = "getUser",
        tags = ["User"],
        pathParams = [OpenApiParam("id", String::class, "User ID")],
        responses = [
            OpenApiResponse("200", [OpenApiContent(com.example.javalinrest.model.User::class)]),
            OpenApiResponse("404")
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
        tags = ["User"],
        requestBody = OpenApiRequestBody([OpenApiContent(CreateUserRequest::class)]),
        responses = [
            OpenApiResponse("201", [OpenApiContent(com.example.javalinrest.model.User::class)])
        ]
    )
    private fun createUser(ctx: Context) {
        val request = ctx.bodyAsClass<CreateUserRequest>()
        val user = userService.createUser(request)
        ctx.status(HttpStatus.CREATED).json(user)
    }

    @OpenApi(
        summary = "Update user",
        operationId = "updateUser",
        tags = ["User"],
        pathParams = [OpenApiParam("id", String::class, "User ID")],
        requestBody = OpenApiRequestBody([OpenApiContent(UpdateUserRequest::class)]),
        responses = [
            OpenApiResponse("200", [OpenApiContent(com.example.javalinrest.model.User::class)]),
            OpenApiResponse("404")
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
        summary = "Delete user",
        operationId = "deleteUser",
        tags = ["User"],
        pathParams = [OpenApiParam("id", String::class, "User ID")],
        responses = [
            OpenApiResponse("204"),
            OpenApiResponse("404")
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