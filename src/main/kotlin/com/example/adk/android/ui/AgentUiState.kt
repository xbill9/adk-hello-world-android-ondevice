package com.example.adk.android.ui

import com.example.adk.android.agent.LocalModelType

/**
 * Message item representation in the Agent chat UI.
 */
data class UiAgentMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val sender: MessageSender,
    val content: String,
    val toolsUsed: List<String> = emptyList(),
    val modelName: String? = null,
    val executionTimeMs: Long? = null,
    val timestamp: Long = System.currentTimeMillis(),
)

enum class MessageSender {
    USER,
    AGENT,
    SYSTEM,
}

/**
 * UI State for the local ADK Android application.
 */
data class AgentUiState(
    val queryInput: String = "",
    val isLoading: Boolean = false,
    val selectedModelType: LocalModelType = LocalModelType.GEMINI_NANO_MLKIT,
    val messages: List<UiAgentMessage> =
        listOf(
            UiAgentMessage(
                sender = MessageSender.SYSTEM,
                content = "Welcome to Google ADK On-Device Agent! Running local AI inference with full Kotlin @Tool capability.",
            ),
        ),
    val lastError: String? = null,
)
