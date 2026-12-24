package com.example.routes

import com.example.models.*
import com.example.services.TaskService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.securedTaskRoutes(taskService: TaskService) {
    route("/api/tasks") {
        authenticate("auth-jwt") {
            get {
                val principal = call.principal<JWTPrincipal>()
                val username = principal?.payload?.getClaim("username")?.asString()
                val role = principal?.payload?.getClaim("role")?.asString()

                val tasks = if (role == "ADMIN") {
                    taskService.getAllTasks()
                } else {
                    taskService.getAllTasks() // In production, filter by user
                }
                call.respond(tasks)
            }

            post {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt() ?: 0
                val request = call.receive<CreateTaskRequest>()
                val result = taskService.createTask(request)
                when (result) {
                    is ServiceResult.Success -> call.respond(
                        HttpStatusCode.Created,
                        result.data
                    )
                    is ServiceResult.ValidationFailure -> call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("errors" to result.errors)
                    )
                    else -> call.respond(HttpStatusCode.InternalServerError)
                }
            }

            delete("/{id}") {
                val principal = call.principal<JWTPrincipal>()
                val role = principal?.payload?.getClaim("role")?.asString()

                if (role != "ADMIN") {
                    call.respond(
                        HttpStatusCode.Forbidden,
                        mapOf("error" to "Admin access required")
                    )
                    return@delete
                }

                val id = call.parameters["id"]?.toIntOrNull()
                if (id == null) {
                    call.respond(HttpStatusCode.BadRequest, mapOf("error" to "Invalid ID"))
                    return@delete
                }

                when (val result = taskService.deleteTask(id)) {
                    is ServiceResult.Success -> call.respond(HttpStatusCode.NoContent)
                    is ServiceResult.NotFound -> call.respond(
                        HttpStatusCode.NotFound,
                        mapOf("error" to result.message)
                    )
                    else -> call.respond(HttpStatusCode.InternalServerError)
                }
            }
        }
    }
}
