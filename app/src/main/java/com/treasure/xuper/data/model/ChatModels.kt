package com.treasure.xuper.data.model

import com.google.gson.annotations.SerializedName

data class CreateSessionRequest(
    @SerializedName("title")
    val title: String,

    @SerializedName("model_id")
    val modelId: String,

    @SerializedName("metadata")
    val metadata: Map<String, Any> = emptyMap(),
)

data class SessionInfo(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("project_id")
    val projectId: String? = null,

    @SerializedName("title")
    val title: String? = null,

    @SerializedName("summary")
    val summary: String? = null,

    @SerializedName("model_id")
    val modelId: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null,

    @SerializedName("summary_upto_turn_id")
    val summaryUptoTurnId: String? = null,

    @SerializedName("metadata")
    val metadata: Map<String, Any>? = null,

    @SerializedName("last_active_at")
    val lastActiveAt: String? = null,

    @SerializedName("deleted_at")
    val deletedAt: String? = null,
)

data class UpdateSessionRequest(
    @SerializedName("title")
    val title: String? = null,

    @SerializedName("model_id")
    val modelId: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("metadata")
    val metadata: Map<String, Any>? = null,
)

data class ChatRequest(
    @SerializedName("project_id")
    val projectId: String,

    @SerializedName("session_id")
    val sessionId: String,

    @SerializedName("message")
    val message: String,

    @SerializedName("model_id")
    val modelId: String,
)

data class ChatResponse(
    @SerializedName("project_id")
    val projectId: String? = null,

    @SerializedName("session_id")
    val sessionId: String? = null,

    @SerializedName("turn_id")
    val turnId: String? = null,

    @SerializedName("content")
    val content: String? = null,
)

data class ChatStreamEvent(
    @SerializedName("type")
    val type: String? = null,

    @SerializedName("content")
    val content: String? = null,

    @SerializedName("project_id")
    val projectId: String? = null,

    @SerializedName("session_id")
    val sessionId: String? = null,

    @SerializedName("turn_id")
    val turnId: String? = null,
)

data class AgentMessage(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("turn_id")
    val turnId: String? = null,

    @SerializedName("session_id")
    val sessionId: String? = null,

    @SerializedName("role")
    val role: String? = null,

    @SerializedName("content")
    val content: MessageContent? = null,

    @SerializedName("message_type")
    val messageType: String? = null,

    @SerializedName("sequence")
    val sequence: Int? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("error_message")
    val errorMessage: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null,
)

data class MessageContent(
    @SerializedName("parts")
    val parts: List<MessagePart>? = null,
)

data class MessagePart(
    @SerializedName("text")
    val text: String? = null,

    @SerializedName("type")
    val type: String? = null,
)

data class TurnInfo(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("session_id")
    val sessionId: String? = null,

    @SerializedName("turn_index")
    val turnIndex: Int? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("model_id")
    val modelId: String? = null,

    @SerializedName("input_tokens")
    val inputTokens: Int? = null,

    @SerializedName("output_tokens")
    val outputTokens: Int? = null,

    @SerializedName("total_tokens")
    val totalTokens: Int? = null,

    @SerializedName("important_info")
    val importantInfo: String? = null,

    @SerializedName("error_message")
    val errorMessage: String? = null,

    @SerializedName("started_at")
    val startedAt: String? = null,

    @SerializedName("completed_at")
    val completedAt: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null,
)
