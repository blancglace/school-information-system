package com.example.studentserver.model

import kotlinx.serialization.Serializable

@Serializable
data class Student(
    val id: Int,
    var name: String,
    var age: Int,
    var score: Double,
    var password: String
)