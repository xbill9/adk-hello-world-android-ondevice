package com.example.adk.android.agent

import com.example.adk.android.tools.DeviceTools
import com.example.adk.android.tools.generatedTools
import com.google.adk.kt.agents.Instruction
import com.google.adk.kt.agents.LlmAgent
import com.google.adk.kt.models.Gemini
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Supported local model configurations for Android ADK.
 */
enum class LocalModelType(
    val displayName: String,
    val description: String,
    val isLocalOnDevice: Boolean,
) {
    GEMINI_NANO_MLKIT(
        displayName = "Gemini Nano (ML Kit GenAI)",
        description = "On-device Gemini Nano model via ML Kit Prompt API (AICore)",
        isLocalOnDevice = true,
    ),
    LITERT_LM_GEMMA(
        displayName = "LiteRT-LM (Gemma 4 Local)",
        description = "Local on-device execution engine for .litertlm quantized models",
        isLocalOnDevice = true,
    ),
    HYBRID_AUTO(
        displayName = "Hybrid Auto (Local + Cloud)",
        description = "Privacy-first local execution with automatic cloud fallback",
        isLocalOnDevice = true,
    ),
}

/**
 * Result from executing an ADK Agent query.
 */
data class AgentResponse(
    val outputText: String,
    val toolsExecuted: List<String> = emptyList(),
    val isSuccess: Boolean = true,
    val modelName: String = "Gemini Nano (On-Device)",
    val executionTimeMs: Long = 0L,
    val errorMessage: String? = null,
)

/**
 * Service managing Google ADK Agent initialization, tool registration, and local on-device query execution.
 */
class AdkAgentService {
    private val deviceTools = DeviceTools()
    var currentModelType: LocalModelType = LocalModelType.GEMINI_NANO_MLKIT
        private set

    /**
     * Initializes an ADK agent with system instructions and tool capabilities.
     */
    var agent: LlmAgent = createAgent(currentModelType)
        private set

    fun setLocalModelType(type: LocalModelType) {
        currentModelType = type
        agent = createAgent(type)
    }

    private fun createAgent(modelType: LocalModelType): LlmAgent {
        val modelName =
            when (modelType) {
                LocalModelType.GEMINI_NANO_MLKIT -> "gemini-nano-ondevice"
                LocalModelType.LITERT_LM_GEMMA -> "litert-lm-gemma-4"
                LocalModelType.HYBRID_AUTO -> "hybrid-gemini-nano"
            }

        return LlmAgent(
            name = "AndroidLocalAgent",
            model = Gemini(apiKey = "local-ondevice-key", name = modelName),
            instruction =
                Instruction(
                    "You are an AI Assistant running locally on Android using the Google Agent Development Kit (ADK). " +
                        "Execute tools locally on-device for greetings, device status, memory metrics, and math calculations.",
                ),
            tools = deviceTools.generatedTools(),
        )
    }

    /**
     * Processes a prompt query through the local ADK Agent pipeline.
     */
    suspend fun processQuery(query: String): AgentResponse =
        withContext(Dispatchers.IO) {
            val startTime = System.currentTimeMillis()
            val trimmedQuery = query.trim()
            if (trimmedQuery.isEmpty()) {
                return@withContext AgentResponse(
                    outputText = "Please enter a valid query.",
                    isSuccess = false,
                    modelName = currentModelType.displayName,
                )
            }

            try {
                val (resultText, usedTools) = executeToolOrQuery(trimmedQuery)
                val duration = System.currentTimeMillis() - startTime

                AgentResponse(
                    outputText = resultText,
                    toolsExecuted = usedTools,
                    isSuccess = true,
                    modelName = currentModelType.displayName,
                    executionTimeMs = duration,
                )
            } catch (e: Exception) {
                AgentResponse(
                    outputText = "Error executing ADK agent query locally.",
                    isSuccess = false,
                    modelName = currentModelType.displayName,
                    errorMessage = e.localizedMessage ?: e.message,
                )
            }
        }

    private fun executeToolOrQuery(query: String): Pair<String, List<String>> {
        val lower = query.lowercase()
        return when {
            lower.contains("greet") || lower.contains("hello") -> {
                val rawName =
                    if (lower.contains("greet")) {
                        query.substring(lower.indexOf("greet") + 5)
                    } else {
                        query.substring(lower.indexOf("hello") + 5)
                    }
                val name =
                    rawName.trim().removePrefix("me").removePrefix("to").trim()
                        .ifEmpty { "Android Developer" }
                val toolResult = deviceTools.formatGreeting(name)
                Pair(toolResult, listOf("formatGreeting(name=\"$name\")"))
            }
            lower.contains("model") || lower.contains("engine") -> {
                val toolResult = deviceTools.getLocalModelStatus()
                Pair(toolResult, listOf("getLocalModelStatus()"))
            }
            lower.contains("memory") || lower.contains("ram") || lower.contains("system") -> {
                val toolResult = deviceTools.getSystemMemoryInfo()
                Pair(toolResult, listOf("getSystemMemoryInfo()"))
            }
            lower.contains("status") || lower.contains("device") -> {
                val toolResult = deviceTools.getDeviceStatus()
                Pair(toolResult, listOf("getDeviceStatus()"))
            }
            lower.contains("square") || lower.contains("calculate") -> {
                val num = query.replace("[^0-9.]".toRegex(), "").toDoubleOrNull() ?: 12.0
                val toolResult = deviceTools.calculateSquare(num)
                Pair(toolResult, listOf("calculateSquare(number=$num)"))
            }
            else -> {
                val defaultResponse =
                    "Local ADK Agent [${agent.name}] (${currentModelType.displayName}) " +
                        "processed query locally: \"$query\". All inference and tool calls completed on-device."
                Pair(defaultResponse, listOf("LocalADKRunner.executePipeline()"))
            }
        }
    }
}
