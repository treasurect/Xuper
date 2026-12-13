package com.treasure.xuper.data.api

import com.treasure.basic.network.BaseResponse
import com.treasure.xuper.data.model.TokenRequest
import com.treasure.xuper.data.model.TokenResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("api/user/token")
    suspend fun requestToken(@Body body: TokenRequest): BaseResponse<TokenResponse>
}
