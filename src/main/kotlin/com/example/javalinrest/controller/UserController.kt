package com.example.javalinrest.controller

import com.example.javalinrest.model.CreateUserRequest
import com.example.javalinrest.model.UpdateUserRequest
import com.example.javalinrest.model.User
import com.example.javalinrest.service.UserService
import io.javalin.Javalin
import io.javalin.http.Context
import io.javalin.http.HttpStatus

class UserController(private val userService: UserService) {
    
    fun registerRoutes(app: Javalin) {
        app.get("/api/users", ::getAllUsers)
        app.post("/api/users", ::createUser)
        app.get("/api/users/{id}", ::getUser)
        app.put("/api/users/{id}", ::updateUser)
        app.delete("/api/users/{id}", ::deleteUser)
    }
    
    private fun getAllUsers(ctx: Context) {
        ctx.json(userService.getAllUsers())
    }
    
    private fun getUser(ctx: Context) {
        val id = ctx.pathParam("id")
        userService.getUser(id)?.let {
            ctx.json(it)
        } ?: ctx.status(HttpStatus.NOT_FOUND).json(mapOf("error" to "User not found"))
    }
    
    private fun createUser(ctx: Context) {
        val request = ctx.bodyAsClass(CreateUserRequest::class.java)
        val user = userService.createUser(request)
        ctx.status(HttpStatus.CREATED).json(user)
    }
    
    private fun updateUser(ctx: Context) {
        val id = ctx.pathParam("id")
        val request = ctx.bodyAsClass(UpdateUserRequest::class.java)
        userService.updateUser(id, request)?.let {
            ctx.json(it)
        } ?: ctx.status(HttpStatus.NOT_FOUND).json(mapOf("error" to "User not found"))
    }
    
    private fun deleteUser(ctx: Context) {
        val id = ctx.pathParam("id")
        if (userService.deleteUser(id)) {
            ctx.status(HttpStatus.NO_CONTENT)
        } else {
            ctx.status(HttpStatus.NOT_FOUND).json(mapOf("error" to "User not found"))
        }
    }
}