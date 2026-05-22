package com.example.noyachats.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.noyachats.data.models.User
import com.example.noyachats.data.repository.ChatRepository
import com.example.noyachats.data.repository.Result
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: ChatRepository) : ViewModel() {

    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState

    fun login(email: String, password: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            when (val result = repository.login(email, password)) {
                is Result.Success -> _authState.value = AuthState.Success(result.data.user)
                is Result.Error   -> _authState.value = AuthState.Error(result.message)
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        _authState.value = AuthState.Loading
        viewModelScope.launch {
            when (val result = repository.register(username, email, password)) {
                is Result.Success -> _authState.value = AuthState.Success(result.data.user)
                is Result.Error   -> _authState.value = AuthState.Error(result.message)
            }
        }
    }

    class Factory(private val repository: ChatRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            AuthViewModel(repository) as T
    }
}

sealed class AuthState {
    object Loading : AuthState()
    data class Success(val user: User) : AuthState()
    data class Error(val message: String) : AuthState()
}
