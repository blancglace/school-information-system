package com.example.studentserver
import java.sql.Connection
import java.sql.DriverManager
import java.sql.Statement
object DatabaseConfig {
    //Le fichier de base de données est enregistré à la racine du projet sous le nom student_db.mv.db
    private const val DB_URL = "jdbc:h2:./student_db;AUTO_SERVER=TRUE"
    private const val DB_USER = "sa"
    private const val DB_PASSWORD = ""
    fun connect(): Connection {
        Class.forName("org.h2.Driver")
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)
    }
    fun init() {
        val connection = connect()
        val statement: Statement = connection.createStatement()
        // Crée automatiquement la table "students" si elle n'existe pas
        statement.execute("""
            CREATE TABLE IF NOT EXISTS students (
                id INT PRIMARY KEY,
                name VARCHAR(255),
                age INT,
                score DOUBLE,
                password VARCHAR(255)
            )
        """)
        statement.close()
        connection.close()
        println("Initialisation de la base de données H2 réussie！")
    }
}