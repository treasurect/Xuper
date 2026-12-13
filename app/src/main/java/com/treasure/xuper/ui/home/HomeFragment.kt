package com.treasure.xuper.ui.home

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import androidx.drawerlayout.widget.DrawerLayout
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.treasure.basic.helper.SharePreferenceManager
import com.treasure.basic.utils.ToastUtils
import com.treasure.xuper.R
import com.treasure.xuper.data.model.ProjectItem
import com.treasure.xuper.data.model.SessionInfo
import com.treasure.xuper.data.model.UserInfoResponse
import com.treasure.xuper.ui.chat.ChatAdapter
import com.treasure.xuper.ui.chat.ChatMode
import com.treasure.xuper.ui.chat.ChatViewModel
import com.treasure.xuper.ui.model.ModelSelectionBottomSheet

class HomeFragment : Fragment() {

    private val homeViewModel: HomeViewModel by viewModels()
    private val chatViewModel: ChatViewModel by viewModels()

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var recyclerMessages: RecyclerView
    private lateinit var recyclerProjectSessions: RecyclerView
    private lateinit var projectSessionAdapter: ProjectSessionAdapter
    private lateinit var bottomPanel: View
    private lateinit var tvSelectedModel: TextView
    private lateinit var tvDrawerUserName: TextView
    private lateinit var emptyPrompt: View
    private lateinit var etPrompt: EditText
    private lateinit var btnSend: ImageButton
    private lateinit var attachmentPanel: View
    private lateinit var attachmentsContainer: LinearLayout

    private val chatAdapter = ChatAdapter()
    private val attachments = mutableListOf<ChatAttachment>()
    private var latestProjects = emptyList<ProjectItem>()

