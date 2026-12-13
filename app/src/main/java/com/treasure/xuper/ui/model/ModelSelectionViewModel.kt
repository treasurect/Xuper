package com.treasure.xuper.ui.model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.treasure.basic.network.ApiResult
import com.treasure.xuper.data.model.LlmModelDefinition
import com.treasure.xuper.data.repository.ModelRepository
import kotlinx.coroutines.launch

class ModelSelectionViewModel : ViewModel() {

    private val repository = ModelRepository()

    private val _models = MutableLiveData<List<LlmModelDefinition>>(emptyList())
    val models: LiveData<List<LlmModelDefinition>> = _models

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun loadModels() {
        _loading.value = true
        viewModelScope.launch {
            repository.getModels().collect { result ->
                _loading.value = false
                when (result) {
                    is ApiResult.Success -> _models.value = result.data
                    is ApiResult.Error -> _errorMessage.value = result.msg
                }
            }
        }
    }
}
