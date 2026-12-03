# Student Management System (Web, Maven)

A Servlet/JSP web application to add, view, update and delete students, stored in MySQL.
Built and packaged with **Maven** as a WAR file and deployed on **Apache Tomcat 10.1**.

## Technologies

- Java 17+, Jakarta Servlet 6 / JSP
- MySQL 8 with JDBC (DAO pattern)
- HTML, CSS, JavaScript (form validation)
- Maven (build and dependency management)

## Project structure (standard Maven layout)

```
pom.xml                      Maven build file (dependencies, WAR packaging)
src/main/java                Servlets, filter, DAO, service, model
src/main/resources           db.properties (database settings)
src/main/webapp              JSP, HTML, CSS, JS, WEB-INF/web.xml
target/                      Build output (created by Maven, not in git)
```

## Dependencies (pom.xml)

| Dependency | Scope | Why |
|---|---|---|
| jakarta.servlet-api 6.0.0 | provided | Tomcat already supplies it, so it is not packed into the WAR |
| mysql-connector-j 9.1.0 | compile | JDBC driver, packed into `WEB-INF/lib` |

## Setup

1. Create the database once in MySQL: `CREATE DATABASE thirdbatchdb;`
   (the `student` table is created automatically).
2. Copy `src/main/resources/db.properties.example` to `db.properties` and set your MySQL password.
   `db.properties` is in `.gitignore`, so the password is never pushed.

## Build and run

```
mvn clean package
```

This compiles the code and creates `target/StudentManagementSystem_maven.war`.
Copy it into Tomcat's `webapps` folder and open
http://localhost:8080/StudentManagementSystem_maven/ (login: admin / admin).

On Windows, `run.bat` does all of this in one step.

## Maven commands used

| Command | What it does |
|---|---|
| `mvn clean` | Deletes the `target` folder |
| `mvn compile` | Compiles `src/main/java` |
| `mvn package` | Compiles and builds the WAR file |
| `mvn clean package` | Fresh build from scratch |
