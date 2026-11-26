package com.example.bjbo.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.bjbo.data.repository.CartOrderRepository
import com.example.bjbo.model.CartItem
import com.example.bjbo.model.UiState

class CartViewModel : ViewModel() {

    private val repository = CartOrderRepository()

    private val _cartState = MutableLiveData<UiState<List<CartItem>>>(UiState.Idle)
    val cartState: LiveData<UiState<List<CartItem>>> = _cartState

    private val _cartItems = MutableLiveData<List<CartItem>>(emptyList())
    val cartItems: LiveData<List<CartItem>> = _cartItems

    fun loadCart() {
        _cartState.value = UiState.Loading
        repository.getCart { result ->
            result.fold(
                onSuccess = { items ->
                    _cartItems.value = items
                    _cartState.value = UiState.Success(items)
                },
                onFailure = { err ->
                    _cartState.value = UiState.Error(err.message ?: "Gagal memuat keranjang")
                }
            )
        }
    }

    fun updateQuantity(item: CartItem, newQty: Int) {
        val current = _cartItems.value.orEmpty().toMutableList()
        val idx = current.indexOfFirst { it.id == item.id }
        if (idx != -1) {
            current[idx].quantity = newQty
            _cartItems.value = current
        }
        repository.updateCartQuantity(item.id, newQty) { /* Synced silently */ }
    }

    fun deleteItem(item: CartItem) {
        val updated = _cartItems.value.orEmpty().filterNot { it.id == item.id }
        _cartItems.value = updated
        repository.deleteCartItem(item.id) { /* Synced silently */ }
    }

    fun calculateTotal(): Long {
        return _cartItems.value.orEmpty().sumOf { (it.postingan?.price ?: 0L) * it.quantity }
    }
}
