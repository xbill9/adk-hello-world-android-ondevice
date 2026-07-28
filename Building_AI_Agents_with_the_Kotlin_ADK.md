# Building AI Agents with the Kotlin ADK on Android

This guide explains how to build AI agents on Android using **Google's Agent Development Kit (ADK)** (`https://developer.android.com/ai/adk`) with Kotlin.

## Overview

The Google ADK for Android is a code-first framework enabling developers to construct, evaluate, and run AI agents on mobile devices. Key architecture features include:

- **On-Device & Hybrid Agent Capabilities**: Leveraging local on-device models (such as Gemini Nano via ML Kit GenAI APIs) alongside cloud orchestrators.
- **Code-First Definition**: Writing agent instructions, tools, and execution pipelines directly in Kotlin.
- **KSP Annotation Processing**: Generating tool schemas using `@Tool` and `@Param` annotations without runtime reflection overhead.
- **Jetpack Compose UI Integration**: Connecting Kotlin StateFlow and ViewModels to real-time agent output streams.

## Key Architecture Components

### 1. Agent Tools (`DeviceTools.kt`)

Tools are defined as Kotlin classes with `@Tool`-annotated methods:

```kotlin
class DeviceTools {
    @Tool
    fun formatGreeting(
        @Param("The name to include in the greeting") name: String
    ): String {
        return "Hello, $name! Greetings from ADK Kotlin on Android."
    }

    @Tool
    fun getDeviceStatus(): String {
        return "Device: Android | ADK Version: 0.1.0 | Status: Active & Ready"
    }
}
```

### 2. ADK Agent & Runner (`AdkAgentService.kt`)

Initialize `LlmAgent` with system instructions and register tools:

```kotlin
val agent = LlmAgent(
    name = "AndroidAssistantAgent",
    model = Gemini(name = "gemini-2.0-flash"),
    instruction = Instruction("You are a helpful AI Assistant running on Android with ADK."),
    tools = listOf(
        deviceTools::formatGreeting,
        deviceTools::getDeviceStatus
    )
)

val runner = AgentRunner(agent = agent)
```

### 3. UI State Management (`AgentViewModel.kt` & `MainActivity.kt`)

State updates flow asynchronously from the `AdkAgentService` into Kotlin `StateFlow` and render in Jetpack Compose elements.

## Build and Testing Workflow

- **Build Debug APK**: `./gradlew assembleDebug` or `make build`
- **Run Tests**: `./gradlew test` or `make test`
- **Check Style**: `./gradlew ktlintCheck`
