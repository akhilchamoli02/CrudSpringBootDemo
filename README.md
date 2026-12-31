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
  dto/          StudentRequest, StudentResponse, ExceptionDto, ValidationExceptionDto
  mapper/       StudentMapper
  exception/    GlobalExceptionHandler, ResourceNotFoundException
  filter/       LoggingFilter
```

Request flow: Controller → Service → Repository → Database

## API

| Method | Path | Description | Responses |
|---|---|---|---|
| POST | `/api/students` | Create a student | 201, 400 |
| GET | `/api/students` | List students that are not soft deleted | 200 (`[]` if none) |
| GET | `/api/students/{id}` | Get one student | 200, 404 |
| PUT | `/api/students/{id}` | Update a student | 200, 400, 404 |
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

## Validation

Requires `spring-boot-starter-validation` and `@Valid` on the `@RequestBody`. Without `@Valid`, the constraints are not checked.

| Annotation | Rejects |
|---|---|
| `@NotNull` | `null` |
| `@NotEmpty` | `null` and empty values |
| `@NotBlank` | `null`, empty and whitespace-only text |

- `@Email` accepts an empty string, so pair it with `@NotBlank`.
- A missing `int` becomes 0. A missing `Integer` stays `null`, so `@NotNull` can catch it.

## Exception handling

`@RestControllerAdvice` handles exceptions from all controllers in one place.

| Exception | Status | State |
|---|---|---|
| `MethodArgumentNotValidException` | 400 with field errors | Done |
| `ResourceNotFoundException` | 404 | Done |
| `DataIntegrityViolationException` | 409 | To do |
| Any other `Exception` | 500 with a generic message | Done |

- Do not return `ex.getMessage()` for unexpected errors. It can expose SQL and constraint names.
- The catch-all handler also turns malformed JSON and `/students/abc` into 500. Extending `ResponseEntityExceptionHandler` fixes this; then override `handleMethodArgumentNotValid` instead of declaring a separate handler for it.

## Filters and interceptors

`Request -> Filter -> DispatcherServlet -> Interceptor -> Controller`

This project has a `LoggingFilter` for demonstration. It has no interceptor yet.

| | Filter | Interceptor |
|---|---|---|
| Belongs to | Servlet container | Spring MVC |
| Interface | `Filter` | `HandlerInterceptor` |
| Methods | `init`, `doFilter`, `destroy` | `preHandle`, `postHandle`, `afterCompletion` |
| Knows the target handler | No | Yes |
| Can wrap the request or response | Yes | No |
| Typical use | Authentication, CORS, request IDs, logging | Handler-aware checks and logging |

**Interceptor methods**

- `preHandle` runs before the controller. Returning `false` stops the request.
- `postHandle` runs after the controller returns. It is skipped if the controller throws. With `@ResponseBody` or `ResponseEntity`, the response is usually already written.
- `afterCompletion` runs at the end, even after an exception, provided that interceptor's `preHandle` returned `true`.

**Example** (not part of the project yet):

```java
@Component
public class TimingInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute("startTime", System.currentTimeMillis());
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        long start = (long) request.getAttribute("startTime");
        System.out.println(request.getRequestURI() + " took " + (System.currentTimeMillis() - start) + " ms");
    }
}
```

An interceptor must be registered:

```java
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final TimingInterceptor timingInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(timingInterceptor).addPathPatterns("/api/**");
    }
}
```

**Filter questions**

- **What if `chain.doFilter` is not called?** The request never reaches the controller, so the filter must write the response.
- **How to order or limit filters?** `@Order`, or `FilterRegistrationBean` with `setOrder` and `addUrlPatterns`.
- **What is `OncePerRequestFilter`?** A Spring base class that guards against running twice for one request.
- **Does `@RestControllerAdvice` catch filter exceptions?** Normally no, because filters run outside `DispatcherServlet`.
- **Can a filter read the request body?** The stream is normally read once, so a wrapper must cache it. Not a default practice: it costs memory and can log sensitive data.
- **How to add the request ID to every log line?** Put it in MDC and remove it in `finally`.

**UUID:** a 128-bit identifier generated without a central counter, with a negligible chance of repeating. The filter uses it to match the entry and exit logs of a request.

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

**What does `merge` return?** A managed instance with the given object's values copied onto it, not the object passed in. `persist` makes the given object itself managed.

**Updating without `save()`:** inside `@Transactional`, a loaded entity is managed, so dirty checking writes its changes at commit. This project does not use it yet and calls `save()`.

**What happens with 1 lakh students?** `findAll...` loads every row and builds 1 lakh entities and DTOs, which can cause long GC pauses or `OutOfMemoryError`. Use pagination:

- Repository: `Page<Student> findAllByDeletedIsFalse(Pageable pageable)`
- Map with `page.map(studentMapper::mapToResponse)` and return `PagedModel` or a custom DTO
- Cap the size with `spring.data.web.pageable.max-page-size=100`
- `Page` runs a count query; `Slice` does not
- Large offsets are slow. For deep pages use keyset pagination: `WHERE id > :lastId ORDER BY id LIMIT 20`

## DTOs

**Why use them?** They separate the API from the database entity, so clients cannot set fields such as `id` or `deleted`.

**Naming:**

- Common: `CreateStudentRequest`, `UpdateStudentRequest`, `StudentResponse`
- Also seen: `StudentDto`
- This project currently uses `StudentRequest` and `StudentResponse`.
- Name mapper methods by direction: `mapToEntity`, `mapToResponse`.

**In production:** often separate create and update requests, records on newer Java versions, and MapStruct or hand-written mappers. Follow the codebase's convention.

**Is a DTO a dependency?** No. It only holds data, so it is not a Spring bean. Jackson creates request DTOs from JSON, and the mapper creates response DTOs with `new`.

**Map in the controller or the service?** Both are valid. This project maps in the service: the entity stays out of the web layer and the controller only handles HTTP. The cost is that the service depends on the API's DTOs.

## Java concepts

**How does `updateEntity` work when it returns `void`?** Java passes the reference by value. The mapper gets a copy of the reference to the same object, so its setters change that object. Assigning `student = new Student()` inside the method would only repoint the local copy.

**Is `Student` mutable?** Yes: it has setters and no `final` fields.

**How to make a class immutable:** make it `final`, use `private final` fields set in the constructor, add no setters and copy mutable fields defensively.

**Can a JPA entity be immutable?** Only partly. JPA needs a non-`final` class and a no-argument constructor. Without setters, an update means building a new object with the same `id` and calling `save()`. Keep entities mutable and consider records for DTOs.

**Coupling:** how much one class depends on another. Tight coupling creates a concrete dependency itself; loose coupling receives an abstraction from outside. Cohesion is how closely the contents of one class belong together. Aim for low coupling and high cohesion.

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

## Interview questions

**Architecture and DI**

1. **What happens on `POST /api/students`?** `DispatcherServlet` routes it, Jackson builds the request DTO, `@Valid` checks it, the service maps and saves it, and the response returns with 201.
2. **Why separate layers?** The controller handles HTTP, the service holds business logic and the repository handles data access.
3. **How does injection work without `@Autowired`?** Lombok generates a constructor, and Spring uses a single constructor automatically.
4. **Why constructor injection?** `final` fields, explicit dependencies and easy testing.
5. **`@Component`, `@Service`, `@Repository`, `@RestController`?** A generic bean; business logic; data access with exception translation; `@Controller` plus `@ResponseBody`.

**DTOs and REST**

6. **Why not expose the entity?** To separate the API from the database and protect fields such as `id` and `deleted`.
7. **`PUT` vs `PATCH`?** `PUT` replaces a resource, `PATCH` changes part of it. Soft delete changes one flag, though `DELETE` would express the intent better.
8. **Why 201?** It says a resource was created.
9. **`@PathVariable`, `@RequestParam`, `@RequestBody`?** URL path, query string or form data, and request body.

**JPA**

10. **How does `findByIdAndDeletedIsFalse` work?** Spring Data derives the query from the method name.
11. **Why no repository implementation?** Spring Data creates a proxy at runtime.
12. **`GenerationType.IDENTITY`?** The database generates the ID.
13. **Why avoid `ddl-auto=update` in production?** Schema changes are unreviewed and unversioned. Use Flyway or Liquibase.
14. **Two requests create the same email?** The unique constraint allows one. The other fails, currently with 500; it should be 409.

## To do

- [x] Request validation
- [x] Global exception handling with `@RestControllerAdvice`
- [x] Make `updateEntity` update the loaded entity
- [ ] Return 409 for a duplicate email
- [ ] Move the database password to `${DB_PASSWORD}`
- [ ] Change `age` to `Integer` with `@NotNull`
- [ ] Remove unused imports
- [ ] Decide whether to keep permanent delete
- [ ] `@Transactional`
- [ ] Pagination
- [ ] Unit and controller tests
- [ ] Actuator, Dockerfile, Docker Compose, CI build
