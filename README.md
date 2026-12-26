# CrudSpringBootDemo

A student management REST API built with Spring Boot, used as a learning project. This README also collects the questions, mistakes and review points that came up while building it.

## Tech stack

- Java 21
- Spring Boot 4.2.1 (Web MVC, Data JPA)
- MySQL
- Lombok
- Maven

## Project structure

```
src/main/java/com/akhil/crudspringbootdemo/
  controller/   StudentController
  service/      StudentService
  repository/   StudentRepository
  entity/       Student
  dto/          StudentRequest, StudentResponse
  mapper/       StudentMapper
```

Request flow: Controller → Service → Repository → Database

## API

| Method | Path | Description | Responses |
|---|---|---|---|
| POST | `/api/students` | Create a student | 201 |
| GET | `/api/students` | List students that are not soft deleted | 200 (`[]` if none) |
| GET | `/api/students/{id}` | Get one student | 200, 404 |
| PUT | `/api/students/{id}` | Update a student | 200, 404 |
| PATCH | `/api/students/{id}` | Soft delete | 200, 404 |
| DELETE | `/api/students/{id}` | Permanent delete | 200, 404 |

Sample request body:

```json
{
  "name": "Asha",
  "rollNo": 1,
  "email": "asha@example.com",
  "age": 21,
  "course": "BCA"
}
```

## Running locally

1. Create a MySQL database.
2. Set the connection in `application.properties`. Keep the password out of Git:
   ```properties
   spring.datasource.url=jdbc:mysql://localhost:3306/your_database
   spring.datasource.username=your_username
   spring.datasource.password=${DB_PASSWORD}
   ```
3. Set the `DB_PASSWORD` environment variable.
4. Run `mvn spring-boot:run`.

---

# Learning notes

## REST and status codes

**Which status when nothing is found?**

| Request | Situation | Response |
|---|---|---|
| `GET /students/99` | That student does not exist | 404 |
| `GET /students` | The collection is empty | 200 with `[]` |

- `ResponseEntity.ok().build()` sends an empty body, not `[]`.
- 204 also has no body, so a frontend expecting an array gets `null`.
- `ok(body)` means 200. For 201, use `ResponseEntity.status(HttpStatus.CREATED).body(...)`.

## Mistakes found in review

| Mistake | Effect | Fix |
|---|---|---|
| `@PutMapping` without `/{id}` | Update did not work | `@PutMapping("/{id}")` |
| 204 for a missing student on update | Looked like success | Return 404 |
| Client could send `id` in POST | Overwrote an existing student | Leave `id` out of the request DTO |
| POST changed to 200 during refactor | Wrong status | Return 201 |
| Dates set by hand | Soft delete missed `lastUpdateDate` | Hibernate timestamp annotations |

## JPA and Hibernate

**Why does `save()` sometimes insert and sometimes update?**
Spring Data checks whether the entity is new. With a `Long id`, a `null` ID means new, so it is persisted (insert). Otherwise it is merged, which updates the existing row.

**Soft delete:** set `deleted = true` instead of removing the row, and filter reads with methods such as `findByIdAndDeletedIsFalse`. A deleted student still holds its unique email.

**Audit timestamps:**

```java
@CreationTimestamp
@Column(updatable = false)
private LocalDateTime createdDate;

@UpdateTimestamp
private LocalDateTime lastUpdateDate;
```

**`@Transactional`:** runs a method in one transaction, so its database work commits or rolls back together. By default, rollback happens for unchecked exceptions and errors, not checked exceptions.

## DTOs

**Why use them?** They separate the API from the database entity, so clients cannot set fields such as `id` or `deleted`.

**Naming:**

- Common: `CreateStudentRequest`, `UpdateStudentRequest`, `StudentResponse`
- Also seen: `StudentDto`
- This project currently uses `StudentRequest` and `StudentResponse`.
- Name mapper methods by direction: `mapToEntity`, `mapToResponse`.

**In production:** often separate create and update requests, records on newer Java versions, and MapStruct or hand-written mappers. Follow the codebase's convention.

**Is a DTO a dependency?** No. It only holds data, so it is not a Spring bean. Jackson creates request DTOs from JSON, and the mapper creates response DTOs with `new`.

## Lombok

**What is it?** An annotation processor that generates boilerplate at compile time.

**Where are the getters and setters?** In the compiled `.class` file, not the source:

```bash
mvn clean compile
javap -p -cp target/classes com.akhil.crudspringbootdemo.entity.Student
```

| Annotation | Generates |
|---|---|
| `@Getter`, `@Setter` | Accessors |
| `@NoArgsConstructor` | Empty constructor |
| `@AllArgsConstructor` | Constructor with every field |
| `@RequiredArgsConstructor` | Constructor for `final` fields |
| `@Builder` | Builder pattern |
| `@Slf4j` | A `log` field |

**Is it useful in production?** Yes, it is widely used. Avoid `@Data` on JPA entities: its `equals`, `hashCode` and `toString` can trigger lazy loading, recurse in two-way relationships or break sets.

## Maven scopes

| Scope | Compile | Test | Runtime | Example |
|---|---|---|---|---|
| `compile` (default) | Yes | Yes | Yes | Spring Boot starters |
| `provided` | Yes | Yes | No, supplied elsewhere | Servlet API, Lombok |
| `runtime` | No | Yes | Yes | MySQL driver |
| `test` | No | Yes | No | JUnit |

- Lombok with `compile` scope works, but ships an unneeded library.
- Lombok with `runtime` scope breaks the build, because the compiler cannot see it.
- Spring Boot's executable JAR can still include `provided` dependencies. Exclude Lombok in `spring-boot-maven-plugin` to leave it out.

## Dependency injection

| Type | Use | Note |
|---|---|---|
| Constructor | Required dependencies (preferred) | Allows `final` fields and easy testing |
| Setter | Optional dependencies | Object can exist without them |
| Field | Best avoided | Harder to test |

**Two beans of the same type?**

- `@Primary` on an implementation makes it the default.
- `@Qualifier("beanName")` at the injection point picks one, and takes priority over `@Primary`.
- To use `@Qualifier` with `@RequiredArgsConstructor`, add this to `lombok.config`:
  ```
  lombok.copyableAnnotations += org.springframework.beans.factory.annotation.Qualifier
  ```

## Git and GitHub

**"LF will be replaced by CRLF":** a warning about line endings between operating systems. The files are still staged. A `.gitattributes` file can make the rule explicit.

**No PR prompt after pushing:** a push does not create a PR. For work on `dev`, open Pull requests → New pull request, with base `main` and compare `dev`.

**History:**

- Commits: the commits link on the Code tab, or `git log --oneline --graph --all`
- PRs: the Pull requests tab, including the Closed filter

## Deploying Spring Boot in production

Merge → build and test → scan → build Docker image → deploy to dev, QA and production.

- Often runs on Kubernetes; some systems still deploy WAR files to application servers
- Config through profiles and environment variables, secrets in a vault
- Health checks with Actuator, plus central logs and metrics
- Schema changes with Flyway or Liquibase rather than `ddl-auto=update`

## To do

- [ ] Request validation (`spring-boot-starter-validation`, `@Valid`, `@NotBlank`, `@Email`)
- [ ] Global exception handling with `@RestControllerAdvice`
- [ ] Return 409 for a duplicate email
- [ ] Decide whether to keep permanent delete
- [ ] Make `updateEntity` update the loaded entity
- [ ] Pagination
- [ ] Unit and controller tests
- [ ] Actuator, Dockerfile, Docker Compose, CI build
