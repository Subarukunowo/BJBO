package com.example.bjbo.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.bjbo.data.repository.AuthRepository
import com.example.bjbo.model.UiState
import com.example.bjbo.model.User
import com.example.bjbo.model.UserRespons

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _loginState = MutableLiveData<UiState<UserRespons>>(UiState.Idle)
    val loginState: LiveData<UiState<UserRespons>> = _loginState

    private val _registerState = MutableLiveData<UiState<User>>(UiState.Idle)
    val registerState: LiveData<UiState<User>> = _registerState

    fun login(email: String, password: String) {
        _loginState.value = UiState.Loading
        repository.login(email, password) { result ->
            result.fold(
                onSuccess = { _loginState.value = UiState.Success(it) },
                onFailure = { _loginState.value = UiState.Error(it.message ?: "Login gagal") }
            )
        }
    }

    fun register(name: String, email: String, password: String) {
        _registerState.value = UiState.Loading
        repository.register(name, email, password) { result ->
            result.fold(
                onSuccess = { _registerState.value = UiState.Success(it) },
                onFailure = { _registerState.value = UiState.Error(it.message ?: "Registrasi gagal") }
            )
        }
    }
}
