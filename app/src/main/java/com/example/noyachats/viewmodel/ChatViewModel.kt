package com.example.noyachats.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.noyachats.data.models.Message
import com.example.noyachats.data.models.Room
import com.example.noyachats.data.models.User
import com.example.noyachats.data.repository.ChatRepository
import com.example.noyachats.data.repository.Result
import com.example.noyachats.utils.SocketManager
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ChatViewModel(private val repository: ChatRepository) : ViewModel() {

    private val _rooms         = MutableLiveData<List<Room>>()
    val rooms: LiveData<List<Room>> = _rooms

    private val _messages      = MutableLiveData<List<Message>>()
    val messages: LiveData<List<Message>> = _messages

    private val _isLoading     = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error         = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _searchResults = MutableLiveData<List<User>>()
    val searchResults: LiveData<List<User>> = _searchResults

    private val _isTyping      = MutableLiveData<Boolean>()
    val isTyping: LiveData<Boolean> = _isTyping

    private val _newRoom       = MutableLiveData<Room>()
    val newRoom: LiveData<Room> = _newRoom

    val currentUserId = repository.getCurrentUserId()

    init {
        SocketManager.connect()
        observeSocket()
    }

    private fun observeSocket() {
        viewModelScope.launch {
            SocketManager.newMessage.collectLatest { msg ->
                val list = _messages.value?.toMutableList() ?: mutableListOf()
                list.add(msg)
                _messages.postValue(list)
            }
        }
        viewModelScope.launch {
            SocketManager.userTyping.collectLatest { (_, typing) ->
                _isTyping.postValue(typing)
            }
        }
    }

    fun loadRooms() {
        _isLoading.value = true
        viewModelScope.launch {
            when (val r = repository.getRooms()) {
                is Result.Success -> { _rooms.value = r.data;    _isLoading.value = false }
                is Result.Error   -> { _error.value = r.message; _isLoading.value = false }
            }
        }
    }

    fun loadMessages(roomId: String) {
        _isLoading.value = true
        SocketManager.joinRoom(roomId)
        viewModelScope.launch {
            when (val r = repository.getMessages(roomId)) {
                is Result.Success -> { _messages.value = r.data;  _isLoading.value = false }
                is Result.Error   -> { _error.value = r.message;  _isLoading.value = false }
            }
        }
    }

    fun sendMessage(roomId: String, content: String) {
        if (content.isBlank()) return
        SocketManager.sendMessage(roomId, content)
    }

    fun sendTyping(roomId: String, isTyping: Boolean) =
        SocketManager.sendTyping(roomId, isTyping)

    fun searchUsers(query: String) {
        if (query.length < 2) { _searchResults.value = emptyList(); return }
        viewModelScope.launch {
            when (val r = repository.searchUsers(query)) {
                is Result.Success -> _searchResults.value = r.data
                is Result.Error   -> _error.value = r.message
            }
        }
    }

    fun startDirectChat(userId: String) {
        viewModelScope.launch {
            when (val r = repository.createDirectRoom(userId)) {
                is Result.Success -> _newRoom.value = r.data
                is Result.Error   -> _error.value = r.message
            }
        }
    }

    fun logout() { viewModelScope.launch { repository.logout() } }

    override fun onCleared() { super.onCleared(); SocketManager.disconnect() }

    class Factory(private val repository: ChatRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ChatViewModel(repository) as T
    }
}
