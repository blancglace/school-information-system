package com.example.studentserver

import io.ktor.server.application.*
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty

fun main(args: Array<String>) {
    embeddedServer(factory = Netty, port = 8080,host = "0.0.0.0") {
        configureSerialization()
        configureRouting()
        configureStudentRouting()
        DatabaseConfig.init()
    }.start(wait = true)

}