# Gemini Code Assistant Context

This document provides context for the Gemini Code Assistant to understand the project and assist in development.

## Project Overview

This is an **Android application built with Kotlin using Google's Agent Development Kit (ADK)** (`https://developer.android.com/ai/adk`). It showcases how to integrate code-first AI agents, custom `@Tool` capabilities, KSP annotation processing, and Jetpack Compose UI on Android.

## Key Technologies

*   **Language:** Kotlin 2.0.21
*   **Agent Framework:** Google Agent Development Kit (ADK) Kotlin (`com.google.adk:google-adk-kotlin-core-android:0.1.0`)
*   **Android CLI:** Command-line interface for agent-first Android development, automated builds, project scaffolding, and device management (`https://developer.android.com/tools/agents/android-cli`)
*   **Annotation Processing:** KSP (`com.google.adk:google-adk-kotlin-processor:0.1.0`)
*   **UI Framework:** Jetpack Compose with Material3
*   **Android Target:** compileSdk 34, minSdk 24, targetSdk 34
*   **Build Tool:** Gradle 9.2.1 (Kotlin DSL with Version Catalog)
*   **Style Guide:** [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html) (Enforced by `ktlint`)

## Project Structure

### Source Code (`src/main/kotlin/com/example/adk/android/`)

*   **`MainActivity.kt`**: Main Android Activity providing a Jetpack Compose user interface for chatting with the ADK agent, sending queries, and visualizing executed tools.
*   **`agent/AdkAgentService.kt`**: Core ADK Agent initialization using `LlmAgent`, system instructions (`Instruction`), and `AgentRunner` execution logic.
*   **`tools/DeviceTools.kt`**: Contains ADK `@Tool` definitions (`formatGreeting`, `getDeviceStatus`, `calculateSquare`) with `@Param` metadata.
*   **`ui/`**: Contains `AgentViewModel.kt` for StateFlow state management, `AgentUiState.kt` data structures, and Material3 theme (`theme/Theme.kt`).

### Build & Config

*   **`gradle/libs.versions.toml`**: Gradle Version Catalog specifying AGP, Kotlin, ADK SDK, AndroidX, and Compose dependencies.
*   **`build.gradle.kts`**: Android Application module build configuration using `com.android.application`, `org.jetbrains.kotlin.android`, `ksp`, and Compose features.
*   **`settings.gradle.kts`**: Project name (`adk-hello-world-android`) and Gradle repository settings (`google()`, `mavenCentral()`).
*   **`src/main/AndroidManifest.xml`**: Android Manifest declaring `MainActivity` and internet permissions.
*   **`Makefile`**: Development shortcuts (`make build`, `make test`, `make lint`).

## Development Setup & Commands

1.  **Build Android APK (Debug):**
    ```bash
    make build
    # or
    ./gradlew assembleDebug
    ```

2.  **Run Unit Tests:**
    ```bash
    make test
    # or
    ./gradlew test
    ```

3.  **Check & Fix Formatting:**
    ```bash
    ./gradlew ktlintCheck
    ./gradlew ktlintFormat
    ```

4.  **Android CLI Setup & Initialization:**
    ```bash
    # Perform initial agent setup & skill installation
    android init

    # Update Android CLI to latest version
    android update
    ```

## Resources

*   **Android ADK Documentation:** [https://developer.android.com/ai/adk](https://developer.android.com/ai/adk)
*   **Android Developer Tools:** [https://developer.android.com/tools](https://developer.android.com/tools)
*   **Android CLI Documentation:** [https://developer.android.com/tools/agents/android-cli](https://developer.android.com/tools/agents/android-cli)
*   **Google ADK Kotlin Repository:** [https://github.com/google/adk-kotlin](https://github.com/google/adk-kotlin)
*   **Jetpack Compose First App Codelab:** [https://developer.android.com/codelabs/basic-android-kotlin-compose-first-app](https://developer.android.com/codelabs/basic-android-kotlin-compose-first-app)
