package com.treasure.xuper.ui.chat

import android.net.Uri

data class ChatAttachment(
    val uri: Uri,
    val type: AttachmentType,
)

enum class AttachmentType {
    IMAGE, FILE,
}
