package com.treasure.xuper.ui.chat

data class ChatUiMessage(
    val id: String,
    val text: String,
    val role: Role,
) {
    enum class Role {
        USER,
        ASSISTANT,
    }
}
