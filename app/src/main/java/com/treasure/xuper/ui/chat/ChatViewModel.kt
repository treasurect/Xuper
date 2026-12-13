package com.treasure.xuper.ui.chat

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.treasure.basic.helper.SharePreferenceManager
import com.treasure.basic.network.ApiResult
import com.treasure.xuper.data.model.AgentMessage
import com.treasure.xuper.data.model.ChatRequest
import com.treasure.xuper.data.model.CreateSessionRequest
import com.treasure.xuper.data.model.SessionInfo
import com.treasure.xuper.data.model.UpdateSessionRequest
import com.treasure.xuper.data.repository.ChatRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.UUID

class ChatViewModel : ViewModel() {

    private val repository = ChatRepository()

    private val _messages = MutableLiveData<List<ChatUiMessage>>(emptyList())
    val messages: LiveData<List<ChatUiMessage>> = _messages

    private val _sending = MutableLiveData(false)
    val sending: LiveData<Boolean> = _sending

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _sessions = MutableLiveData<List<SessionInfo>>(emptyList())
    val sessions: LiveData<List<SessionInfo>> = _sessions

    private val _projectSessions = MutableLiveData<Map<String, List<SessionInfo>>>(emptyMap())
    val projectSessions: LiveData<Map<String, List<SessionInfo>>> = _projectSessions

    private var streamJob: Job? = null

    private var projectId: String? = SharePreferenceManager.getString(KEY_PROJECT_ID)
    private var sessionId: String? = SharePreferenceManager.getString(KEY_SESSION_ID)
    private var modelId: String = SharePreferenceManager.getString(KEY_MODEL_ID)
        ?: DEFAULT_MODEL_ID
    private var chatMode: ChatMode = ChatMode.fromValue(
        SharePreferenceManager.getString(PREF_KEY_CHAT_MODE)
    )

    init {
        val cachedProjectId = projectId
        if (cachedProjectId != null) {
            if (sessionId != null) {
                loadMessages(sessionId.orEmpty())
                loadSessions(cachedProjectId)
            } else {
                loadSessions(cachedProjectId)
            }
        }
    }

    fun currentProjectId(): String? = projectId

    fun currentSessionId(): String? = sessionId

    fun currentChatMode(): ChatMode = chatMode

    fun selectChatMode(mode: ChatMode) {
        chatMode = mode
        SharePreferenceManager.putString(PREF_KEY_CHAT_MODE, mode.value)
    }

    fun selectProject(id: String, name: String) {
        val changed = projectId != id
        projectId = id
        SharePreferenceManager.putString(KEY_PROJECT_ID, id)
        SharePreferenceManager.putString(KEY_PROJECT_NAME, name)

        if (changed) {
            sessionId = null
            _messages.value = emptyList()
            _sessions.value = emptyList()
            SharePreferenceManager.remove(KEY_SESSION_ID)
            SharePreferenceManager.remove(KEY_SESSION_TITLE)
        }

        loadSessions(id)
    }

    fun selectSession(session: SessionInfo) {
        val id = session.id ?: return
        sessionId = id
        session.projectId?.takeIf { it.isNotBlank() }?.let {
            projectId = it
            SharePreferenceManager.putString(KEY_PROJECT_ID, it)
        }
        _messages.value = emptyList()
        SharePreferenceManager.putString(KEY_SESSION_ID, id)
        SharePreferenceManager.putString(KEY_SESSION_TITLE, session.title.orEmpty())
        loadMessages(id)
    }

    fun createManualSession(title: String) {
        val targetProjectId = projectId ?: DEFAULT_PROJECT_ID
        viewModelScope.launch {
            repository.createSession(
                targetProjectId,
                CreateSessionRequest(
                    title = title,
                    modelId = modelId,
                    metadata = emptyMap(),
                )
            ).collect { result ->
                when (result) {
                    is ApiResult.Success -> {
                        result.data.id?.let { selectSession(result.data) }
                        loadSessions(targetProjectId)
                        loadProjectSessions(listOf(targetProjectId))
                    }

                    is ApiResult.Error -> _errorMessage.value = result.msg
                }
            }
        }
    }

