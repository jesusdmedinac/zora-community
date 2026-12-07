package com.jesusdmedinac.zora.ai

import ai.koog.agents.core.tools.ToolDescriptor
import ai.koog.prompt.Prompt
import ai.koog.prompt.dsl.ModerationResult
import ai.koog.prompt.executor.clients.LLMClient
import ai.koog.prompt.llm.LLMProvider
import ai.koog.prompt.llm.LLModel
import ai.koog.prompt.message.Message
import ai.koog.prompt.message.ResponseMetaInfo
import ai.koog.utils.time.KoogClock
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
private data class ProxyChatMessage(
    val role: String,
    val text: String,
)

@Serializable
private data class ProxyChatRequest(
    val systemInstruction: String? = null,
    val messages: List<ProxyChatMessage>,
)

@Serializable
private data class ProxyChatResponse(
    val reply: String? = null,
    val model: String? = null,
    val error: String? = null,
)

@OptIn(ExperimentalWasmJsInterop::class)
@JsFun(
    """(url, body, onSuccess, onError) => {
        fetch(url, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: body
        })
        .then(async (res) => {
            const text = await res.text();
            if (!res.ok) {
                onError('HTTP ' + res.status + ': ' + text);
            } else {
                onSuccess(text);
            }
        })
        .catch((err) => onError(String(err)));
    }""",
)
private external fun fetchJsonPost(
    url: String,
    body: String,
    onSuccess: (String) -> Unit,
    onError: (String) -> Unit,
)

/**
 * WebAssembly (WasmJs) [LLMClient] for JetBrains Koog that calls the same-origin
 * Cloudflare Worker proxy (`/api/chat`) backed by Gemma 4 on the Gemini API.
 */
class WasmGemmaProxyKoogClient(
    private val endpointUrl: String = "/api/chat",
) : LLMClient() {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = false
    }

    override fun llmProvider(): LLMProvider = LLMProvider.Google

    override suspend fun execute(
        prompt: Prompt,
        model: LLModel,
        tools: List<ToolDescriptor>,
    ): Message.Assistant {
        val systemInstruction = prompt.messages
            .filterIsInstance<Message.System>()
            .joinToString("\n") { it.textContent() }
            .ifBlank { null }

        val chatMessages = prompt.messages.mapNotNull { message ->
            when (message) {
                is Message.User -> ProxyChatMessage(role = "user", text = message.textContent())
                is Message.Assistant -> ProxyChatMessage(role = "model", text = message.textContent())
                else -> null
            }
        }

        if (chatMessages.isEmpty()) {
            throw IllegalArgumentException("Cannot execute empty prompt against Gemma 4 proxy")
        }

        val requestBody = json.encodeToString(
            ProxyChatRequest(
                systemInstruction = systemInstruction,
                messages = chatMessages,
            ),
        )

        val rawResponse = postJson(endpointUrl, requestBody)
        val parsed = json.decodeFromString<ProxyChatResponse>(rawResponse)
        val replyText = parsed.reply?.trim().orEmpty()
        if (replyText.isBlank()) {
            throw IllegalStateException(parsed.error ?: "Empty reply from Gemma 4 proxy")
        }

        return Message.Assistant(
            content = replyText,
            metaInfo = ResponseMetaInfo.create(clock = KoogClock.System),
        )
    }

    override suspend fun moderate(prompt: Prompt, model: LLModel): ModerationResult {
        return ModerationResult(isHarmful = false, categories = emptyMap())
    }

    override fun close() = Unit

    private suspend fun postJson(url: String, body: String): String =
        suspendCancellableCoroutine { continuation ->
            fetchJsonPost(
                url = url,
                body = body,
                onSuccess = { responseText ->
                    if (continuation.isActive) {
                        continuation.resume(responseText)
                    }
                },
                onError = { errorMessage ->
                    if (continuation.isActive) {
                        continuation.resumeWithException(IllegalStateException(errorMessage))
                    }
                },
            )
        }
}
