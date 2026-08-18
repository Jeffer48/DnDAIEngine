package com.dndaiengine.domain.agents

import com.dndaiengine.data.remote.ApiClient
import com.dndaiengine.data.remote.dto.ChatMessage
import com.dndaiengine.data.remote.dto.ToolCall
import com.dndaiengine.data.remote.dto.FunctionCall
import com.dndaiengine.data.remote.dto.ToolDefinition
import com.dndaiengine.data.remote.ParsedToolCall
import com.dndaiengine.data.remote.AiResponse
import com.dndaiengine.domain.util.JsonParser
import com.dndaiengine.domain.util.ToonTranslator
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

abstract class BaseAgent(
    protected val name: String,
    protected val systemPrompt: String,
    protected var temperature: Double,
    protected val tools: List<ToolDefinition> = emptyList()
) {
    protected lateinit var apiClient: ApiClient

    protected val conversation = mutableListOf<ChatMessage>()

    suspend fun getResponse(userInput: String, context: Map<String, Any>? = null): AgentResponse {
        check(::apiClient.isInitialized) {
            "$name agent: apiClient not initialized. Call init { this.apiClient = apiClient } in subclass."
        }

        val messages = mutableListOf<ChatMessage>()

        messages.add(ChatMessage(role = "system", content = systemPrompt))

        if (context != null) {
            val contextToon = ToonTranslator.translateJson(context)
            messages.add(ChatMessage(role = "user", content = "Contexto actual:\n$contextToon"))
        }

        messages.addAll(conversation)

        messages.add(ChatMessage(role = "user", content = userInput))

        val response: AiResponse = apiClient.getAiResponse(
            messages = messages,
            tools = if (tools.isNotEmpty()) tools else null,
            temperature = temperature
        )

        conversation.add(ChatMessage(role = "user", content = userInput))
        conversation.add(
            ChatMessage(
                role = "assistant",
                content = response.content,
                toolCalls = response.toolCalls?.map { tc ->
                    ToolCall(
                        id = tc.id,
                        type = "function",
                        function = FunctionCall(
                            name = tc.name,
                            arguments = buildJsonObject {
                                tc.arguments.forEach { (k, v) -> put(k, JsonParser.toJsonElement(v)) }
                            }.toString()
                        )
                    )
                }
            )
        )

        return AgentResponse(
            content = response.content,
            toolCalls = response.toolCalls,
            finishReason = response.finishReason,
            error = response.error
        )
    }

    fun addMessage(role: String, content: String) {
        conversation.add(ChatMessage(role = role, content = content))
    }

    fun resetConversation() {
        conversation.clear()
    }

    fun getHistory(n: Int? = null): List<ChatMessage> {
        return if (n == null) {
            conversation.toList()
        } else {
            conversation.takeLast(n)
        }
    }

    fun setConversation(messages: List<ChatMessage>) {
        conversation.clear()
        conversation.addAll(messages)
    }
}

data class AgentResponse(
    val content: String,
    val toolCalls: List<ParsedToolCall>?,
    val finishReason: String?,
    val error: String?
)
