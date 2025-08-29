package com.example.javalinrest

import com.example.javalinrest.model.CreateUserRequest
import com.example.javalinrest.model.UpdateUserRequest
import com.example.javalinrest.model.User
import io.javalin.Javalin
import io.javalin.testtools.JavalinTest
import io.restassured.http.ContentType
import io.restassured.module.kotlin.extensions.*
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach

class UserIntegrationTest {

    private lateinit var app: Javalin

    @BeforeEach
    fun setup() {
        app = createApp()
    }

    @Test
    fun `should get all users`() = JavalinTest.test(app) { _, client ->
        val response = Given {
            port(client.port)
        } When {
            get("/api/users")
        } Then {
            statusCode(200)
        } Extract {
            `as`(Array<User>::class.java)
        }

        assertThat(response).hasSizeGreaterThan(0)
        assertThat(response[0].username).isNotEmpty()
    }

    @Test
    fun `should get user by id`() = JavalinTest.test(app) { _, client ->
        // First get all users to get a valid ID
        val users = Given {
            port(client.port)
        } When {
            get("/api/users")
        } Extract {
            `as`(Array<User>::class.java)
        }

        val userId = users[0].id

        // Then get specific user
        val user = Given {
            port(client.port)
        } When {
            get("/api/users/$userId")
        } Then {
            statusCode(200)
        } Extract {
            `as`(User::class.java)
        }

        assertThat(user.id).isEqualTo(userId)
        assertThat(user.username).isNotEmpty()
    }

    @Test
    fun `should return 404 for non-existent user`() = JavalinTest.test(app) { _, client ->
        Given {
            port(client.port)
        } When {
            get("/api/users/non-existent-id")
        } Then {
            statusCode(404)
        }
    }

    @Test
    fun `should create new user`() = JavalinTest.test(app) { _, client ->
        val request = CreateUserRequest(
            username = "test_user",
            email = "test@example.com",
            firstName = "Test",
            lastName = "User"
        )

        val createdUser = Given {
            port(client.port)
            contentType(ContentType.JSON)
            body(request)
        } When {
            post("/api/users")
        } Then {
            statusCode(201)
        } Extract {
            `as`(User::class.java)
        }

        assertThat(createdUser.id).isNotEmpty()
        assertThat(createdUser.username).isEqualTo(request.username)
        assertThat(createdUser.email).isEqualTo(request.email)
        assertThat(createdUser.firstName).isEqualTo(request.firstName)
        assertThat(createdUser.lastName).isEqualTo(request.lastName)
    }

    @Test
    fun `should update existing user`() = JavalinTest.test(app) { _, client ->
        // First create a user
        val createRequest = CreateUserRequest(
            username = "update_test",
            email = "old@example.com"
        )

        val createdUser = Given {
            port(client.port)
            contentType(ContentType.JSON)
            body(createRequest)
        } When {
            post("/api/users")
        } Extract {
            `as`(User::class.java)
        }

        // Then update it
        val updateRequest = UpdateUserRequest(
            email = "new@example.com",
            firstName = "Updated",
            lastName = "Name"
        )

        val updatedUser = Given {
            port(client.port)
            contentType(ContentType.JSON)
            body(updateRequest)
        } When {
            put("/api/users/${createdUser.id}")
        } Then {
            statusCode(200)
        } Extract {
            `as`(User::class.java)
        }

        assertThat(updatedUser.id).isEqualTo(createdUser.id)
        assertThat(updatedUser.username).isEqualTo(createdUser.username) // Username unchanged
        assertThat(updatedUser.email).isEqualTo("new@example.com")
        assertThat(updatedUser.firstName).isEqualTo("Updated")
        assertThat(updatedUser.lastName).isEqualTo("Name")
    }

    @Test
    fun `should delete user`() = JavalinTest.test(app) { _, client ->
        // First create a user
        val createRequest = CreateUserRequest(
            username = "delete_test",
            email = "delete@example.com"
        )

        val createdUser = Given {
            port(client.port)
            contentType(ContentType.JSON)
            body(createRequest)
        } When {
            post("/api/users")
        } Extract {
            `as`(User::class.java)
        }

        // Delete the user
        Given {
            port(client.port)
        } When {
            delete("/api/users/${createdUser.id}")
        } Then {
            statusCode(204)
        }

        // Verify user is deleted
        Given {
            port(client.port)
        } When {
            get("/api/users/${createdUser.id}")
        } Then {
            statusCode(404)
        }
    }

    @Test
    fun `should check health endpoint`() = JavalinTest.test(app) { _, client ->
        val response = Given {
            port(client.port)
        } When {
            get("/health")
        } Then {
            statusCode(200)
        } Extract {
            path<String>("status")
        }

        assertThat(response).isEqualTo("UP")
    }
}