    private val imagePicker = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        addAttachments(uris, AttachmentType.IMAGE)
    }

    private val filePicker = registerForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        addAttachments(uris, AttachmentType.FILE)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return inflater.inflate(R.layout.activity_main, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        drawerLayout = view.findViewById(R.id.drawerLayout)
        recyclerMessages = view.findViewById(R.id.recyclerMessages)
        recyclerProjectSessions = view.findViewById(R.id.recyclerProjectSessions)
        bottomPanel = view.findViewById(R.id.bottomPanel)
        tvDrawerUserName = view.findViewById(R.id.tvDrawerUserName)
        emptyPrompt = view.findViewById(R.id.emptyPrompt)
        etPrompt = view.findViewById(R.id.etPrompt)
        btnSend = view.findViewById(R.id.btnSend)
        attachmentPanel = view.findViewById(R.id.attachmentPanel)
        attachmentsContainer = view.findViewById(R.id.attachmentsContainer)

        projectSessionAdapter = ProjectSessionAdapter(
            onProjectLongClick = { showProjectActions(it) },
            onNewChatClick = { project ->
                drawerLayout.closeDrawer(GravityCompat.START)
                project.id?.takeIf { it.isNotBlank() }?.let { id ->
                    chatViewModel.selectProject(id, project.name.orEmpty())
                }
                chatViewModel.newChat()
                etPrompt.text?.clear()
                clearAttachments()
                hideKeyboard()
            },
            onSessionClick = { _, session ->
                drawerLayout.closeDrawer(GravityCompat.START)
                chatViewModel.selectSession(session)
                hideKeyboard()
            },
            onSessionLongClick = { _, session -> showSessionActions(session) },
        )
        recyclerProjectSessions.layoutManager = LinearLayoutManager(requireContext())
        recyclerProjectSessions.adapter = projectSessionAdapter

        SharePreferenceManager.getString(KEY_SELECTED_MODEL_NAME)?.takeIf { it.isNotBlank() }?.let {
            tvSelectedModel.text = it
        }

        recyclerMessages.layoutManager = LinearLayoutManager(requireContext())
        recyclerMessages.adapter = chatAdapter

        ViewCompat.setOnApplyWindowInsetsListener(view) { _, insets ->
            val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom
            val systemBarsBottom = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom
            val keyboardHeight = (imeBottom - systemBarsBottom).coerceAtLeast(0)
            bottomPanel.updatePadding(bottom = keyboardHeight)
            insets
        }

        childFragmentManager.setFragmentResultListener(
            ModelSelectionBottomSheet.REQUEST_KEY, viewLifecycleOwner
        ) { _, bundle ->
            val modelId = bundle.getString(ModelSelectionBottomSheet.EXTRA_MODEL_ID)
            val modelName = bundle.getString(ModelSelectionBottomSheet.EXTRA_MODEL_NAME)
            if (!modelId.isNullOrBlank() && !modelName.isNullOrBlank()) {
                tvSelectedModel.text = modelName
                chatViewModel.selectModel(modelId, modelName)
            }
            bundle.getString(ModelSelectionBottomSheet.EXTRA_CHAT_MODE)?.let {
                chatViewModel.selectChatMode(ChatMode.fromValue(it))
            }
        }

        childFragmentManager.setFragmentResultListener(
            ModelSelectionBottomSheet.MODE_REQUEST_KEY, viewLifecycleOwner
        ) { _, bundle ->
            bundle.getString(ModelSelectionBottomSheet.EXTRA_CHAT_MODE)?.let {
                chatViewModel.selectChatMode(ChatMode.fromValue(it))
            }
        }

        bindClickListeners(view)
        initInput()
        observeViewModel()
        homeViewModel.loadHomeData()
        updateSendState()
    }

    private fun bindClickListeners(view: View) {
        view.findViewById<View>(R.id.btnMenu).setOnClickListener {
            chatViewModel.refreshSessions()
            drawerLayout.openDrawer(GravityCompat.START)
        }
        view.findViewById<View>(R.id.btnMore).setOnClickListener {
            ToastUtils.show("更多功能预留")
        }
        view.findViewById<View>(R.id.btnModel).setOnClickListener {
            openModelSelection()
        }
        btnSend.setOnClickListener {
            sendPrompt()
        }
        view.findViewById<View>(R.id.btnAction1).setOnClickListener {
            ToastUtils.show("相机功能预留")
        }
        view.findViewById<View>(R.id.btnAction2).setOnClickListener {
            imagePicker.launch("image/*")
        }
        view.findViewById<View>(R.id.btnAction3).setOnClickListener {
            filePicker.launch(arrayOf("*/*"))
        }

        view.findViewById<View>(R.id.tvNewChat).setOnClickListener {
            newChat()
        }
        view.findViewById<View>(R.id.tvLibrary).setOnClickListener {
            ToastUtils.show("资料库功能预留")
        }
        view.findViewById<View>(R.id.tvStore).setOnClickListener {
            ToastUtils.show("A商店功能预留")
        }
        view.findViewById<View>(R.id.tvModelLibrary).setOnClickListener {
            drawerLayout.closeDrawer(GravityCompat.START)
            openModelSelection()
        }
        view.findViewById<View>(R.id.btnAddProject).setOnClickListener {
            showProjectDialog()
        }
    }

    private fun observeViewModel() {
        chatViewModel.messages.observe(viewLifecycleOwner) { messages ->
            chatAdapter.submitList(messages)
            emptyPrompt.isVisible = messages.isEmpty()
            recyclerMessages.isVisible = messages.isNotEmpty()
            if (messages.isNotEmpty()) {
                recyclerMessages.scrollToPosition((messages.size - 1).coerceAtLeast(0))
            }
        }
        chatViewModel.sending.observe(viewLifecycleOwner) {
            updateSendState()
        }
        chatViewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                ToastUtils.show(message)
            }
        }
        chatViewModel.projectSessions.observe(viewLifecycleOwner) {
            renderProjectSessions()
        }

        homeViewModel.projects.observe(viewLifecycleOwner) { projects ->
            latestProjects = projects
            chatViewModel.loadProjectSessions(
                projects.mapNotNull { it.id?.takeIf { id -> id.isNotBlank() } })
            renderProjectSessions()
        }
        homeViewModel.userInfo.observe(viewLifecycleOwner) { renderUserInfo(it) }
        homeViewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                ToastUtils.show(message)
            }
        }
    }

    private fun renderProjectSessions() {
        val sessionsByProject = chatViewModel.projectSessions.value.orEmpty()
        val groups = latestProjects.map { project ->
            ProjectSessionGroup(
                project = project,
                sessions = sessionsByProject[project.id.orEmpty()].orEmpty(),
            )
        }
        projectSessionAdapter.submitList(
            groups = groups,
            selectedProjectId = chatViewModel.currentProjectId(),
            selectedSessionId = chatViewModel.currentSessionId(),
        )
    }

    private fun initInput() {
        etPrompt.setOnEditorActionListener { _, actionId, event ->
            val sendByIme = actionId == EditorInfo.IME_ACTION_SEND
            val sendByEnter =
                event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN && !event.isShiftPressed
            if (sendByIme || sendByEnter) {
                sendPrompt()
                true
            } else {
                false
            }
        }

        etPrompt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) =
                Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                updateSendState()
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })

        view?.findViewById<View>(R.id.chatArea)?.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN && etPrompt.hasFocus()) {
                hideKeyboard()
            }
            false
        }
    }

    private fun sendPrompt() {
        if (chatViewModel.sending.value == true) {
            chatViewModel.stopGenerate()
            updateSendState()
            return
        }

        val text = etPrompt.text.toString().trim()
        if (text.isEmpty() && attachments.isEmpty()) {
            ToastUtils.show("请输入消息")
            return
        }
        if (text.isEmpty()) {
            ToastUtils.show("当前版本暂不支持仅发送附件，请同时输入文字")
            return
        }

        chatViewModel.sendMessage(text)
        etPrompt.text.clear()
        clearAttachments()
        hideKeyboard()
    }

    private fun newChat() {
        if (chatViewModel.sending.value == true) {
            chatViewModel.stopGenerate()
        }
        etPrompt.text?.clear()
        clearAttachments()
        closeDrawer()
        hideKeyboard()
        chatViewModel.newChat()
    }

    private fun updateSendState() {
        val sending = chatViewModel.sending.value == true
        val empty = attachments.isEmpty() && etPrompt.text.toString().trim().isEmpty()

        btnSend.isSelected = sending
        btnSend.setImageResource(if (sending) R.drawable.ic_stop else R.drawable.ic_send)
        btnSend.setBackgroundResource(
            when {
                sending -> R.drawable.bg_stop_circle
                empty -> R.drawable.bg_send_disabled
                else -> R.drawable.bg_send_circle
            }
        )
        btnSend.isEnabled = sending || !empty
    }

    private fun openModelSelection() {
        ModelSelectionBottomSheet().show(childFragmentManager, ModelSelectionBottomSheet.TAG)
    }

    private fun showProjectDialog(existing: ProjectItem? = null) {
        val context = requireContext()
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(16), dp(20), 0)
        }
        val nameInput = EditText(context).apply {
            hint = "项目名称"
            setText(existing?.name.orEmpty())
            inputType = InputType.TYPE_CLASS_TEXT
        }
        val descInput = EditText(context).apply {
            hint = "项目描述"
            setText(existing?.description.orEmpty())
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
        }
        container.addView(nameInput)
        container.addView(descInput)

        MaterialAlertDialogBuilder(context).setTitle(if (existing == null) "新建项目" else "更新项目")
            .setView(container).setPositiveButton("保存") { _, _ ->
                val name = nameInput.text.toString().trim()
                if (name.isEmpty()) {
                    ToastUtils.show("请输入项目名称")
                    return@setPositiveButton
                }
                if (existing == null) {
                    homeViewModel.createProject(name, descInput.text.toString().trim())
                } else {
                    existing.id?.let {
                        homeViewModel.updateProject(it, name, descInput.text.toString().trim())
                    }
                }
            }.setNegativeButton("取消", null).show()
    }

    private fun showSessionDialog(existing: SessionInfo? = null) {
        val context = requireContext()
        val input = EditText(context).apply {
            hint = "会话标题"
            setText(existing?.title.orEmpty())
            inputType = InputType.TYPE_CLASS_TEXT
            setPadding(dp(20), dp(8), dp(20), dp(8))
        }
        MaterialAlertDialogBuilder(context).setTitle(if (existing == null) "新建会话" else "更新会话")
            .setView(input).setPositiveButton("保存") { _, _ ->
                val title = input.text.toString().trim()
                if (title.isEmpty()) {
                    ToastUtils.show("请输入会话标题")
                    return@setPositiveButton
                }
                if (existing == null) {
                    chatViewModel.createManualSession(title)
                } else {
                    existing.id?.let { chatViewModel.updateSession(it, title) }
                }
            }.setNegativeButton("取消", null).show()
    }

    private fun showProjectActions(project: ProjectItem) {
        val options = arrayOf("更新", "删除")
        MaterialAlertDialogBuilder(requireContext()).setTitle(project.name.orEmpty())
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showProjectDialog(project)
                    1 -> project.id?.let { homeViewModel.deleteProject(it) }
                }
            }.show()
    }

    private fun showSessionActions(session: SessionInfo) {
        val options = arrayOf("更新", "删除")
        MaterialAlertDialogBuilder(requireContext()).setTitle(session.title.orEmpty())
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showSessionDialog(session)
                    1 -> session.id?.let { chatViewModel.deleteSession(it) }
                }
            }.show()
    }

    private fun renderUserInfo(info: UserInfoResponse?) {
        val name =
            info?.nickname.orEmpty().ifBlank { info?.username.orEmpty().ifBlank { "未登录" } }
        tvDrawerUserName.text = name
    }

    private fun addAttachments(uris: List<Uri>, type: AttachmentType) {
        if (uris.isEmpty()) return
        uris.forEach { uri ->
            tryPersistUriPermission(uri)
            if (attachments.none { it.uri == uri }) {
                attachments += ChatAttachment(uri, type)
            }
        }
        renderAttachments()
    }

    private fun tryPersistUriPermission(uri: Uri) {
        try {
            requireContext().contentResolver.takePersistableUriPermission(
                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // 部分文件管理器不返回可持久化权限，忽略即可。
        }
    }

    private fun removeAttachment(index: Int) {
        if (index in attachments.indices) {
            attachments.removeAt(index)
        }
    }

    private fun clearAttachments() {
        attachments.clear()
        renderAttachments()
    }

    private fun renderAttachments() {
        attachmentsContainer.removeAllViews()
        attachmentPanel.isVisible = attachments.isNotEmpty()

        attachments.forEachIndexed { index, attachment ->
            val itemView = layoutInflater.inflate(
                R.layout.item_attachment, attachmentsContainer, false
            )
            val ivThumb = itemView.findViewById<ImageView>(R.id.ivAttachmentThumb)

            if (attachment.type == AttachmentType.IMAGE) {
                Glide.with(requireContext()).load(attachment.uri).centerCrop().into(ivThumb)
            } else {
                ivThumb.setImageResource(R.drawable.ic_attachment_file)
                ivThumb.scaleType = ImageView.ScaleType.CENTER_INSIDE
            }

            itemView.findViewById<View>(R.id.btnRemoveAttachment).setOnClickListener {
                removeAttachment(index)
                renderAttachments()
            }

            attachmentsContainer.addView(itemView)
        }

        updateSendState()
    }

    private fun closeDrawer() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START)
        }
    }

    private fun hideKeyboard() {
        val imm =
            requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(etPrompt.windowToken, 0)
        etPrompt.clearFocus()
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    private data class ChatAttachment(
        val uri: Uri,
        val type: AttachmentType,
    )

    private enum class AttachmentType {
        IMAGE, FILE,
    }

    private companion object {
        const val KEY_SELECTED_MODEL_NAME = "chat_model_name"
    }
}
