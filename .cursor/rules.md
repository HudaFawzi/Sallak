# Sallak KMP Project Rules


## Project Overview

- Sallak is a Kotlin Multiplatform cloud storage app similar to iCloud and Google Drive.
- Kotlin Multiplatform project targeting Android and iOS.
- Shared module contains business logic AND Compose Multiplatform UI.
- Android and iOS must use shared UI.
- Follow SOLID principles.
- Write scalable, production-ready code.
- Prefer simplicity over unnecessary complexity.

-----------------

## Architecture

- Use Clean Architecture inside the shared module.
- Separate the following packages clearly:
  - ui
  - presentation
  - domain
  - data
  - network
- Strict layer separation:
  - UI depends only on presentation.
  - Presentation depends only on domain.
  - Domain must not depend on any other layer.
  - Data implements domain interfaces.
  - Network is used only inside data layer.
- Use Repository pattern.
- Use UseCases for all business operations.
- No business logic inside composables.
- No API calls inside ViewModel.

-----------------

## State Management

- Use StateFlow for state management.
- Expose immutable StateFlow.
- UI state must be represented using a sealed UiState class:
  - Loading
  - Success
  - Error
- Handle errors explicitly.
- Avoid mutable state exposed to UI.

-----------------

## Networking

- Use Ktor client.
- All API calls must be inside network layer.
- Network responses must be mapped to domain models.
- Never expose DTOs outside data layer.
- Handle network errors gracefully.

-----------------

## UI Rules (Compose Multiplatform)

- Use Compose Multiplatform only.
- Follow unidirectional data flow.
- Keep composables small and reusable.
- Avoid large composable functions.
- Avoid business logic inside composables.
- Hoist state properly.
- Use clear naming conventions.
- No hardcoded strings (prepare for localization).

-----------------

## Code Quality

- Avoid god classes.
- Avoid long functions (>50 lines).
- Use meaningful variable and function names.
- Prefer composition over inheritance.
- Write code that is easy to test.
- Keep ViewModels lightweight.