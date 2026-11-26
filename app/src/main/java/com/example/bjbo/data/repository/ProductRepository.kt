package com.example.bjbo.data.repository

import android.content.Context
import com.example.bjbo.data.local.SharedPreferencesHelper
import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.model.ApiResponse
import com.example.bjbo.model.PaginatedData
import com.example.bjbo.model.Postingan
import com.example.bjbo.model.PromoBanner
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ProductRepository {

    fun getApprovedPostingan(
        limit: Int? = null,
        category: String? = null,
        keyword: String? = null,
        page: Int = 1,
        onResult: (Result<List<Postingan>>) -> Unit
    ) {
        val perPage = (limit ?: 40).coerceAtMost(40)
        ApiClient.instance.getV1Products(
            keyword = keyword,
            category = category,
            page = page,
            perPage = perPage
        ).enqueue(object : Callback<ApiResponse<PaginatedData<Postingan>>> {
            override fun onResponse(
                call: Call<ApiResponse<PaginatedData<Postingan>>>,
                response: Response<ApiResponse<PaginatedData<Postingan>>>
            ) {
                val body = response.body()
                if (response.isSuccessful && body != null && body.success) {
                    val items = body.data?.data.orEmpty()
                        .take(perPage)
                        .onEach { it.image = ApiClient.getFullImageUrl(it.image) }
                    onResult(Result.success(items))
                } else {
                    onResult(Result.failure(Exception(body?.message ?: "Data tidak ditemukan")))
                }
            }

            override fun onFailure(call: Call<ApiResponse<PaginatedData<Postingan>>>, t: Throwable) {
                onResult(Result.failure(Exception(t.localizedMessage ?: "Gagal memuat data")))
            }
        })
    }

    fun getRecommendedPostingan(onResult: (Result<List<Postingan>>) -> Unit) {
        ApiClient.instance.getRecommendedProducts().enqueue(object : Callback<ApiResponse<List<Postingan>>> {
            override fun onResponse(
                call: Call<ApiResponse<List<Postingan>>>,
                response: Response<ApiResponse<List<Postingan>>>
            ) {
                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    data.forEach { it.image = ApiClient.getFullImageUrl(it.image) }
                    onResult(Result.success(data))
                } else {
                    onResult(Result.success(emptyList()))
                }
            }

            override fun onFailure(call: Call<ApiResponse<List<Postingan>>>, t: Throwable) {
                onResult(Result.success(emptyList()))
            }
        })
    }

    fun getPromoBanners(onResult: (Result<List<PromoBanner>>) -> Unit) {
        ApiClient.instance.getPromoBanners().enqueue(object : Callback<ApiResponse<List<PromoBanner>>> {
            override fun onResponse(
                call: Call<ApiResponse<List<PromoBanner>>>,
                response: Response<ApiResponse<List<PromoBanner>>>
            ) {
                val data = response.body()?.data.orEmpty()
                onResult(Result.success(data))
            }

            override fun onFailure(call: Call<ApiResponse<List<PromoBanner>>>, t: Throwable) {
                onResult(Result.success(emptyList()))
            }
        })
    }

    fun getWishlistOrLocal(
        context: Context,
        onResult: (Result<List<Postingan>>) -> Unit
    ) {
        ApiClient.instance.getWishlist().enqueue(object : Callback<ApiResponse<List<Postingan>>> {
            override fun onResponse(
                call: Call<ApiResponse<List<Postingan>>>,
                response: Response<ApiResponse<List<Postingan>>>
            ) {
                val data = response.body()?.data
                if (response.isSuccessful && data != null) {
                    data.forEach { it.image = ApiClient.getFullImageUrl(it.image) }
                    onResult(Result.success(data))
                } else {
                    loadLocalFilteredFavorites(context, onResult)
                }
            }

            override fun onFailure(call: Call<ApiResponse<List<Postingan>>>, t: Throwable) {
                loadLocalFilteredFavorites(context, onResult)
            }
        })
    }

    private fun loadLocalFilteredFavorites(
        context: Context,
        onResult: (Result<List<Postingan>>) -> Unit
    ) {
        val localIds = SharedPreferencesHelper.getFavoriteIds(context)
        if (localIds.isEmpty()) {
            onResult(Result.success(emptyList()))
            return
        }

        ApiClient.instance.getV1Products(perPage = 40).enqueue(object : Callback<ApiResponse<PaginatedData<Postingan>>> {
            override fun onResponse(
                call: Call<ApiResponse<PaginatedData<Postingan>>>,
                response: Response<ApiResponse<PaginatedData<Postingan>>>
            ) {
                val filtered = response.body()?.data?.data.orEmpty()
                    .filter { localIds.contains(it.id.toString()) }
                    .onEach { it.image = ApiClient.getFullImageUrl(it.image) }
                onResult(Result.success(filtered))
            }

            override fun onFailure(call: Call<ApiResponse<PaginatedData<Postingan>>>, t: Throwable) {
                onResult(Result.failure(Exception(t.localizedMessage ?: "Gagal memuat favorit lokal")))
            }
        })
    }
}
