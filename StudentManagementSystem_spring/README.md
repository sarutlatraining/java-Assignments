# Student Management System (Spring Boot)

The same Student Management System, rebuilt with **Spring Boot**.
It uses the same MySQL table (`student` in `thirdbatchdb`) as the Servlet/JSP version.

- Web pages: http://localhost:8081/students
- REST API: http://localhost:8081/api/students

## Technologies

- Java 17+, Spring Boot 4.1 (embedded Tomcat, no separate server needed)
- Spring MVC (`@Controller`, `@RestController`)
- Thymeleaf templates (instead of JSP)
- Spring JDBC (`JdbcTemplate`) with MySQL
- Bean Validation (`@NotNull`, `@Min`, `@Max`, `@Email`, `@Pattern`)
- Maven

## Project structure (layered architecture)

```
com.chandra.sms
├── StudentManagementApplication   @SpringBootApplication - main class, starts everything
├── model/Student                  data + validation rules + total/percentage/grade
├── repository/StudentRepository   @Repository - SQL with JdbcTemplate
├── service/StudentService         @Service - business rules, @Transactional
├── controller/StudentController   @Controller - web pages (Thymeleaf)
├── controller/StudentRestController  @RestController - JSON REST API
├── controller/ApiExceptionHandler @RestControllerAdvice - JSON error responses
└── exception/                     StudentNotFoundException, DuplicateStudentException
```

## Spring concepts used

| Concept | Where |
|---|---|
| IoC container (Spring creates and manages objects = beans) | `@SpringBootApplication` scans and creates all beans |
| Dependency Injection (constructor injection) | `StudentService` gets `StudentRepository`; controllers get `StudentService` |
| Stereotype annotations | `@Controller`, `@RestController`, `@Service`, `@Repository` |
| Auto-configuration | DataSource, JdbcTemplate, Tomcat, Thymeleaf are configured from `application.properties` |
| Spring MVC request mapping | `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping`, `@PathVariable`, `@RequestBody`, `@ModelAttribute` |
| Model and View | `Model` attributes rendered by Thymeleaf templates |
| Validation | `@Valid` + `BindingResult` (forms), JSON 400 errors (REST) |
| Post/Redirect/Get + flash messages | `RedirectAttributes.addFlashAttribute` |
| Transactions | `@Transactional` on service methods |
| Exception handling | `@RestControllerAdvice` + `@ExceptionHandler` |
| Externalized configuration | `application.properties`, `db.properties` (password), `messages.properties` |
| Database initialization | `schema.sql` runs on startup |
| Java 8 features | lambdas (`RowMapper`), `Optional`, streams (class average) |

## REST API

| Method | URL | Result |
|---|---|---|
| GET | `/api/students` | all students (200) |
| GET | `/api/students/{id}` | one student (200) or 404 |
| POST | `/api/students` | add (201), duplicate (409), invalid (400) |
| PUT | `/api/students/{id}` | update (200), 404 or 400 |
| DELETE | `/api/students/{id}` | delete (204) or 404 |

Example:

```
curl -X POST http://localhost:8081/api/students -H "Content-Type: application/json" -d "{\"stdid\":201,\"stdname\":\"Ravi\",\"stdmobileno\":9123456789,\"stdemailid\":\"ravi@gmail.com\",\"stdm1marks\":70,\"stdm2marks\":80,\"stdm3marks\":90}"
```

## Setup

1. MySQL must be running with the `thirdbatchdb` database.
2. Copy `src/main/resources/db.properties.example` to `db.properties` and put your MySQL password in it
   (`db.properties` is in `.gitignore`, so the password is never pushed).

## Run

- **Windows:** double-click `run.bat`
- **Maven:** `mvn spring-boot:run`
- **Eclipse:** Import → Maven → Existing Maven Projects, then right-click
  `StudentManagementApplication.java` → Run As → Java Application

Then open http://localhost:8081/students
