package com.treasure.xuper.data.repository

import com.treasure.basic.network.ApiResult
import com.treasure.basic.network.BaseResponse
import com.treasure.basic.network.RetrofitClient
import com.treasure.xuper.data.api.FileUploadApi
import kotlinx.coroutines.flow.Flow
import okhttp3.MultipartBody

class FileUploadRepository {

    private val api = RetrofitClient.getInstance().create(FileUploadApi::class.java)

    fun uploadImages(parts: List<MultipartBody.Part>): Flow<ApiResult<BaseResponse<List<String>>>> {
        return rawApiCall { api.uploadImages(parts) }
    }

    fun uploadFiles(parts: List<MultipartBody.Part>): Flow<ApiResult<BaseResponse<List<String>>>> {
        return rawApiCall { api.uploadFiles(parts) }
    }
}
