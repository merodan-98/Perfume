# Copilot instructions for Perfume

## Repository shape

- The active backend is under backend/perfume-api.
- The older JSP implementation under perfume_jsp is legacy material and should not be the default target for new work unless the task specifically mentions migration or compatibility.

## Backend guidance

- Follow the existing Spring Boot package layout under com.perfume.perfume_api.
- Keep controllers, services, repositories, entities, and DTOs organized in their current layers.
- Preserve the ApiResponse response style used by controllers.
- When changing user or auth-related flows, keep the firebaseUid field convention intact.

## Verification commands

Run checks from backend/perfume-api:

- ./mvnw -q -DskipTests compile
- ./mvnw test
- ./mvnw -q test-compile

## Reference docs

- docs/functional-spec-v3.md for feature intent
- backend/perfume-api/HELP.md for build and framework references
