package com.treasure.xuper.data.api

import com.treasure.basic.network.BaseResponse
import com.treasure.xuper.data.model.CreateProjectRequest
import com.treasure.xuper.data.model.LlmModelDefinition
import com.treasure.xuper.data.model.ProjectItem
import com.treasure.xuper.data.model.UpdateProjectRequest
import com.treasure.xuper.data.model.UserInfoResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface HomeApi {

    @GET("api/agent/projects/list")
    suspend fun getProjects(@Query("owner_id") ownerId: Int): List<ProjectItem>

    @POST("api/agent/projects/create")
    suspend fun createProject(@Body body: CreateProjectRequest): ProjectItem

    @GET("api/agent/projects/{projectId}")
    suspend fun getProject(@Path("projectId") projectId: String): ProjectItem

    @PATCH("api/agent/projects/{projectId}")
    suspend fun updateProject(
        @Path("projectId") projectId: String,
        @Body body: UpdateProjectRequest,
    ): ProjectItem

    @DELETE("api/agent/projects/{projectId}")
    suspend fun deleteProject(@Path("projectId") projectId: String): Response<Unit>

    @GET("api/user/infoByToken")
    suspend fun getUserInfo(): BaseResponse<UserInfoResponse>

    @GET("api/llm/models")
    suspend fun getModels(): List<LlmModelDefinition>
}
