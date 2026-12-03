package com.example.studentserver

import com.example.studentserver.model.Student
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val id: Int,
    val password: String
)

fun Application.configureStudentRouting() {
    routing {
        // Route de connexion administrateur
        post("/login") {
            val loginData = call.receive<LoginRequest>()

            // Validation indépendante de l'administrateur, sans utiliser le quota de la table des étudiants
            if (loginData.id == 1001 && loginData.password == "123456") {
                call.respond(HttpStatusCode.OK, mapOf("message" to "Connexion administrateur réussie"))
            } else {
                call.respond(HttpStatusCode.Unauthorized, mapOf("message" to "Identifiant ou mot de passe administrateur incorrect"))
            }
        }

        // 1. Récupérer la liste des étudiants
        get("/students") {
            val studentList = mutableListOf<Student>()
            val connection = DatabaseConfig.connect()
            val statement = connection.createStatement()
            val resultSet = statement.executeQuery("SELECT id, name, age, score, password FROM students")

            while (resultSet.next()) {
                val id = resultSet.getInt("id")
                val name = resultSet.getString("name")
                val age = resultSet.getInt("age")
                val score = resultSet.getDouble("score")
                val password = resultSet.getString("password")
                studentList.add(Student(id, name, age, score, password))
            }

            resultSet.close()
            statement.close()
            connection.close()

            call.respond(studentList)
        }

        // 2. Ajouter un étudiant
        post("/students") {
            // 1. Réception de l'objet envoyé par le front-end, nommé newStudent
            val newStudent = call.receive<Student>()
            // 2. Validation de la validité des données (très bonne habitude de sécurité !)
            if (newStudent.id <= 0 || newStudent.age <= 0 || newStudent.score < 0.0 || newStudent.score > 20.0) {
                call.respond(status = HttpStatusCode.BadRequest, message = "Données invalides : l'ID et l'âge doivent être positifs.")
                return@post
            }
            // 3. Connexion à la base de données et écriture (en utilisant l'objet newStudent correct)
            val connection = DatabaseConfig.connect()
            val statement = connection.prepareStatement(
                "INSERT INTO students (id, name, age, score, password) VALUES (?, ?, ?, ?, ?)"
            )
            statement.setInt(1, newStudent.id)
            statement.setString(2, newStudent.name)
            statement.setInt(3, newStudent.age)
            statement.setDouble(4, newStudent.score)
            statement.setString(5, newStudent.password)

            statement.executeUpdate()
            statement.close()
            connection.close()

            call.respondText("Ajout réussi")
        }

        // 3. Supprimer un étudiant par son ID
        delete("/students/{id}") {
            val id = call.parameters["id"]?.toIntOrNull() ?: 0
            val connection = DatabaseConfig.connect()
            val statement = connection.prepareStatement("DELETE FROM students WHERE id = ?")
            statement.setInt(1, id)

            statement.executeUpdate()
            statement.close()
            connection.close()

            call.respondText("Suppression réussie")
        }

        // 4. Rechercher un étudiant par son ID
        get("/students/{id}") {
            val id = call.parameters["id"]?.toIntOrNull() ?: 0
            val connection = DatabaseConfig.connect()
            val statement = connection.prepareStatement("SELECT id, name, age, score, password FROM students WHERE id = ?")
            statement.setInt(1, id)
            val resultSet = statement.executeQuery()

            if (resultSet.next()) {
                val student = Student(
                    resultSet.getInt("id"),
                    resultSet.getString("name"),
                    resultSet.getInt("age"),
                    resultSet.getDouble("score"),
                    password = resultSet.getString("password")
                )
                resultSet.close()
                statement.close()
                connection.close()
                call.respond(student)
            } else {
                resultSet.close()
                statement.close()
                connection.close()
                call.respondText("Étudiant introuvable")
            }
        }

        // 5. Modifier les informations de l'étudiant
        put("/students") {
            val updatedStudent = call.receive<Student>()
            val connection = DatabaseConfig.connect()
            val statement = connection.prepareStatement(
                "UPDATE students SET name = ?, age = ?, score = ?, password = ? WHERE id = ?"
            )
            statement.setString(1, updatedStudent.name)
            statement.setInt(2, updatedStudent.age)
            statement.setDouble(3, updatedStudent.score)
            statement.setString(4, updatedStudent.password)
            statement.setInt(5, updatedStudent.id)

            statement.executeUpdate()
            statement.close()
            connection.close()

            call.respondText("Modification réussie")
        }

        // Route de connexion et de consultation des notes pour l'espace étudiant
        post("/student/login") {
            val credentials = call.receive<LoginRequest>() // Réutilisation de la structure de données de connexion (id et password)
            val connection = DatabaseConfig.connect()

            // Requête combinée par ID d'étudiant et mot de passe
            val statement = connection.prepareStatement(
                "SELECT id, name, age, score, password FROM students WHERE id = ? AND password = ?"
            )
            statement.setInt(1, credentials.id)
            statement.setString(2, credentials.password)

            val resultSet = statement.executeQuery()

            if (resultSet.next()) {
                // Si trouvé, cela signifie que le compte et le mot de passe sont corrects, renvoi de toutes les informations de l'étudiant
                val student = Student(
                    id = resultSet.getInt("id"),
                    name = resultSet.getString("name"),
                    age = resultSet.getInt("age"),
                    score = resultSet.getDouble("score"),
                    password = resultSet.getString("password")
                )
                resultSet.close()
                statement.close()
                connection.close()

                call.respond(student)
            } else {
                resultSet.close()
                statement.close()
                connection.close()

                call.respond(HttpStatusCode.Unauthorized, "Numéro d'étudiant ou mot de passe incorrect")
            }
        }

        // Modifier les informations de l'étudiant par ID
        put("/students/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
            if (id == null) {
                call.respond(HttpStatusCode.BadRequest, "ID invalide")
                return@put
            }

            val updatedStudent = call.receive<Student>()
            val connection = DatabaseConfig.connect()

            // Écriture de la requête de mise à jour SQL
            val statement = connection.prepareStatement(
                "UPDATE students SET name = ?, age = ?, score = ?, password = ? WHERE id = ?"
            )
            statement.setString(1, updatedStudent.name)
            statement.setInt(2, updatedStudent.age)
            statement.setDouble(3, updatedStudent.score)
            statement.setString(4, updatedStudent.password)
            statement.setInt(5, id)

            val rowsUpdated = statement.executeUpdate()
            statement.close()
            connection.close()

            if (rowsUpdated > 0) {
                call.respond(HttpStatusCode.OK, "Étudiant mis à jour avec succès")
            } else {
                call.respond(HttpStatusCode.NotFound, "Étudiant introuvable")
            }
        }
    }
}