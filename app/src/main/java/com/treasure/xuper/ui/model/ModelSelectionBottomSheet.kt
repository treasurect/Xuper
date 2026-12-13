package com.treasure.xuper.ui.model

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.treasure.basic.helper.SharePreferenceManager
import com.treasure.xuper.R
import com.treasure.xuper.data.model.LlmModelDefinition
import com.treasure.xuper.ui.chat.ChatMode
import com.treasure.xuper.ui.chat.PREF_KEY_CHAT_MODE

class ModelSelectionBottomSheet : BottomSheetDialogFragment() {

    private val viewModel: ModelSelectionViewModel by viewModels()
    private val allModels = mutableListOf<LlmModelDefinition>()
    private var selectedProvider: String? = null
    private var query: String = ""
    private var selectedMode: ChatMode = ChatMode.fromValue(
        SharePreferenceManager.getString(PREF_KEY_CHAT_MODE)
    )

    private lateinit var chipContainer: LinearLayout
    private lateinit var modelsContainer: LinearLayout
    private lateinit var btnNormalMode: TextView
    private lateinit var btnStreamMode: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return inflater.inflate(R.layout.activity_model_selection, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        chipContainer = view.findViewById(R.id.chipContainer)
        modelsContainer = view.findViewById(R.id.modelsContainer)
        btnNormalMode = view.findViewById(R.id.btnNormalMode)
        btnStreamMode = view.findViewById(R.id.btnStreamMode)

        view.findViewById<TextView>(R.id.btnBack).setOnClickListener { dismiss() }
        btnNormalMode.setOnClickListener { selectMode(ChatMode.NORMAL) }
        btnStreamMode.setOnClickListener { selectMode(ChatMode.STREAM) }
        renderModeSelection()
        view.findViewById<EditText>(R.id.etSearch).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString().orEmpty().trim()
                renderModels()
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })

        viewModel.models.observe(viewLifecycleOwner) { models ->
            allModels.clear()
            allModels.addAll(models)
            renderProviderChips()
            renderModels()
        }
        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            if (!message.isNullOrBlank()) {
                android.widget.Toast.makeText(requireContext(), message, android.widget.Toast.LENGTH_SHORT)
                    .show()
            }
        }
        viewModel.loadModels()
    }

    private fun selectMode(mode: ChatMode) {
        selectedMode = mode
        renderModeSelection()
        parentFragmentManager.setFragmentResult(
            MODE_REQUEST_KEY,
            bundleOf(EXTRA_CHAT_MODE to mode.value)
        )
    }

    private fun renderModeSelection() {
        renderModeButton(btnNormalMode, ChatMode.NORMAL)
        renderModeButton(btnStreamMode, ChatMode.STREAM)
    }

    private fun renderModeButton(view: TextView, mode: ChatMode) {
        val selected = selectedMode == mode
        view.setBackgroundResource(
            if (selected) R.drawable.bg_user_bubble else R.drawable.bg_chip
        )
        view.setTextColor(
            requireContext().getColor(if (selected) R.color.white else R.color.black)
        )
    }

    private fun renderProviderChips() {
        chipContainer.removeAllViews()
        val providers = linkedSetOf<String>().apply { add("全部") }
        allModels.map { it.safeProviderId }.distinct().forEach { providers.add(it) }

        providers.forEach { provider ->
            chipContainer.addView(createChip(provider))
        }
    }

    private fun createChip(text: String): TextView {
        return TextView(requireContext()).apply {
            this.text = text
            textSize = 14f
            setTextColor(requireContext().getColor(R.color.black))
            setBackgroundResource(R.drawable.bg_chip)
            setPadding(dp(14), dp(8), dp(14), dp(8))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = dp(8)
            }
            setOnClickListener {
                selectedProvider = if (text == "全部") null else text
                renderModels()
            }
        }
    }

    private fun renderModels() {
        modelsContainer.removeAllViews()
        val filtered = allModels.filter { model ->
            val providerMatched = selectedProvider == null || model.safeProviderId == selectedProvider
            val queryMatched = query.isBlank() ||
                model.safeModelName.contains(query, ignoreCase = true) ||
                model.safeProviderId.contains(query, ignoreCase = true)
            providerMatched && queryMatched
        }

        if (filtered.isEmpty()) {
            modelsContainer.addView(
                TextView(requireContext()).apply {
                    text = "暂无匹配模型"
                    textSize = 15f
                    setTextColor(requireContext().getColor(R.color.xuper_text_hint))
                    setPadding(dp(8), dp(24), dp(8), dp(24))
                }
            )
            return
        }

        filtered.forEach { model ->
            modelsContainer.addView(createModelCard(model))
        }
    }

    private fun createModelCard(model: LlmModelDefinition): LinearLayout {
        return LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.bg_input)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(10)
            }

            addView(TextView(requireContext()).apply {
                text = model.safeModelName
                textSize = 17f
                setTextColor(requireContext().getColor(R.color.black))
            })

            addView(TextView(requireContext()).apply {
                text = model.safeProviderId
                textSize = 13f
                setTextColor(requireContext().getColor(R.color.xuper_text_hint))
                setPadding(0, dp(4), 0, dp(4))
            })

            addView(TextView(requireContext()).apply {
                text = model.capabilityText()
                textSize = 13f
                setTextColor(requireContext().getColor(R.color.xuper_text_hint))
            })

            setOnClickListener {
                parentFragmentManager.setFragmentResult(
                    REQUEST_KEY,
                    bundleOf(
                        EXTRA_MODEL_ID to model.safeModelId,
                        EXTRA_MODEL_NAME to model.safeModelName,
                        EXTRA_CHAT_MODE to selectedMode.value,
                    )
                )
                dismiss()
            }
        }
    }

    private fun LlmModelDefinition.capabilityText(): String {
        val capabilities = capabilities ?: return ""
        return buildList {
            if (capabilities.streaming) add("流式")
            if (capabilities.vision) add("视觉")
            if (capabilities.reasoning) add("推理")
            if (capabilities.toolCalling) add("工具调用")
            if (capabilities.jsonMode) add("JSON")
        }.joinToString(" · ")
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }

    companion object {
        const val TAG = "ModelSelectionBottomSheet"
        const val REQUEST_KEY = "model_selection_result"
        const val MODE_REQUEST_KEY = "model_mode_result"
        const val EXTRA_MODEL_ID = "model_id"
        const val EXTRA_MODEL_NAME = "model_name"
        const val EXTRA_CHAT_MODE = "chat_mode"
    }
}
