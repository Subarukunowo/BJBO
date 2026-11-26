package com.example.bjbo.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.bjbo.data.repository.WalletStoreRepository
import com.example.bjbo.model.StoreInfo
import com.example.bjbo.model.StoreRegisterRequest
import com.example.bjbo.model.UiState

class StoreViewModel : ViewModel() {

    private val repository = WalletStoreRepository()

    private val _storeState = MutableLiveData<UiState<StoreInfo?>>(UiState.Idle)
    val storeState: LiveData<UiState<StoreInfo?>> = _storeState

    private val _registerState = MutableLiveData<UiState<StoreInfo>>(UiState.Idle)
    val registerState: LiveData<UiState<StoreInfo>> = _registerState

    fun fetchStoreProfile() {
        _storeState.value = UiState.Loading
        repository.getMyStore { result ->
            result.fold(
                onSuccess = { _storeState.value = UiState.Success(it) },
                onFailure = { _storeState.value = UiState.Error(it.message ?: "Gagal memuat toko") }
            )
        }
    }

    fun registerStore(request: StoreRegisterRequest) {
        _registerState.value = UiState.Loading
        repository.registerStore(request) { result ->
            result.fold(
                onSuccess = { _registerState.value = UiState.Success(it) },
                onFailure = { _registerState.value = UiState.Error(it.message ?: "Gagal mendaftarkan toko") }
            )
        }
    }
}