    fun updateSession(sessionId: String, title: String) {
        viewModelScope.launch {
            repository.updateSession(
                sessionId,
                UpdateSessionRequest(title = title, modelId = modelId)
            ).collect { result ->
                when (result) {
                    is ApiResult.Success -> projectId?.let {
                        loadSessions(it)
                        loadProjectSessions(listOf(it))
                    }
                    is ApiResult.Error -> _errorMessage.value = result.msg
                }
            }
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            repository.deleteSession(sessionId).collect { result ->
                when (result) {
                    is ApiResult.Success -> {
                        if (this@ChatViewModel.sessionId == sessionId) {
                            this@ChatViewModel.sessionId = null
                            _messages.value = emptyList()
                            SharePreferenceManager.remove(KEY_SESSION_ID)
                            SharePreferenceManager.remove(KEY_SESSION_TITLE)
                        }
                        projectId?.let {
                            loadSessions(it)
                            loadProjectSessions(listOf(it))
                        }
                    }

                    is ApiResult.Error -> _errorMessage.value = result.msg
                }
            }
        }
    }

    fun selectModel(id: String, name: String) {
        modelId = id
        SharePreferenceManager.putString(KEY_MODEL_ID, id)
        SharePreferenceManager.putString(KEY_MODEL_NAME, name)
    }

    fun refreshSessions() {
        projectId?.let { loadSessions(it) }
    }

    fun loadProjectSessions(projectIds: List<String>) {
        if (projectIds.isEmpty()) {
            _projectSessions.value = emptyMap()
            return
        }

        viewModelScope.launch {
            val next = _projectSessions.value.orEmpty().toMutableMap()
            projectIds.forEach { projectId ->
                repository.getSessions(projectId).collect { result ->
                    when (result) {
                        is ApiResult.Success -> {
                            next[projectId] = result.data.sortedByDescending {
                                it.lastActiveAt ?: it.updatedAt ?: it.createdAt ?: ""
                            }.take(RECENT_SESSION_LIMIT)
                        }

                        is ApiResult.Error -> {
                            next[projectId] = emptyList()
                        }
                    }
                }
            }
            _projectSessions.value = next.toMap()
        }
    }

    fun sendMessage(text: String) {
        val content = text.trim()
        if (content.isEmpty() || _sending.value == true) return

        val targetProjectId = projectId ?: DEFAULT_PROJECT_ID
        projectId = targetProjectId
        SharePreferenceManager.putString(KEY_PROJECT_ID, targetProjectId)

        appendMessage(content, ChatUiMessage.Role.USER)
        _sending.value = true

        streamJob = viewModelScope.launch {
            var assistantId: String? = null
            try {
                val targetSessionId = sessionId ?: run {
                    val title = generateSessionTitle(targetProjectId, content, modelId)
                    createSession(targetProjectId, title)?.also { createdId ->
                        sessionId = createdId
                        SharePreferenceManager.putString(KEY_SESSION_ID, createdId)
                        SharePreferenceManager.putString(KEY_SESSION_TITLE, title)
                        loadProjectSessions(listOf(targetProjectId))
                    }
                }

                if (targetSessionId == null) {
                    _errorMessage.value = "创建会话失败"
                    return@launch
                }

                val newAssistantId = UUID.randomUUID().toString()
                assistantId = newAssistantId
                appendMessage(
                    id = newAssistantId,
                    text = THINKING_TEXT,
                    role = ChatUiMessage.Role.ASSISTANT
                )

                when (chatMode) {
                    ChatMode.NORMAL -> sendNormalMessage(
                        projectId = targetProjectId,
                        sessionId = targetSessionId,
                        content = content,
                        assistantId = newAssistantId,
                    )

                    ChatMode.STREAM -> sendStreamMessage(
                        projectId = targetProjectId,
                        sessionId = targetSessionId,
                        content = content,
                        assistantId = newAssistantId,
                    )
                }
            } catch (e: CancellationException) {
                assistantId?.let { id ->
                    updateMessage(id) { old ->
                        old.copy(
                            text = if (old.text == THINKING_TEXT || old.text.isBlank()) {
                                "已停止生成"
                            } else {
                                old.text
                            }
                        )
                    }
                }
            } catch (e: Exception) {
                assistantId?.let { id ->
                    updateMessage(id) { old ->
                        old.copy(text = "请求失败：${e.message ?: "未知错误"}")
                    }
                } ?: appendMessage(
                    text = "请求失败：${e.message ?: "未知错误"}",
                    role = ChatUiMessage.Role.ASSISTANT,
                )
            } finally {
                _sending.value = false
                streamJob = null
            }
        }
    }

