# WARP.md

This file provides guidance to WARP (warp.dev) when working with code in this repository.

## Project Overview
This is a Spring Boot application using Thymeleaf as the templating engine for server-side rendering of HTML pages.

## Common Commands

### Building and Running
```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Run with a specific profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Package as JAR
mvn clean package

# Run the packaged JAR
java -jar target/*.jar
```

### Testing
```bash
# Run all tests
mvn test

# Run a specific test class
mvn test -Dtest=ClassName

# Run a specific test method
mvn test -Dtest=ClassName#methodName

# Run tests with coverage
mvn clean test jacoco:report
```

### Code Quality
```bash
# Check code style (if checkstyle is configured)
mvn checkstyle:check

# Run static analysis (if spotbugs/pmd is configured)
mvn spotbugs:check
mvn pmd:check

# Format code (if maven-formatter is configured)
mvn formatter:format
```

## Architecture

### Typical Structure
- **Controllers**: Handle HTTP requests and return view names for Thymeleaf rendering
- **Services**: Business logic layer
- **Repositories**: Data access layer (typically Spring Data JPA)
- **Models/Entities**: Domain objects and JPA entities
- **DTOs**: Data Transfer Objects for API communication
- **Templates** (`src/main/resources/templates/`): Thymeleaf HTML templates
- **Static Resources** (`src/main/resources/static/`): CSS, JavaScript, images

### Key Patterns
- **MVC Pattern**: Controllers return view names that map to Thymeleaf templates
- **Dependency Injection**: Use `@Autowired` or constructor injection (constructor injection preferred)
- **Request Mapping**: Controllers use `@GetMapping`, `@PostMapping`, etc.
- **Model Attributes**: Use `Model` or `ModelAndView` to pass data to templates
- **Thymeleaf Syntax**: Templates use `th:*` attributes for dynamic content

### Thymeleaf Template Integration
- Template files go in `src/main/resources/templates/`
- Controllers return template names without `.html` extension
- Use `th:object`, `th:field`, `th:text`, `th:each` for data binding
- Fragments can be defined with `th:fragment` and included with `th:replace` or `th:insert`

### Configuration
- Application properties in `src/main/resources/application.properties` or `application.yml`
- Profile-specific configs: `application-{profile}.properties`
- Bean configuration typically in `@Configuration` classes

## Development Notes

### Spring Boot Dependencies
Typical dependencies for this stack:
- `spring-boot-starter-web`: Core web functionality
- `spring-boot-starter-thymeleaf`: Thymeleaf integration
- `spring-boot-starter-data-jpa`: Database access (if using JPA)
- `spring-boot-devtools`: Hot reload during development

### Hot Reload
When using `spring-boot-devtools`, changes to templates are reflected immediately. Java code changes require a build trigger (IDE-dependent).

### Common Issues
- **Template not found**: Ensure template name matches controller return value and file exists in `templates/` directory
- **Port conflicts**: Default port is 8080, change with `server.port` property
- **Thymeleaf caching**: Disable in dev with `spring.thymeleaf.cache=false`
