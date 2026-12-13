package com.treasure.xuper.data.repository

import com.treasure.basic.network.ApiResult
import com.treasure.basic.network.RetrofitClient
import com.treasure.xuper.data.api.ChatApi
import com.treasure.xuper.data.model.AgentMessage
import com.treasure.xuper.data.model.ChatRequest
import com.treasure.xuper.data.model.ChatResponse
import com.treasure.xuper.data.model.ChatStreamEvent
import com.treasure.xuper.data.model.CreateSessionRequest
import com.treasure.xuper.data.model.SessionInfo
import com.treasure.xuper.data.model.TurnInfo
import com.treasure.xuper.data.model.UpdateSessionRequest
import com.treasure.basic.utils.JsonUtils
import retrofit2.Response
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class ChatRepository {

    private val api = RetrofitClient.getInstance().create(ChatApi::class.java)

    fun getMessages(sessionId: String): Flow<ApiResult<List<AgentMessage>>> {
        return rawApiCall { api.getMessages(sessionId) }
    }

    fun createSession(projectId: String, body: CreateSessionRequest): Flow<ApiResult<SessionInfo>> {
        return rawApiCall { api.createSession(projectId, body) }
    }

    fun getSessions(projectId: String): Flow<ApiResult<List<SessionInfo>>> {
        return rawApiCall { api.getSessions(projectId) }
    }

    fun updateSession(sessionId: String, body: UpdateSessionRequest): Flow<ApiResult<SessionInfo>> {
        return rawApiCall { api.updateSession(sessionId, body) }
    }

    fun deleteSession(sessionId: String): Flow<ApiResult<Response<Unit>>> {
        return rawApiCall { api.deleteSession(sessionId) }
    }

    fun getTurns(sessionId: String): Flow<ApiResult<List<TurnInfo>>> {
        return rawApiCall { api.getTurns(sessionId) }
    }

    fun getTurnMessages(sessionId: String, turnId: String): Flow<ApiResult<List<AgentMessage>>> {
        return rawApiCall { api.getTurnMessages(sessionId, turnId) }
    }

    fun chat(body: ChatRequest): Flow<ApiResult<ChatResponse>> {
        return rawApiCall { api.chat(body) }
    }

    fun chatStream(body: ChatRequest): Flow<ChatStreamEvent> = flow {
        val responseBody = api.chatStream(body)
        try {
            responseBody.byteStream().bufferedReader(Charsets.UTF_8).use { reader ->
                while (true) {
                    currentCoroutineContext().ensureActive()

                    val line = reader.readLine() ?: break
                    if (line.isBlank()) continue

                    val data = line.substringAfter("data:").trim()
                    if (data.isEmpty()) continue

                    if (data == "[DONE]") {
                        emit(ChatStreamEvent(type = "DONE"))
                        break
                    }

                    val event = try {
                        JsonUtils.fromJson(data, ChatStreamEvent::class.java)
                    } catch (e: Exception) {
                        ChatStreamEvent(
                            type = "ERROR",
                            content = "流式数据解析失败：${e.message ?: "未知错误"}"
                        )
                    }

                    emit(event ?: ChatStreamEvent(type = "ERROR", content = "流式数据为空"))

                    if (event?.type.equals("DONE", ignoreCase = true) ||
                        event?.type.equals("COMPLETE", ignoreCase = true)
                    ) {
                        break
                    }
                }
            }
        } finally {
            responseBody.close()
        }
    }.flowOn(Dispatchers.IO)
}
