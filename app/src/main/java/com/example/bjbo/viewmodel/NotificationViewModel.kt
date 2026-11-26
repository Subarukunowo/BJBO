package com.example.bjbo.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.bjbo.data.repository.WalletStoreRepository
import com.example.bjbo.model.NotificationItem
import com.example.bjbo.model.UiState

class NotificationViewModel : ViewModel() {

    private val repository = WalletStoreRepository()

    private val _notificationsState = MutableLiveData<UiState<List<NotificationItem>>>(UiState.Idle)
    val notificationsState: LiveData<UiState<List<NotificationItem>>> = _notificationsState

    fun loadNotifications() {
        _notificationsState.value = UiState.Loading
        repository.getNotifications { result ->
            result.fold(
                onSuccess = { _notificationsState.value = UiState.Success(it) },
                onFailure = { _notificationsState.value = UiState.Error(it.message ?: "Gagal memuat notifikasi") }
            )
        }
    }

    fun markRead(item: NotificationItem) {
        item.is_read = true
        repository.markNotificationRead(item.id)
    }

    fun markAllRead() {
        val current = (_notificationsState.value as? UiState.Success)?.data.orEmpty()
        current.forEach { it.is_read = true }
    }
}
