package com.example.adk.android

import com.example.adk.android.agent.AdkAgentService
import com.example.adk.android.tools.DeviceTools
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DeviceToolsTest {
    private val tools = DeviceTools()

    @Test
    fun testFormatGreeting() {
        val greeting = tools.formatGreeting("Alice")
        assertEquals("Hello, Alice! Greetings from ADK Kotlin on Android.", greeting)
    }

    @Test
    fun testGetDeviceStatus() {
        val status = tools.getDeviceStatus()
        assertTrue(status.contains("Android"))
        assertTrue(status.contains("ADK Version"))
    }

    @Test
    fun testCalculateSquare() {
        val result = tools.calculateSquare(4.0)
        assertEquals("The square of 4.0 is 16.0", result)
    }

    @Test
    fun testGetLocalModelStatus() {
        val status = tools.getLocalModelStatus()
        assertTrue(status.contains("Local Model Engine: Active"))
        assertTrue(status.contains("Memory"))
    }

    @Test
    fun testGetSystemMemoryInfo() {
        val memInfo = tools.getSystemMemoryInfo()
        assertTrue(memInfo.contains("System Memory Info"))
    }

    @Test
    fun testAgentProcessQuery() =
        runBlocking {
            val service = AdkAgentService()
            val response = service.processQuery("Greet Alice")
            assertTrue(response.isSuccess)
            assertTrue(response.outputText.contains("Alice"))
            assertEquals(1, response.toolsExecuted.size)
            assertTrue(response.executionTimeMs >= 0L)
        }

    @Test
    fun testAgentModelSwitching() =
        runBlocking {
            val service = AdkAgentService()
            service.setLocalModelType(com.example.adk.android.agent.LocalModelType.LITERT_LM_GEMMA)
            val response = service.processQuery("Check model engine status")
            assertTrue(response.isSuccess)
            assertEquals("LiteRT-LM (Gemma 4 Local)", response.modelName)
            assertTrue(response.toolsExecuted.contains("getLocalModelStatus()"))
        }
}
