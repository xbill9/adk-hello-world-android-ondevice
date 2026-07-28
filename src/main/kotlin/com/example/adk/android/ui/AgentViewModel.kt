package com.example.adk.android.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.adk.android.agent.AdkAgentService
import com.example.adk.android.agent.LocalModelType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel connecting Jetpack Compose UI with AdkAgentService.
 */
class AgentViewModel(
    private val agentService: AdkAgentService = AdkAgentService(),
) : ViewModel() {
    private val _uiState = MutableStateFlow(AgentUiState())
    val uiState: StateFlow<AgentUiState> = _uiState.asStateFlow()

    fun selectModelType(modelType: LocalModelType) {
        agentService.setLocalModelType(modelType)
        _uiState.update { it.copy(selectedModelType = modelType) }
    }

    fun onQueryInputChanged(newInput: String) {
        _uiState.update { it.copy(queryInput = newInput) }
    }

    fun submitQuery() {
        val query = _uiState.value.queryInput.trim()
        if (query.isEmpty() || _uiState.value.isLoading) return

        val userMessage =
            UiAgentMessage(
                sender = MessageSender.USER,
                content = query,
            )

        _uiState.update {
            it.copy(
                queryInput = "",
                isLoading = true,
                messages = it.messages + userMessage,
                lastError = null,
            )
        }

        viewModelScope.launch {
            val response = agentService.processQuery(query)
            val agentMessage =
                UiAgentMessage(
                    sender = MessageSender.AGENT,
                    content = response.outputText,
                    toolsUsed = response.toolsExecuted,
                    modelName = response.modelName,
                    executionTimeMs = response.executionTimeMs,
                )

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    messages = state.messages + agentMessage,
                    lastError = response.errorMessage,
                )
            }
        }
    }
}
