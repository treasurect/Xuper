package com.treasure.xuper.data.repository

import com.treasure.basic.network.ApiResult
import com.treasure.basic.network.RetrofitClient
import com.treasure.xuper.data.api.HomeApi
import com.treasure.xuper.data.model.LlmModelDefinition
import kotlinx.coroutines.flow.Flow

class ModelRepository {

    private val api = RetrofitClient.getInstance().create(HomeApi::class.java)

    fun getModels(): Flow<ApiResult<List<LlmModelDefinition>>> {
        return rawApiCall { api.getModels() }
    }
}
