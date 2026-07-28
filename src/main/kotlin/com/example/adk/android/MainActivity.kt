package com.example.adk.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.adk.android.agent.LocalModelType
import com.example.adk.android.ui.AgentUiState
import com.example.adk.android.ui.AgentViewModel
import com.example.adk.android.ui.MessageSender
import com.example.adk.android.ui.UiAgentMessage
import com.example.adk.android.ui.theme.AdkTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AgentViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AdkTheme {
                val uiState by viewModel.uiState.collectAsState()
                AdkScreen(
                    uiState = uiState,
                    onModelSelect = viewModel::selectModelType,
                    onQueryChange = viewModel::onQueryInputChanged,
                    onSubmit = viewModel::submitQuery,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdkScreen(
    uiState: AgentUiState,
    onModelSelect: (LocalModelType) -> Unit,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Google ADK On-Device Agent",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        )
                        Text(
                            text = "Local Model Engine (${uiState.selectedModelType.displayName})",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                        )
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
            )
        },
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
        ) {
            // Local Model Engine Selector Chips
            Text(
                text = "Select Local Model Engine:",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LocalModelType.entries.forEach { modelType ->
                    val isSelected = uiState.selectedModelType == modelType
                    FilterChip(
                        selected = isSelected,
                        onClick = { onModelSelect(modelType) },
                        label = {
                            Text(
                                text =
                                    when (modelType) {
                                        LocalModelType.GEMINI_NANO_MLKIT -> "Gemini Nano"
                                        LocalModelType.LITERT_LM_GEMMA -> "LiteRT Gemma"
                                        LocalModelType.HYBRID_AUTO -> "Hybrid Auto"
                                    },
                                fontSize = 11.sp,
                            )
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier =
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(uiState.messages) { message ->
                    MessageBubble(message = message)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Quick suggestion chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SuggestionChip(
                    onClick = { onQueryChange("Greet Android Developer") },
                    label = { Text("Greet", fontSize = 11.sp) },
                )
                SuggestionChip(
                    onClick = { onQueryChange("Check device status") },
                    label = { Text("Status", fontSize = 11.sp) },
                )
                SuggestionChip(
                    onClick = { onQueryChange("Check local model engine status") },
                    label = { Text("Model Engine", fontSize = 11.sp) },
                )
                SuggestionChip(
                    onClick = { onQueryChange("Calculate square of 12") },
                    label = { Text("Square", fontSize = 11.sp) },
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Query Input & Send Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = uiState.queryInput,
                    onValueChange = onQueryChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Ask Local ADK Agent...") },
                    singleLine = true,
                    enabled = !uiState.isLoading,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onSubmit,
                    enabled = !uiState.isLoading && uiState.queryInput.isNotBlank(),
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier =
                                Modifier
                                    .height(20.dp)
                                    .width(20.dp),
                            color = Color.White,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text("Send")
                    }
                }
            }
        }
    }
}

@Composable
fun MessageBubble(message: UiAgentMessage) {
    val isUser = message.sender == MessageSender.USER
    val isSystem = message.sender == MessageSender.SYSTEM

    val alignment =
        when {
            isUser -> Alignment.End
            else -> Alignment.Start
        }

    val bubbleColor =
        when {
            isUser -> MaterialTheme.colorScheme.primaryContainer
            isSystem -> MaterialTheme.colorScheme.secondaryContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
        }

    val textColor =
        when {
            isUser -> MaterialTheme.colorScheme.onPrimaryContainer
            isSystem -> MaterialTheme.colorScheme.onSecondaryContainer
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment,
    ) {
        Card(
            modifier =
                Modifier
                    .fillMaxWidth(0.88f)
                    .clip(
                        RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isUser) 16.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 16.dp,
                        ),
                    ),
            colors = CardDefaults.cardColors(containerColor = bubbleColor),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text =
                            when (message.sender) {
                                MessageSender.USER -> "You"
                                MessageSender.AGENT -> "ADK Local Agent"
                                MessageSender.SYSTEM -> "System"
                            },
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = textColor.copy(alpha = 0.7f),
                    )

                    if (message.executionTimeMs != null) {
                        Text(
                            text = "${message.executionTimeMs}ms",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = message.content,
                    fontSize = 14.sp,
                    color = textColor,
                )

                if (message.modelName != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Engine: ${message.modelName}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = textColor.copy(alpha = 0.6f),
                    )
                }

                if (message.toolsUsed.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tools: ${message.toolsUsed.joinToString(", ")}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
