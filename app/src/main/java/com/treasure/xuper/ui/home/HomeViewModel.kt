package com.treasure.xuper.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.treasure.basic.network.ApiResult
import com.treasure.xuper.data.model.ProjectItem
import com.treasure.xuper.data.model.UpdateProjectRequest
import com.treasure.xuper.data.model.UserInfoResponse
import com.treasure.xuper.data.repository.HomeRepository
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val repository = HomeRepository()

    private val _projects = MutableLiveData<List<ProjectItem>>(emptyList())
    val projects: LiveData<List<ProjectItem>> = _projects

    private val _userInfo = MutableLiveData<UserInfoResponse?>()
    val userInfo: LiveData<UserInfoResponse?> = _userInfo

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    fun loadHomeData() {
        loadProjects()
        loadUserInfo()
    }

    fun createProject(name: String, description: String?) {
        viewModelScope.launch {
            repository.createProject(name, OWNER_ID.toString(), description).collect { result ->
                when (result) {
                    is ApiResult.Success -> loadProjects()
                    is ApiResult.Error -> _errorMessage.value = result.msg
                }
            }
        }
    }

    fun updateProject(projectId: String, name: String, description: String?) {
        viewModelScope.launch {
            repository.updateProject(
                projectId,
                UpdateProjectRequest(name = name, description = description)
            ).collect { result ->
                when (result) {
                    is ApiResult.Success -> loadProjects()
                    is ApiResult.Error -> _errorMessage.value = result.msg
                }
            }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            repository.deleteProject(projectId).collect { result ->
                when (result) {
                    is ApiResult.Success -> loadProjects()
                    is ApiResult.Error -> _errorMessage.value = result.msg
                }
            }
        }
    }

    private fun loadProjects() {
        viewModelScope.launch {
            repository.getProjects(OWNER_ID).collect { result ->
                when (result) {
                    is ApiResult.Success -> _projects.value = result.data
                    is ApiResult.Error -> _errorMessage.value = result.msg
                }
            }
        }
    }

    private fun loadUserInfo() {
        viewModelScope.launch {
            repository.getUserInfo().collect { result ->
                when (result) {
                    is ApiResult.Success -> _userInfo.value = result.data
                    is ApiResult.Error -> _errorMessage.value = result.msg
                }
            }
        }
    }

    private companion object {
        const val OWNER_ID = 18
    }
}
