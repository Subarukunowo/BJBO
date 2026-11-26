package com.example.bjbo.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.data.repository.ProductRepository
import com.example.bjbo.model.ApiResponse
import com.example.bjbo.model.Postingan
import com.example.bjbo.model.PromoBanner
import com.example.bjbo.model.UiState
import com.example.bjbo.model.User
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeViewModel : ViewModel() {

    private val repository = ProductRepository()

    private val _postinganState = MutableLiveData<UiState<List<Postingan>>>(UiState.Idle)
    val postinganState: LiveData<UiState<List<Postingan>>> = _postinganState

    private val _recommendedState = MutableLiveData<List<Postingan>>(emptyList())
    val recommendedState: LiveData<List<Postingan>> = _recommendedState

    private val _bannersState = MutableLiveData<List<PromoBanner>>(emptyList())
    val bannersState: LiveData<List<PromoBanner>> = _bannersState

    private val _userState = MutableLiveData<User?>()
    val userState: LiveData<User?> = _userState

    private val _favoritesState = MutableLiveData<UiState<List<Postingan>>>(UiState.Idle)
    val favoritesState: LiveData<UiState<List<Postingan>>> = _favoritesState

    fun loadHomeDashboard(category: String? = null, keyword: String? = null, page: Int = 1) {
        loadApprovedPostingan(limit = 40, category = category, keyword = keyword, page = page)
        repository.getRecommendedPostingan { res -> _recommendedState.postValue(res.getOrDefault(emptyList())) }
        repository.getPromoBanners { res -> _bannersState.postValue(res.getOrDefault(emptyList())) }
        loadUserProfile()
    }

    fun loadApprovedPostingan(
        limit: Int? = 40,
        category: String? = null,
        keyword: String? = null,
        page: Int = 1
    ) {
        _postinganState.value = UiState.Loading
        repository.getApprovedPostingan(limit, category, keyword, page) { result ->
            result.fold(
                onSuccess = { _postinganState.value = UiState.Success(it) },
                onFailure = { _postinganState.value = UiState.Error(it.message ?: "Gagal memuat produk") }
            )
        }
    }

    private fun loadUserProfile() {
        ApiClient.instance.getMyProfile().enqueue(object : Callback<ApiResponse<User>> {
            override fun onResponse(call: Call<ApiResponse<User>>, response: Response<ApiResponse<User>>) {
                _userState.postValue(response.body()?.data)
            }
            override fun onFailure(call: Call<ApiResponse<User>>, t: Throwable) = Unit
        })
    }

    fun loadFavorites(context: Context) {
        _favoritesState.value = UiState.Loading
        repository.getWishlistOrLocal(context) { result ->
            result.fold(
                onSuccess = { _favoritesState.value = UiState.Success(it) },
                onFailure = { _favoritesState.value = UiState.Error(it.message ?: "Gagal memuat favorit") }
            )
        }
    }
}
