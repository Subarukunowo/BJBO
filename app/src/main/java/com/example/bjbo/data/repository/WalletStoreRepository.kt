package com.example.bjbo.data.repository

import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.model.ApiResponse
import com.example.bjbo.model.BjpayWalletData
import com.example.bjbo.model.NotificationItem
import com.example.bjbo.model.NotificationListData
import com.example.bjbo.model.PencairanRekber
import com.example.bjbo.model.RekberWalletData
import com.example.bjbo.model.StoreInfo
import com.example.bjbo.model.StoreRegisterRequest
import com.example.bjbo.model.TopupRequest
import com.example.bjbo.model.WithdrawRequest
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class WalletStoreRepository {

    fun getBjpayWallet(onResult: (Result<BjpayWalletData>) -> Unit) {
        ApiClient.instance.getBjpayWallet().enqueue(object : Callback<ApiResponse<BjpayWalletData>> {
            override fun onResponse(call: Call<ApiResponse<BjpayWalletData>>, response: Response<ApiResponse<BjpayWalletData>>) {
                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    onResult(Result.success(data))
                } else {
                    onResult(Result.failure(Exception("Gagal memuat dompet BJPay")))
                }
            }

            override fun onFailure(call: Call<ApiResponse<BjpayWalletData>>, t: Throwable) {
                onResult(Result.failure(Exception(t.localizedMessage ?: "Kesalahan jaringan")))
            }
        })
    }

    fun getRekberWallet(onResult: (Result<RekberWalletData>) -> Unit) {
        ApiClient.instance.getRekberWallet().enqueue(object : Callback<ApiResponse<RekberWalletData>> {
            override fun onResponse(call: Call<ApiResponse<RekberWalletData>>, response: Response<ApiResponse<RekberWalletData>>) {
                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    onResult(Result.success(data))
                } else {
                    onResult(Result.failure(Exception("Gagal memuat saldo Rekber")))
                }
            }

            override fun onFailure(call: Call<ApiResponse<RekberWalletData>>, t: Throwable) {
                onResult(Result.failure(Exception(t.localizedMessage ?: "Kesalahan jaringan")))
            }
        })
    }

    fun topupBjpay(nominal: Long, onResult: (Result<String>) -> Unit) {
        ApiClient.instance.topupBjpay(TopupRequest(nominal)).enqueue(object : Callback<ApiResponse<BjpayWalletData>> {
            override fun onResponse(call: Call<ApiResponse<BjpayWalletData>>, response: Response<ApiResponse<BjpayWalletData>>) {
                if (response.isSuccessful) {
                    onResult(Result.success("Top-up BJPay berhasil!"))
                } else {
                    onResult(Result.failure(Exception("Gagal top-up BJPay")))
                }
            }

            override fun onFailure(call: Call<ApiResponse<BjpayWalletData>>, t: Throwable) {
                onResult(Result.failure(Exception(t.localizedMessage ?: "Kesalahan jaringan")))
            }
        })
    }

    fun withdrawRekber(amount: Long, onResult: (Result<String>) -> Unit) {
        ApiClient.instance.withdrawRekber(WithdrawRequest(amount)).enqueue(object : Callback<ApiResponse<PencairanRekber>> {
            override fun onResponse(call: Call<ApiResponse<PencairanRekber>>, response: Response<ApiResponse<PencairanRekber>>) {
                if (response.isSuccessful) {
                    onResult(Result.success("Pengajuan pencairan Rekber diterima (SLA 2x24 jam)."))
                } else {
                    onResult(Result.failure(Exception("Gagal mengajukan pencairan")))
                }
            }

            override fun onFailure(call: Call<ApiResponse<PencairanRekber>>, t: Throwable) {
                onResult(Result.failure(Exception(t.localizedMessage ?: "Kesalahan jaringan")))
            }
        })
    }

    fun getMyStore(onResult: (Result<StoreInfo?>) -> Unit) {
        ApiClient.instance.getMyStore().enqueue(object : Callback<ApiResponse<StoreInfo>> {
            override fun onResponse(call: Call<ApiResponse<StoreInfo>>, response: Response<ApiResponse<StoreInfo>>) {
                if (response.isSuccessful) {
                    onResult(Result.success(response.body()?.data))
                } else {
                    onResult(Result.success(null))
                }
            }

            override fun onFailure(call: Call<ApiResponse<StoreInfo>>, t: Throwable) {
                onResult(Result.success(null))
            }
        })
    }

    fun registerStore(request: StoreRegisterRequest, onResult: (Result<StoreInfo>) -> Unit) {
        ApiClient.instance.registerStore(request).enqueue(object : Callback<ApiResponse<StoreInfo>> {
            override fun onResponse(call: Call<ApiResponse<StoreInfo>>, response: Response<ApiResponse<StoreInfo>>) {
                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    onResult(Result.success(data))
                } else {
                    val errMsg = response.body()?.message ?: "Gagal mendaftarkan toko (${response.code()})"
                    onResult(Result.failure(Exception(errMsg)))
                }
            }

            override fun onFailure(call: Call<ApiResponse<StoreInfo>>, t: Throwable) {
                onResult(Result.failure(Exception(t.localizedMessage ?: "Gagal menghubungi server")))
            }
        })
    }

    fun getNotifications(onResult: (Result<List<NotificationItem>>) -> Unit) {
        ApiClient.instance.getNotifications().enqueue(object : Callback<ApiResponse<NotificationListData>> {
            override fun onResponse(call: Call<ApiResponse<NotificationListData>>, response: Response<ApiResponse<NotificationListData>>) {
                val items = response.body()?.data?.notifications?.data.orEmpty()
                if (response.isSuccessful) {
                    onResult(Result.success(items))
                } else {
                    onResult(Result.success(emptyList()))
                }
            }

            override fun onFailure(call: Call<ApiResponse<NotificationListData>>, t: Throwable) {
                onResult(Result.failure(Exception(t.localizedMessage ?: "Gagal memuat notifikasi")))
            }
        })
    }

    fun markNotificationRead(id: Int) {
        ApiClient.instance.markNotificationRead(id).enqueue(object : Callback<ApiResponse<Any>> {
            override fun onResponse(call: Call<ApiResponse<Any>>, response: Response<ApiResponse<Any>>) = Unit
            override fun onFailure(call: Call<ApiResponse<Any>>, t: Throwable) = Unit
        })
    }
}
