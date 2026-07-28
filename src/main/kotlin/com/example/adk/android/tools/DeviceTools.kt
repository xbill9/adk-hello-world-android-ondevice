package com.example.adk.android.tools

import com.google.adk.kt.annotations.Param
import com.google.adk.kt.annotations.Tool

/**
 * ADK Tool definitions for Android.
 * Uses `@Tool` and `@Param` annotations processed by KSP.
 */
class DeviceTools {
    /**
     * Formats a greeting string for the agent.
     */
    @Tool
    fun formatGreeting(
        @Param("The name to include in the greeting") name: String,
    ): String {
        val safeName = name.ifBlank { "World" }
        return "Hello, $safeName! Greetings from ADK Kotlin on Android."
    }

    /**
     * Returns current device status information.
     */
    @Tool
    fun getDeviceStatus(): String {
        return "Device: Android | ADK Version: 0.1.0 | Status: Active & Ready"
    }

    /**
     * Performs a square calculation.
     */
    @Tool
    fun calculateSquare(
        @Param("The number to calculate square for") number: Double,
    ): String {
        val result = number * number
        return "The square of $number is $result"
    }

    /**
     * Retrieves status details of the local on-device AI model engine.
     */
    @Tool
    fun getLocalModelStatus(): String {
        val runtime = Runtime.getRuntime()
        val freeMemMb = runtime.freeMemory() / (1024 * 1024)
        val maxMemMb = runtime.maxMemory() / (1024 * 1024)
        return "Local Model Engine: Active (On-Device) | Memory: ${freeMemMb}MB free of ${maxMemMb}MB | SDK: Android API 35"
    }

    /**
     * Returns system environment information for local agent execution.
     */
    @Tool
    fun getSystemMemoryInfo(): String {
        val runtime = Runtime.getRuntime()
        val totalMemMb = runtime.totalMemory() / (1024 * 1024)
        val maxMemMb = runtime.maxMemory() / (1024 * 1024)
        return "System Memory Info: Allocated ${totalMemMb}MB / Max ${maxMemMb}MB"
    }
}
