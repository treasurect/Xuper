package com.treasure.xuper.ui.verify

import android.content.Context
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.treasure.basic.utils.ToastUtils
import com.treasure.xuper.R

class VerifyCodeFragment : Fragment() {

    private val viewModel: VerifyCodeViewModel by viewModels()
    private var navigatingToHome = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return inflater.inflate(R.layout.activity_verify_code, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val account = requireArguments().getString(KEY_ACCOUNT).orEmpty()
        val etCode = view.findViewById<EditText>(R.id.etCode)
        val btnConfirm = view.findViewById<Button>(R.id.btnConfirm)
        val tvAccountDesc = view.findViewById<TextView>(R.id.tvAccountDesc)
        val tvResend = view.findViewById<TextView>(R.id.tvResend)
        val progressIndicator = view.findViewById<ProgressBar>(R.id.progressIndicator)

        view.findViewById<TextView>(R.id.btnBack).setOnClickListener {
            findNavController().navigateUp()
        }

        tvAccountDesc.text = getString(R.string.verify_code_desc, account)
        tvResend.setOnClickListener {
            ToastUtils.show("验证码发送功能预留，已模拟重发")
        }

        etCode.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val code = s?.toString().orEmpty()
                if (code.length == 6) {
                    hideKeyboard(etCode)
                    viewModel.submitCode(code)
                }
            }

            override fun afterTextChanged(s: Editable?) = Unit
        })

        btnConfirm.setOnClickListener {
            val code = etCode.text.toString()
            if (code.length != 6) {
                ToastUtils.show("请输入 6 位验证码")
            } else {
                hideKeyboard(etCode)
                viewModel.submitCode(code)
            }
        }

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                VerifyCodeUiState.Idle -> Unit
                VerifyCodeUiState.Loading -> {
                    btnConfirm.isEnabled = false
                    progressIndicator.visibility = View.VISIBLE
                }

                is VerifyCodeUiState.Success -> {
                    progressIndicator.visibility = View.GONE
                    goToHome()
                }

                is VerifyCodeUiState.Error -> {
                    btnConfirm.isEnabled = true
                    progressIndicator.visibility = View.GONE
                    ToastUtils.show(state.message)
                }
            }
        }
    }

    private fun goToHome() {
        if (navigatingToHome) return
        navigatingToHome = true
        findNavController().navigate(R.id.action_verify_to_home)
    }

    private fun hideKeyboard(view: View) {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    private companion object {
        const val KEY_ACCOUNT = "account"
    }
}
