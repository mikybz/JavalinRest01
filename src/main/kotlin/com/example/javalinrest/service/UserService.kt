package com.example.javalinrest.service


import com.example.javalinrest.model.CreateUserRequest
import com.example.javalinrest.model.UpdateUserRequest
import com.example.javalinrest.model.User
import com.example.javalinrest.repository.UserRepository
import java.time.LocalDateTime

class UserService(private val userRepository: UserRepository) {

    fun getAllUsers(): List<User> = userRepository.findAll()

    fun getUser(id: String): User? = userRepository.findById(id)

    fun createUser(request: CreateUserRequest): User {
        val user = User(
            username = request.username,
            email = request.email,
            firstName = request.firstName,
            lastName = request.lastName
        )
        return userRepository.save(user)
    }

    fun updateUser(id: String, request: UpdateUserRequest): User? {
        return userRepository.findById(id)?.let { existingUser ->
            val updatedUser = existingUser.copy(
                email = request.email ?: existingUser.email,
                firstName = request.firstName ?: existingUser.firstName,
                lastName = request.lastName ?: existingUser.lastName,
                updatedAt = LocalDateTime.now()
            )
            userRepository.save(updatedUser)
        }
    }

    fun deleteUser(id: String): Boolean = userRepository.deleteById(id)
}