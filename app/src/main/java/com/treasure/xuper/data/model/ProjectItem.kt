package com.treasure.xuper.data.model

import com.google.gson.annotations.SerializedName

data class ProjectItem(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("owner_id")
    val ownerId: String? = null,

    @SerializedName("status")
    val status: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null,

    @SerializedName("deleted_at")
    val deletedAt: String? = null,
)

data class CreateProjectRequest(
    @SerializedName("name")
    val name: String,

    @SerializedName("owner_id")
    val ownerId: String,

    @SerializedName("description")
    val description: String? = null,
)

data class UpdateProjectRequest(
    @SerializedName("name")
    val name: String? = null,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("status")
    val status: String? = null,
)
