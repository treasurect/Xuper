package com.treasure.xuper.ui.verify

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.treasure.basic.SharedKey
import com.treasure.basic.helper.SharePreferenceManager
import com.treasure.basic.network.ApiResult
import com.treasure.xuper.data.repository.AuthRepository
import kotlinx.coroutines.launch

sealed interface VerifyCodeUiState {
    data object Idle : VerifyCodeUiState
    data object Loading : VerifyCodeUiState
    data class Success(val token: String) : VerifyCodeUiState
    data class Error(val message: String) : VerifyCodeUiState
}

class VerifyCodeViewModel : ViewModel() {

    private val repository = AuthRepository()
    private val _uiState = MutableLiveData<VerifyCodeUiState>(VerifyCodeUiState.Idle)
    val uiState: LiveData<VerifyCodeUiState> = _uiState

    fun submitCode(code: String) {
        if (code.length != 6 || _uiState.value is VerifyCodeUiState.Loading) return

        _uiState.value = VerifyCodeUiState.Loading
        viewModelScope.launch {
            repository.requestToken(USERNAME, PASSWORD).collect { result ->
                when (result) {
                    is ApiResult.Success -> {
                        val token = result.data?.token
                        if (token.isNullOrBlank()) {
                            _uiState.value = VerifyCodeUiState.Error("获取 token 失败")
                        } else {
                            SharePreferenceManager.putString(SharedKey.ACCESS_TOKEN, token)
                            SharePreferenceManager.putBoolean(SharedKey.KEY_LOGGED_IN, true)
                            _uiState.value = VerifyCodeUiState.Success(token)
                        }
                    }

                    is ApiResult.Error -> {
                        _uiState.value = VerifyCodeUiState.Error(result.msg)
                    }
                }
            }
        }
    }

    private companion object {
        const val USERNAME = "Python"
        const val PASSWORD = "Tct123456"
    }
}
