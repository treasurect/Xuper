package com.treasure.xuper.data.api

import com.treasure.basic.network.BaseResponse
import okhttp3.MultipartBody
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface FileUploadApi {

    @Multipart
    @POST("api/file/upload/ai/images")
    suspend fun uploadImages(
        @Part files: List<MultipartBody.Part>,
    ): BaseResponse<List<String>>

    @Multipart
    @POST("api/file/upload/ai/files")
    suspend fun uploadFiles(
        @Part files: List<MultipartBody.Part>,
    ): BaseResponse<List<String>>
}
