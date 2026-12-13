package com.treasure.xuper.data.api

import com.treasure.xuper.data.model.AgentMessage
import com.treasure.xuper.data.model.ChatRequest
import com.treasure.xuper.data.model.ChatResponse
import com.treasure.xuper.data.model.CreateSessionRequest
import com.treasure.xuper.data.model.SessionInfo
import com.treasure.xuper.data.model.TurnInfo
import com.treasure.xuper.data.model.UpdateSessionRequest
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

interface ChatApi {

    @GET("api/agent/sessions/{sessionId}/messages")
    suspend fun getMessages(
        @Path("sessionId") sessionId: String,
        @Query("limit") limit: Int = 200,
        @Query("offset") offset: Int = 0,
    ): List<AgentMessage>

    @POST("api/agent/sessions/create")
    suspend fun createSession(
        @Query("project_id") projectId: String,
        @Body body: CreateSessionRequest,
    ): SessionInfo

    @GET("api/agent/sessions/list")
    suspend fun getSessions(@Query("project_id") projectId: String): List<SessionInfo>

    @GET("api/agent/sessions/{sessionId}")
    suspend fun getSession(@Path("sessionId") sessionId: String): SessionInfo

    @PATCH("api/agent/sessions/{sessionId}")
    suspend fun updateSession(
        @Path("sessionId") sessionId: String,
        @Body body: UpdateSessionRequest,
    ): SessionInfo

    @DELETE("api/agent/sessions/{sessionId}")
    suspend fun deleteSession(@Path("sessionId") sessionId: String): Response<Unit>

    @GET("api/agent/sessions/{sessionId}/turns")
    suspend fun getTurns(
        @Path("sessionId") sessionId: String,
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0,
    ): List<TurnInfo>

    @GET("api/agent/sessions/{sessionId}/turns/{turnId}/messages")
    suspend fun getTurnMessages(
        @Path("sessionId") sessionId: String,
        @Path("turnId") turnId: String,
    ): List<AgentMessage>

    @POST("api/agent/chat")
    suspend fun chat(@Body body: ChatRequest): ChatResponse

    @Streaming
    @POST("api/agent/chatStream")
    suspend fun chatStream(@Body body: ChatRequest): ResponseBody
}
