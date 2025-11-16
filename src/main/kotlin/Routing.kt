package com.example

import kotlinx.serialization.Serializable
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.ktor.server.request.*
import io.ktor.http.content.*
import java.io.File
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.http.content.*


/*@Serializable
data class User(val id: Int, val name: String, val email: String)

@Serializable
data class ApiResponse<T>(
    val status: String,
    val message: String,
    val data: T
)*/

fun Application.configureRouting() {
    /*routing {
        get("/user") {
            val user = User(id = 1, name = "Utpal", email = "utpal@gmail.com")
            call.respond(user)
        }

        post("/user") {
            val newUser = call.receive<User>()
            call.respond(
                ApiResponse<User>(
                    status = "success",
                    message = "User received successfully!",
                    data = newUser
                )
            )
        }
    }*/

     
    routing {
        val uploadDir = File("uploads")
        if (!uploadDir.exists()) uploadDir.mkdirs()

        post("/upload") {
            val multipart = call.receiveMultipart()
            var description = ""
            var fileName = ""

            multipart.forEachPart { part ->
                when (part) {
                    is PartData.FormItem -> {
                        if (part.name == "description") {
                            description = part.value
                        }
                    }
                    is PartData.FileItem -> {
                        fileName = part.originalFileName ?: "unknown"
                        val fileBytes = part.streamProvider().readBytes()
                        File(uploadDir, fileName).writeBytes(fileBytes)
                    }
                    else -> {}
                }
                part.dispose()
            }

            call.respondText("File '$fileName' uploaded with description: $description")
        }

        get("/files") {
            val files = uploadDir.listFiles()?.map { it.name } ?: emptyList()
            call.respond(files)
        }

        get("/files/{name}") {
            val name = call.parameters["name"]
            val file = File(uploadDir, name ?: "")

            if (file.exists()) {
                call.respondFile(file)
            } else {
                call.respond("File not found")
            }
        }
    }
}


  



 
    