    private suspend fun sendNormalMessage(
        projectId: String,
        sessionId: String,
        content: String,
        assistantId: String,
    ) {
        repository.chat(
            ChatRequest(
                projectId = projectId,
                sessionId = sessionId,
                message = content,
                modelId = modelId,
            )
        ).collect { result ->
            when (result) {
                is ApiResult.Success -> {
                    result.data?.sessionId?.takeIf { it.isNotBlank() }?.let {
                        this@ChatViewModel.sessionId = it
                        SharePreferenceManager.putString(KEY_SESSION_ID, it)
                    }
                    val reply = result.data?.content?.takeIf { it.isNotBlank() }
                        ?: "AI 回复失败"
                    updateMessage(assistantId) { old -> old.copy(text = reply) }
                }

                is ApiResult.Error -> {
                    updateMessage(assistantId) { old ->
                        old.copy(text = "请求失败：${result.msg}")
                    }
                }
            }
        }
    }

    private suspend fun sendStreamMessage(
        projectId: String,
        sessionId: String,
        content: String,
        assistantId: String,
    ) {
        repository.chatStream(
            ChatRequest(
                projectId = projectId,
                sessionId = sessionId,
                message = content,
                modelId = modelId,
            )
        ).collect { event ->
            event.sessionId?.takeIf { it.isNotBlank() }?.let {
                this@ChatViewModel.sessionId = it
                SharePreferenceManager.putString(KEY_SESSION_ID, it)
            }

            when (event.type?.uppercase()) {
                "CONTENT" -> {
                    val token = event.content.orEmpty()
                    if (token.isEmpty()) return@collect
                    updateMessage(assistantId) { old ->
                        old.copy(
                            text = if (old.text == THINKING_TEXT) {
                                token
                            } else {
                                old.text + token
                            }
                        )
                    }
                }

                "DONE", "COMPLETE" -> {
                    val finalContent = event.content.orEmpty()
                    if (finalContent.isNotBlank()) {
                        updateMessage(assistantId) { old ->
                            old.copy(
                                text = if (old.text == THINKING_TEXT || old.text.isBlank()) {
                                    finalContent
                                } else {
                                    old.text
                                }
                            )
                        }
                    }
                }

                "ERROR" -> {
                    updateMessage(assistantId) { old ->
                        old.copy(text = event.content?.ifBlank { "AI 回复失败" } ?: "AI 回复失败")
                    }
                }
            }
        }
    }

    private suspend fun generateSessionTitle(
        projectId: String,
        message: String,
        modelId: String,
    ): String {
        var tempSessionId: String? = null
        val generated = StringBuilder()
        try {
            repository.createSession(
                projectId,
                CreateSessionRequest(
                    title = TITLE_GEN_SESSION_TITLE,
                    modelId = modelId,
                    metadata = emptyMap(),
                )
            ).collect { result ->
                when (result) {
                    is ApiResult.Success -> tempSessionId = result.data.id
                    is ApiResult.Error -> Unit
                }
            }

            tempSessionId?.let { titleSessionId ->
                repository.chat(
                    ChatRequest(
                        projectId = projectId,
                        sessionId = titleSessionId,
                        message = "请只输出一个不超过10个字的会话标题，不要解释，内容如下：$message",
                        modelId = modelId,
                    )
                ).collect { result ->
                    when (result) {
                        is ApiResult.Success -> result.data?.content
                            ?.takeIf { it.isNotBlank() }
                            ?.let { generated.append(it) }

                        is ApiResult.Error -> Unit
                    }
                }
            }
        } catch (_: Exception) {
            // 标题生成失败时使用首条消息裁剪结果，不阻断正常对话。
        } finally {
            tempSessionId?.let { id ->
                repository.deleteSession(id).collect { }
            }
        }

        return generated.toString()
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(TITLE_MAX_LENGTH)
            .ifBlank { fallbackTitle(message) }
    }

