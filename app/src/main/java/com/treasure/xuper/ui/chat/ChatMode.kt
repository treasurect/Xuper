package com.treasure.xuper.ui.chat

const val PREF_KEY_CHAT_MODE = "chat_mode"

enum class ChatMode(val value: String, val label: String) {
    NORMAL("normal", "普通模式"),
    STREAM("stream", "流式模式");

    companion object {
        fun fromValue(value: String?): ChatMode {
            return entries.firstOrNull { it.value == value } ?: STREAM
        }
    }
}
