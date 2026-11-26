package com.example.bjbo.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.bjbo.data.repository.CartOrderRepository
import com.example.bjbo.model.InvoiceData
import com.example.bjbo.model.OrderTrackingData
import com.example.bjbo.model.UiState

class OrderTrackingViewModel : ViewModel() {

    private val repository = CartOrderRepository()

    private val _invoiceState = MutableLiveData<UiState<InvoiceData>>(UiState.Idle)
    val invoiceState: LiveData<UiState<InvoiceData>> = _invoiceState

    private val _trackingState = MutableLiveData<UiState<OrderTrackingData>>(UiState.Idle)
    val trackingState: LiveData<UiState<OrderTrackingData>> = _trackingState

    private val _deliverState = MutableLiveData<UiState<String>>(UiState.Idle)
    val deliverState: LiveData<UiState<String>> = _deliverState

    fun loadOrderDetails(orderId: Int) {
        _invoiceState.value = UiState.Loading
        repository.getOrderInvoice(orderId) { result ->
            result.fold(
                onSuccess = { _invoiceState.value = UiState.Success(it) },
                onFailure = { _invoiceState.value = UiState.Error(it.message ?: "Gagal memuat invoice") }
            )
        }

        _trackingState.value = UiState.Loading
        repository.getOrderTracking(orderId) { result ->
            result.fold(
                onSuccess = { _trackingState.value = UiState.Success(it) },
                onFailure = { _trackingState.value = UiState.Error(it.message ?: "Gagal memuat tracking") }
            )
        }
    }

    fun confirmDelivered(orderId: Int) {
        _deliverState.value = UiState.Loading
        repository.confirmDelivered(orderId) { result ->
            result.fold(
                onSuccess = { _deliverState.value = UiState.Success(it) },
                onFailure = { _deliverState.value = UiState.Error(it.message ?: "Konfirmasi gagal") }
            )
        }
    }
}
