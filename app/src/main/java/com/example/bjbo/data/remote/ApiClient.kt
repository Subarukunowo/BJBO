package com.example.bjbo.data.remote

import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    // Gateway khusus Android Emulator untuk mengakses localhost laptop (port 8000)
    private const val HOST_URL = "http://10.0.2.2:8000/"
    const val BASE_URL = "${HOST_URL}api/"
    private const val IMAGE_URL = "${HOST_URL}images/"
    private const val STORAGE_URL = "${HOST_URL}storage/"
    const val PEMBAYARAN_URL = "${BASE_URL}orders"

    @Volatile
    var authToken: String? = null

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val builder = original.newBuilder()
            .header("Accept", "application/json")
        authToken?.takeIf { it.isNotBlank() }?.let { token ->
            builder.header("Authorization", "Bearer $token")
        }
        chain.proceed(builder.build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val gson = GsonBuilder()
        .setLenient()
        .create()

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    val instance: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    fun getFullImageUrl(imagePath: String?): String {
        if (imagePath.isNullOrBlank()) {
            return "${IMAGE_URL}default_image.jpg"
        }
        val trimmed = imagePath.trim().trimStart('/')
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed
        }
        return when {
            trimmed.startsWith("storage/") -> "$HOST_URL$trimmed"
            trimmed.startsWith("postingan/") -> "$STORAGE_URL$trimmed"
            else -> "$IMAGE_URL$trimmed"
        }
    }
}
