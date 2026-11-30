package com.qasim.servermsgapp.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qasim.servermsgapp.data.ChatRepository
import com.qasim.servermsgapp.data.Message
import com.qasim.servermsgapp.data.User
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun submit(
        isSignUp: Boolean,
        name: String,
        email: String,
        password: String,
        onSuccess: () -> Unit
    ) {
        val cleanName = name.trim()
        val cleanEmail = email.trim()

        errorMessage = when {
            isSignUp && cleanName.isEmpty() -> "Please enter your name"
            cleanEmail.isEmpty() -> "Please enter your email"
            password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }
        if (errorMessage != null) return

        viewModelScope.launch {
            isLoading = true
            try {
                if (isSignUp) {
                    ChatRepository.signUp(cleanName, cleanEmail, password)
                } else {
                    ChatRepository.logIn(cleanEmail, password)
                }
                onSuccess()
            } catch (e: Exception) {
                errorMessage = e.localizedMessage ?: "Something went wrong"
            } finally {
                isLoading = false
            }
        }
    }
}

class UsersViewModel : ViewModel() {

    var errorMessage by mutableStateOf<String?>(null)
        private set

    /** null = still loading */
    val users: StateFlow<List<User>?> = ChatRepository.usersFlow()
        .catch { e ->
            errorMessage = e.localizedMessage
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

class ChatViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val otherUid: String = checkNotNull(savedStateHandle["uid"])
    val myUid: String = ChatRepository.currentUserId.orEmpty()

    var errorMessage by mutableStateOf<String?>(null)
        private set

    val messages: StateFlow<List<Message>> = ChatRepository.messagesFlow(otherUid)
        .catch { e ->
            errorMessage = e.localizedMessage
            emit(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun send(text: String) {
        val clean = text.trim()
        if (clean.isNotEmpty()) ChatRepository.sendMessage(otherUid, clean)
    }
}
