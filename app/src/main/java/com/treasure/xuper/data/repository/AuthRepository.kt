package com.treasure.xuper.data.repository

import com.treasure.basic.network.ApiResult
import com.treasure.basic.network.RetrofitClient
import com.treasure.basic.network.asResult
import com.treasure.basic.network.safeApiCall
import com.treasure.xuper.data.api.AuthApi
import com.treasure.xuper.data.model.TokenRequest
import com.treasure.xuper.data.model.TokenResponse
import kotlinx.coroutines.flow.Flow

class AuthRepository {

    private val api = RetrofitClient.getInstance().create(AuthApi::class.java)

    fun requestToken(username: String, password: String): Flow<ApiResult<TokenResponse?>> {
        return safeApiCall { api.requestToken(TokenRequest(username, password)) }.asResult()
    }
}
