package com.treasure.xuper.data.repository

import com.treasure.basic.network.ApiResult
import com.treasure.basic.network.RetrofitClient
import com.treasure.basic.network.asResult
import com.treasure.basic.network.safeApiCall
import com.treasure.xuper.data.api.HomeApi
import com.treasure.xuper.data.model.CreateProjectRequest
import com.treasure.xuper.data.model.ProjectItem
import com.treasure.xuper.data.model.UpdateProjectRequest
import com.treasure.xuper.data.model.UserInfoResponse
import kotlinx.coroutines.flow.Flow

class HomeRepository {

    private val api = RetrofitClient.getInstance().create(HomeApi::class.java)

    fun getProjects(ownerId: Int): Flow<ApiResult<List<ProjectItem>>> {
        return rawApiCall { api.getProjects(ownerId) }
    }

    fun createProject(name: String, ownerId: String, description: String?): Flow<ApiResult<ProjectItem>> {
        return rawApiCall {
            api.createProject(CreateProjectRequest(name = name, ownerId = ownerId, description = description))
        }
    }

    fun updateProject(projectId: String, request: UpdateProjectRequest): Flow<ApiResult<ProjectItem>> {
        return rawApiCall { api.updateProject(projectId, request) }
    }

    fun deleteProject(projectId: String): Flow<ApiResult<retrofit2.Response<Unit>>> {
        return rawApiCall { api.deleteProject(projectId) }
    }

    fun getUserInfo(): Flow<ApiResult<UserInfoResponse?>> {
        return safeApiCall { api.getUserInfo() }.asResult()
    }
}
