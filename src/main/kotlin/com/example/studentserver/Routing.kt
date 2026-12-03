package com.example.studentserver

import io.ktor.server.application.Application
import io.ktor.server.http.content.staticResources
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

fun Application.configureRouting() {
    routing {
        // visite http://localhost:8080/
        //Configuration des ressources statiques pour charger index.html par défaut
        staticResources("/", "static") {
            default("static/index.html")
        }
    }
}