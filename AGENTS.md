# AGENTS.md

This repository contains two parallel implementations of the Perfume product:

- backend/perfume-api: the active Spring Boot API and the main target for feature work.
- perfume_jsp: a legacy JSP/Servlet implementation that should be treated as historical unless a migration task explicitly calls for changes there.

## Working conventions

- Prefer small, targeted changes that preserve current behavior.
- Keep backend changes aligned with the existing package structure under com.perfume.perfume_api.
- Follow the existing Spring Boot patterns: controller/service/repository/entity layers, constructor-based injection, and Lombok-supported DTOs.
- When extending controllers, keep response handling consistent with the existing ApiResponse wrapper.
- For product behavior, use docs/functional-spec-v3.md as the reference for feature intent and scope.

## Build and validation

From backend/perfume-api, use the Maven wrapper for verification:

- ./mvnw -q -DskipTests compile
- ./mvnw test
- ./mvnw -q test-compile

The current backend targets Java 25 and Spring Boot 4.0.x, so dependency or plugin changes should be checked against that baseline first.

## Project-specific notes

- The main backend configuration lives in backend/perfume-api/src/main/resources/application.properties.
- The API uses JPA and PostgreSQL; keep database-related changes deliberate and compatible with the existing setup.
- Swagger UI is exposed at /swagger-ui.html.
- User-related domain objects use a Firebase-style firebaseUid field, so keep that naming convention intact when editing related DTOs, entities, repositories, or services.
- Avoid hardcoding secrets or committing credentials. Prefer environment variables or local-only overrides for sensitive settings.

## Files to inspect first

- backend/perfume-api/pom.xml
- backend/perfume-api/src/main/java/com/perfume/perfume_api/controller
- backend/perfume-api/src/main/java/com/perfume/perfume_api/service
- backend/perfume-api/src/main/resources/application.properties
- docs/functional-spec-v3.md
