package com.treasure.xuper.data.model

import com.google.gson.annotations.SerializedName

data class LlmModelDefinition(
    @SerializedName("modelId")
    val modelId: String? = null,

    @SerializedName("providerId")
    val providerId: String? = null,

    @SerializedName("modelName")
    val modelName: String? = null,

    @SerializedName("capabilities")
    val capabilities: LlmModelCapabilities? = null,
) {
    val safeModelId: String get() = modelId.orEmpty()
    val safeProviderId: String get() = providerId.orEmpty()
    val safeModelName: String get() = modelName ?: safeModelId
}

data class LlmModelCapabilities(
    @SerializedName("streaming")
    val streaming: Boolean = false,

    @SerializedName("vision")
    val vision: Boolean = false,

    @SerializedName("reasoning")
    val reasoning: Boolean = false,

    @SerializedName("toolCalling")
    val toolCalling: Boolean = false,

    @SerializedName("jsonMode")
    val jsonMode: Boolean = false,
)
