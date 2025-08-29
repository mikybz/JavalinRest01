package com.example.javalinrest.repository
import com.example.javalinrest.model.User
import java.util.concurrent.ConcurrentHashMap

class UserRepository {
    private val users = ConcurrentHashMap<String, User>()

    init {
        // Add some dummy data
        val dummyUsers = listOf(
            User(username = "john_doe", email = "john@example.com", firstName = "John", lastName = "Doe"),
            User(username = "jane_smith", email = "jane@example.com", firstName = "Jane", lastName = "Smith"),
            User(username = "bob_wilson", email = "bob@example.com", firstName = "Bob", lastName = "Wilson")
        )
        dummyUsers.forEach { users[it.id] = it }
    }

    fun findAll(): List<User> = users.values.toList()

    fun findById(id: String): User? = users[id]

    fun save(user: User): User {
        users[user.id] = user
        return user
    }

    fun deleteById(id: String): Boolean = users.remove(id) != null

    fun clear() = users.clear()
}