package com.treasure.xuper.ui.login

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.treasure.basic.utils.ToastUtils
import com.treasure.xuper.R

class LoginFragment : Fragment() {

    private lateinit var etAccount: EditText
    private lateinit var tvCountryCode: TextView
    private lateinit var btnContinue: Button
    private lateinit var progressIndicator: ProgressBar

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return inflater.inflate(R.layout.activity_login, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etAccount = view.findViewById(R.id.etAccount)
        tvCountryCode = view.findViewById(R.id.tvCountryCode)
        btnContinue = view.findViewById(R.id.btnContinue)
        progressIndicator = view.findViewById(R.id.progressIndicator)

        etAccount.addTextChangedListener(accountWatcher)
        btnContinue.setOnClickListener { validateAndContinue() }
    }

    private val accountWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            val type = detectAccountType(s?.toString().orEmpty())
            tvCountryCode.visibility = if (type == AccountType.PHONE) View.VISIBLE else View.GONE
            btnContinue.isEnabled = type != AccountType.INVALID
        }

        override fun afterTextChanged(s: Editable?) = Unit
    }

    private fun validateAndContinue() {
        val input = etAccount.text.toString().trim()
        val type = detectAccountType(input)
        if (type == AccountType.INVALID) {
            ToastUtils.show("请输入正确的手机号或邮箱")
            return
        }

        val account = when (type) {
            AccountType.EMAIL -> input
            AccountType.PHONE -> {
                val normalized = input.replace(Regex("\\s+"), "")
                if (normalized.startsWith("+")) normalized else "+86$normalized"
            }

            AccountType.INVALID -> return
        }

        btnContinue.isEnabled = false
        progressIndicator.visibility = View.VISIBLE

        Handler(Looper.getMainLooper()).postDelayed({
            if (!isAdded) return@postDelayed
            findNavController().navigate(
                R.id.action_login_to_verify,
                bundleOf(KEY_ACCOUNT to account)
            )
        }, 500L)
    }

    private fun detectAccountType(input: String): AccountType {
        val value = input.trim()
        return when {
            Patterns.EMAIL_ADDRESS.matcher(value).matches() -> AccountType.EMAIL
            value.matches(PHONE_REGEX) -> AccountType.PHONE
            else -> AccountType.INVALID
        }
    }

    private enum class AccountType {
        EMAIL,
        PHONE,
        INVALID,
    }

    private companion object {
        const val KEY_ACCOUNT = "account"
        val PHONE_REGEX = Regex("^\\+?[0-9\\s]{6,15}$")
    }
}
