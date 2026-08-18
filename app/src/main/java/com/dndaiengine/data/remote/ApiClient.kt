package com.dndaiengine.data.remote

import com.dndaiengine.BuildConfig
import com.dndaiengine.data.remote.dto.*
import com.dndaiengine.domain.util.JsonParser
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiClient @Inject constructor(
    private val keyStore: KeyStoreManager
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.DEEPSEEK_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(DeepSeekApi::class.java)

    private val model = BuildConfig.DEEPSEEK_MODEL

    suspend fun getAiResponse(
        messages: List<ChatMessage>,
        tools: List<ToolDefinition>? = null,
        temperature: Double = 1.0,
        jsonMode: Boolean = false
    ): AiResponse {
        val apiKey = keyStore.getApiKey()
        if (apiKey.isNullOrBlank()) {
            return AiResponse(
                content = "Error: API key no configurada. Ve a Settings para ingresar tu clave.",
                toolCalls = null,
                finishReason = "error",
                error = "No API key configured"
            )
        }

        val request = ChatCompletionRequest(
            model = model,
            messages = messages,
            temperature = temperature,
            tools = tools,
            toolChoice = if (tools != null) "auto" else null,
            responseFormat = if (jsonMode && tools == null) ResponseFormat("json_object") else null
        )

        return try {
            val response = api.createChatCompletion("Bearer $apiKey", request)
            val choice = response.choices.firstOrNull()

            AiResponse(
                content = choice?.message?.content ?: "",
                toolCalls = choice?.message?.toolCalls?.map { tc ->
                    ParsedToolCall(
                        id = tc.id,
                        name = tc.function.name,
                        arguments = JsonParser.decodeDynamicMap(tc.function.arguments) ?: emptyMap()
                    )
                },
                finishReason = choice?.finishReason,
                error = null
            )
        } catch (e: Exception) {
            AiResponse(
                content = "Error: ${e.message}",
                toolCalls = null,
                finishReason = "error",
                error = e.message
            )
        }
    }
}

data class AiResponse(
    val content: String,
    val toolCalls: List<ParsedToolCall>?,
    val finishReason: String?,
    val error: String?
)

data class ParsedToolCall(
    val id: String,
    val name: String,
    val arguments: Map<String, Any>
)
