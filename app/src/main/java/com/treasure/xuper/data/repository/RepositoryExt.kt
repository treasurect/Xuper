package com.treasure.xuper.data.repository

import com.treasure.basic.network.ApiResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

internal inline fun <T> rawApiCall(
    crossinline apiCall: suspend () -> T,
): Flow<ApiResult<T>> = flow {
    try {
        emit(ApiResult.Success(apiCall()))
    } catch (e: Throwable) {
        emit(ApiResult.Error(-1, e.message ?: "网络异常"))
    }
}.flowOn(Dispatchers.IO)
