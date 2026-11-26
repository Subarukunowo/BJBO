package com.example.bjbo.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.bjbo.data.repository.WalletStoreRepository
import com.example.bjbo.model.BjpayWalletData
import com.example.bjbo.model.RekberWalletData
import com.example.bjbo.model.UiState

class WalletViewModel : ViewModel() {

    private val repository = WalletStoreRepository()

    private val _bjpayState = MutableLiveData<UiState<BjpayWalletData>>(UiState.Idle)
    val bjpayState: LiveData<UiState<BjpayWalletData>> = _bjpayState

    private val _rekberState = MutableLiveData<UiState<RekberWalletData>>(UiState.Idle)
    val rekberState: LiveData<UiState<RekberWalletData>> = _rekberState

    private val _actionMessage = MutableLiveData<String?>()
    val actionMessage: LiveData<String?> = _actionMessage

    fun loadWallets() {
        _bjpayState.value = UiState.Loading
        repository.getBjpayWallet { result ->
            result.fold(
                onSuccess = { _bjpayState.value = UiState.Success(it) },
                onFailure = { _bjpayState.value = UiState.Error(it.message ?: "Gagal memuat BJPay") }
            )
        }

        _rekberState.value = UiState.Loading
        repository.getRekberWallet { result ->
            result.fold(
                onSuccess = { _rekberState.value = UiState.Success(it) },
                onFailure = { _rekberState.value = UiState.Error(it.message ?: "Gagal memuat Rekber") }
            )
        }
    }

    fun topupBjpay(nominal: Long) {
        repository.topupBjpay(nominal) { result ->
            result.fold(
                onSuccess = { msg ->
                    _actionMessage.value = msg
                    loadWallets()
                },
                onFailure = { _actionMessage.value = it.message }
            )
        }
    }

    fun withdrawRekber(amount: Long) {
        repository.withdrawRekber(amount) { result ->
            result.fold(
                onSuccess = { msg ->
                    _actionMessage.value = msg
                    loadWallets()
                },
                onFailure = { _actionMessage.value = it.message }
            )
        }
    }
}
