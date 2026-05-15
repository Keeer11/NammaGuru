package com.nammaguruapp.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nammaguruapp.NammaGuruApplication
import com.nammaguruapp.data.model.User
import com.nammaguruapp.data.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val currentUser: User? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val db = (application as NammaGuruApplication).database
    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state

    fun login(username: String, password: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val user = db.userDao().login(username.trim(), password.trim())
            if (user != null) {
                _state.value = _state.value.copy(currentUser = user, isLoading = false)
            } else {
                _state.value = _state.value.copy(error = "Invalid username or password", isLoading = false)
            }
        }
    }

    fun register(username: String, password: String, name: String, email: String, phone: String, village: String, role: UserRole) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            val existing = db.userDao().getUserByUsername(username.trim())
            if (existing != null) {
                _state.value = _state.value.copy(error = "Username already exists", isLoading = false)
                return@launch
            }
            val user = User(
                username = username.trim(), password = password.trim(), role = role,
                name = name.trim(), email = email.trim(), phone = phone.trim(), village = village.trim()
            )
            val id = db.userDao().insert(user)
            _state.value = _state.value.copy(currentUser = user.copy(id = id), isLoading = false)
        }
    }

    fun logout() {
        _state.value = AuthState()
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
