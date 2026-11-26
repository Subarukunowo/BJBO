package com.example.bjbo.data.repository

import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.model.ApiResponse
import com.example.bjbo.model.CartData
import com.example.bjbo.model.CartItem
import com.example.bjbo.model.InvoiceData
import com.example.bjbo.model.OrderTrackingData
import com.example.bjbo.model.UpdateCartRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CartOrderRepository {

    fun getCart(onResult: (Result<List<CartItem>>) -> Unit) {
        ApiClient.instance.getCart().enqueue(object : Callback<ApiResponse<CartData>> {
            override fun onResponse(call: Call<ApiResponse<CartData>>, response: Response<ApiResponse<CartData>>) {
                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    onResult(Result.success(data.items))
                } else {
                    onResult(Result.success(emptyList()))
                }
            }

            override fun onFailure(call: Call<ApiResponse<CartData>>, t: Throwable) {
                onResult(Result.failure(Exception(t.localizedMessage ?: "Gagal memuat keranjang")))
            }
        })
    }

    fun updateCartQuantity(cartId: Int, quantity: Int, onDone: (Boolean) -> Unit) {
        ApiClient.instance.updateCart(cartId, UpdateCartRequest(quantity))
            .enqueue(object : Callback<ApiResponse<CartItem>> {
                override fun onResponse(call: Call<ApiResponse<CartItem>>, response: Response<ApiResponse<CartItem>>) {
                    onDone(response.isSuccessful)
                }

                override fun onFailure(call: Call<ApiResponse<CartItem>>, t: Throwable) {
                    onDone(false)
                }
            })
    }

    fun deleteCartItem(cartId: Int, onDone: (Boolean) -> Unit) {
        ApiClient.instance.deleteCart(cartId).enqueue(object : Callback<ApiResponse<Any>> {
            override fun onResponse(call: Call<ApiResponse<Any>>, response: Response<ApiResponse<Any>>) {
                onDone(response.isSuccessful)
            }

            override fun onFailure(call: Call<ApiResponse<Any>>, t: Throwable) {
                onDone(false)
            }
        })
    }

    fun getOrderInvoice(orderId: Int, onResult: (Result<InvoiceData>) -> Unit) {
        ApiClient.instance.getOrderInvoice(orderId).enqueue(object : Callback<ApiResponse<InvoiceData>> {
            override fun onResponse(call: Call<ApiResponse<InvoiceData>>, response: Response<ApiResponse<InvoiceData>>) {
                val inv = response.body()?.data
                if (response.isSuccessful && inv != null) {
                    onResult(Result.success(inv))
                } else {
                    onResult(Result.failure(Exception("Invoice belum tersedia")))
                }
            }

            override fun onFailure(call: Call<ApiResponse<InvoiceData>>, t: Throwable) {
                onResult(Result.failure(Exception(t.localizedMessage ?: "Kesalahan jaringan")))
            }
        })
    }

    fun getOrderTracking(orderId: Int, onResult: (Result<OrderTrackingData>) -> Unit) {
        ApiClient.instance.getOrderTracking(orderId).enqueue(object : Callback<ApiResponse<OrderTrackingData>> {
            override fun onResponse(call: Call<ApiResponse<OrderTrackingData>>, response: Response<ApiResponse<OrderTrackingData>>) {
                val track = response.body()?.data
                if (response.isSuccessful && track != null) {
                    onResult(Result.success(track))
                } else {
                    onResult(Result.failure(Exception("Data pelacakan belum tersedia")))
                }
            }

            override fun onFailure(call: Call<ApiResponse<OrderTrackingData>>, t: Throwable) {
                onResult(Result.failure(Exception(t.localizedMessage ?: "Kesalahan jaringan")))
            }
        })
    }

    fun confirmDelivered(orderId: Int, onResult: (Result<String>) -> Unit) {
        ApiClient.instance.deliverOrder(orderId).enqueue(object : Callback<ApiResponse<Any>> {
            override fun onResponse(call: Call<ApiResponse<Any>>, response: Response<ApiResponse<Any>>) {
                if (response.isSuccessful) {
                    onResult(Result.success("Pesanan dikonfirmasi selesai. Dana diteruskan ke penjual."))
                } else {
                    onResult(Result.failure(Exception("Konfirmasi gagal (${response.code()})")))
                }
            }

            override fun onFailure(call: Call<ApiResponse<Any>>, t: Throwable) {
                onResult(Result.failure(Exception(t.localizedMessage ?: "Kesalahan jaringan")))
            }
        })
    }
}
