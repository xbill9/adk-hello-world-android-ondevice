# ADK Hello World for Android (Kotlin)

An Android application demonstrating Google's **Agent Development Kit (ADK)** using Kotlin (`https://developer.android.com/ai/adk`).

## Overview

This repository provides a complete Android reference app (`adk-hello-world-android-ondevice`) implementing a **local on-device AI agent** using Google's ADK Kotlin SDK. The project demonstrates:

- **Local On-Device Model Architecture**: Integrates **Gemini Nano** (via ML Kit GenAI Prompt API) and **LiteRT-LM** (for local Gemma models) for 100% offline, privacy-first AI inference.
- **Code-First ADK Agent Setup**: Configures `LlmAgent` and `AgentRunner` to orchestrate local agent execution on Android.
- **On-Device `@Tool` Capabilities**: Defines custom Kotlin tools (`formatGreeting`, `getDeviceStatus`, `getLocalModelStatus`, `getSystemMemoryInfo`, `calculateSquare`) with `@Tool` & `@Param` annotations.
- **Jetpack Compose UI**: A Material3 interface supporting local model engine selection (Gemini Nano, LiteRT-LM, Hybrid Auto), execution latency timing, and executed tool badges.
- **Gradle Version Catalog**: Centralized version management in `gradle/libs.versions.toml`.

## Key Technologies

*   **Framework:** Google Agent Development Kit (ADK) (`com.google.adk:google-adk-kotlin-core-android:0.1.0`)
*   **On-Device AI Engines:** Gemini Nano (ML Kit GenAI Prompt API), LiteRT-LM (Gemma local engine)
*   **Annotation Processor:** KSP (`com.google.adk:google-adk-kotlin-processor:0.1.0`)
*   **UI:** Android Jetpack Compose + Material3
*   **Language:** Kotlin 2.0.21
*   **Android Target:** compileSdk 35, minSdk 26, targetSdk 35
*   **Build Tool:** Gradle 9.2.1

## Prerequisites

- **Android SDK** (compileSdk 34 installed)
- **Java JDK 17+**
- **Android Studio** (or Gradle command line)

## Building the Project

Compile the debug APK:
```bash
make build
# Or:
./gradlew assembleDebug
```

Output APK will be generated at `build/outputs/apk/debug/app-debug.apk`.

## Running Unit Tests

Run unit tests for ADK tools and agent service:
```bash
make test
# Or:
./gradlew test
```

## Project Structure

```
adk-hello-world-android/
├── build.gradle.kts                      # Main Android module build configuration
├── settings.gradle.kts                   # Project configuration and repository settings
├── gradle/libs.versions.toml            # Version catalog
├── src/
│   ├── main/
│   │   ├── AndroidManifest.xml          # Android app manifest
│   │   └── kotlin/com/example/adk/android/
│   │       ├── MainActivity.kt          # Jetpack Compose UI Activity
│   │       ├── agent/
│   │       │   └── AdkAgentService.kt   # ADK LlmAgent setup & runner execution
│   │       ├── tools/
│   │       │   └── DeviceTools.kt       # ADK @Tool definitions
│   │       └── ui/
│   │           ├── AgentUiState.kt      # Chat state model
│   │           ├── AgentViewModel.kt    # ViewModel connecting UI to ADK Service
│   │           └── theme/Theme.kt       # Material3 theme tokens
│   └── test/
│       └── kotlin/com/example/adk/android/
│           └── DeviceToolsTest.kt       # Unit test suite
└── Makefile                             # Build and test targets
```

## Available ADK Tools

1. **`formatGreeting(name)`**
   - Returns a formatted greeting string for the requested user name.
2. **`getDeviceStatus()`**
   - Retrieves active device capability information and ADK status.
3. **`calculateSquare(number)`**
   - Computes square calculations.

## Code Formatting

*   Check linting: `./gradlew ktlintCheck`
*   Fix formatting: `./gradlew ktlintFormat`

## Documentation

- [Google Agent Development Kit (ADK) for Android](https://developer.android.com/ai/adk)