    private fun fallbackTitle(message: String): String {
        val cleaned = message.replace(Regex("\\s+"), " ").trim()
        return cleaned.take(TITLE_MAX_LENGTH).ifBlank { DEFAULT_SESSION_TITLE }
    }

    fun stopGenerate() {
        streamJob?.cancel()
        streamJob = null
        _sending.value = false
    }

    fun newChat() {
        if (_sending.value == true) {
            stopGenerate()
        }
        sessionId = null
        _messages.value = emptyList()
        SharePreferenceManager.remove(KEY_SESSION_ID)
        SharePreferenceManager.remove(KEY_SESSION_TITLE)
    }

    private suspend fun createSession(projectId: String, title: String): String? {
        var createdId: String? = null
        repository.createSession(
            projectId,
            CreateSessionRequest(
                title = title,
                modelId = modelId,
                metadata = emptyMap(),
            )
        ).collect { result ->
            when (result) {
                is ApiResult.Success -> createdId = result.data.id
                is ApiResult.Error -> _errorMessage.value = result.msg
            }
        }
        return createdId
    }

    private fun loadMessages(sessionId: String) {
        viewModelScope.launch {
            repository.getMessages(sessionId).collect { result ->
                when (result) {
                    is ApiResult.Success -> {
                        _messages.value = result.data.toUiMessages()
                    }

                    is ApiResult.Error -> {
                        _errorMessage.value = result.msg
                    }
                }
            }
        }
    }

    private fun loadSessions(projectId: String) {
        viewModelScope.launch {
            repository.getSessions(projectId).collect { result ->
                when (result) {
                    is ApiResult.Success -> {
                        _sessions.value = result.data
                    }

                    is ApiResult.Error -> {
                        _errorMessage.value = result.msg
                    }
                }
            }
        }
    }

    private fun appendMessage(
        text: String,
        role: ChatUiMessage.Role,
        id: String = UUID.randomUUID().toString(),
    ) {
        _messages.value = _messages.value.orEmpty() + ChatUiMessage(
            id = id,
            text = text,
            role = role,
        )
    }

    private fun updateMessage(
        id: String,
        transform: (ChatUiMessage) -> ChatUiMessage,
    ) {
        val messages = _messages.value.orEmpty()
        val index = messages.indexOfFirst { it.id == id }
        if (index < 0) return

        val newList = messages.toMutableList()
        newList[index] = transform(messages[index])
        _messages.value = newList
    }

    private fun List<AgentMessage>.toUiMessages(): List<ChatUiMessage> {
        return sortedBy { it.createdAt ?: it.updatedAt ?: "" }.mapNotNull { message ->
            val text = message.content?.parts
                ?.mapNotNull { it.text }
                ?.joinToString("\n")
                .orEmpty()
            if (text.isBlank()) return@mapNotNull null
            ChatUiMessage(
                id = message.id.orEmpty(),
                text = text,
                role = if (message.role == "user") {
                    ChatUiMessage.Role.USER
                } else {
                    ChatUiMessage.Role.ASSISTANT
                },
            )
        }
    }

    private companion object {
        const val KEY_PROJECT_ID = "chat_project_id"
        const val KEY_PROJECT_NAME = "chat_project_name"
        const val KEY_SESSION_ID = "chat_session_id"
        const val KEY_SESSION_TITLE = "chat_session_title"
        const val KEY_MODEL_ID = "chat_model_id"
        const val KEY_MODEL_NAME = "chat_model_name"
        const val DEFAULT_MODEL_ID = "deepseek-flash"
        const val DEFAULT_SESSION_TITLE = "会话标题"
        const val DEFAULT_PROJECT_ID = "ed801e08-fa02-4a6c-8439-b1598668f55c"
        const val THINKING_TEXT = "正在思考…"
        const val RECENT_SESSION_LIMIT = 6
        const val TITLE_GEN_SESSION_TITLE = "标题生成"
        const val TITLE_MAX_LENGTH = 10
    }
}
