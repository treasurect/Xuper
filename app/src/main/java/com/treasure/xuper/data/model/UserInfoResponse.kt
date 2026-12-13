package com.treasure.xuper.data.model

import com.google.gson.annotations.SerializedName

data class UserInfoResponse(
    @SerializedName("avatar")
    val avatar: String? = null,

    @SerializedName("coverUrl")
    val coverUrl: String? = null,

    @SerializedName("nickname")
    val nickname: String? = null,

    @SerializedName("userId")
    val userId: Long? = null,

    @SerializedName("username")
    val username: String? = null,
)
