package com.example.dummystore.ui.screens.others

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.dummystore.data.ApiResult
import com.example.dummystore.data.AuthRequest
import com.example.dummystore.data.ProductRepository
import com.example.dummystore.data.User
import com.example.dummystore.data.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor (
    private val productRepository: ProductRepository,
    private val userPreferencesRepository: UserPreferencesRepository
): ViewModel() {

    val currentUser: StateFlow<User?> = userPreferencesRepository.userData
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _userData = MutableStateFlow<ApiResult<User>>(ApiResult.Loading)
    val userData: StateFlow<ApiResult<User>> = _userData

    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password

    fun updateUsername(newUsername: String) {
        _username.value = newUsername
    }

    fun updatePassword(newPassword: String) {
        _password.value = newPassword
    }

    fun login() {
        viewModelScope.launch {
            _userData.value = ApiResult.Loading
            try {
                val authRequest = AuthRequest(username = _username.value, password = _password.value)
                val data = productRepository.login(authRequest)
                userPreferencesRepository.saveUser(data)
                _userData.value = ApiResult.Success(data)
            } catch (e: Exception) {
                _userData.value = ApiResult.Error(e.message)
            }
        }
    }

    init {
        Log.d("LoginViewModel_USERDATA", "${currentUser.value}")
    }

    fun logout() {
        viewModelScope.launch {
            userPreferencesRepository.clearSession()
        }
    }
}
