package com.example.bjbo.data.remote


import com.example.bjbo.model.Postingan
import com.example.bjbo.model.ApiResponse
import com.example.bjbo.model.Favorit
import com.example.bjbo.model.FavoritResponse
import com.example.bjbo.model.Laporan
import com.example.bjbo.model.LaporanRequest
import com.example.bjbo.model.LoginData
import com.example.bjbo.model.LoginRequest
import com.example.bjbo.model.LogoutResponse
import com.example.bjbo.model.PaginatedData

import com.example.bjbo.model.NominatimResponse
import com.example.bjbo.model.Order
import com.example.bjbo.model.OrderRequest
import com.example.bjbo.model.ProfileRequest
import com.example.bjbo.model.RegisterRequest
import com.example.bjbo.model.ReviewListData
import com.example.bjbo.model.Ulasan
import com.example.bjbo.model.UlasanRequest
import com.example.bjbo.model.User
import com.example.bjbo.model.UserRespons
import com.example.bjbo.model.AddCartRequest
import com.example.bjbo.model.BankAccount
import com.example.bjbo.model.BankAccountRequest
import com.example.bjbo.model.BjpayWalletData
import com.example.bjbo.model.CartData
import com.example.bjbo.model.CartItem
import com.example.bjbo.model.InvoiceData
import com.example.bjbo.model.NotificationItem
import com.example.bjbo.model.NotificationListData
import com.example.bjbo.model.OrderActionRequest
import com.example.bjbo.model.OrderTrackingData
import com.example.bjbo.model.OtpResendRequest
import com.example.bjbo.model.OtpResponseData
import com.example.bjbo.model.OtpVerifyRequest
import com.example.bjbo.model.PencairanRekber
import com.example.bjbo.model.PromoBanner
import com.example.bjbo.model.PromoVoucher
import com.example.bjbo.model.RekberWalletData
import com.example.bjbo.model.ShipOrderRequest
import com.example.bjbo.model.StoreInfo
import com.example.bjbo.model.StoreRegisterRequest
import com.example.bjbo.model.TopupRequest
import com.example.bjbo.model.UpdateCartRequest
import com.example.bjbo.model.ValidatePromoRequest
import com.example.bjbo.model.ValidatePromoResponse
import com.example.bjbo.model.WithdrawRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    //favorit
    @GET("favorits")
    fun getAllFavorit(): Call<List<Favorit>>

    @GET("favorits/{id}")
    fun getFavoritById(@Path("id") id: Long): Call<Favorit>

    @POST("favorits/")
    fun createFavorit(@Body favorit: Favorit): Call<Favorit>

    @PUT("favorits/{id}")
    fun updateFavorit(@Path("id") id: Long, @Body favorit: Favorit): Call<Favorit>

    @DELETE("favorits/{id}")
    fun deleteFavorit(@Path("id") id: Long): Call<Void>

    @GET("favorits/user/{userId}")
    fun getFavoritsByUserId(
        @Path("userId") userId: Int
    ): Call<ApiResponse<List<Favorit>>>

    @GET("favorits/postingan/{postinganId}")
    fun getFavoritsByPostinganId(
        @Path("postinganId") postinganId: Int
    ): Call<FavoritResponse>


    //order
    @GET("orders/{id}")
    fun getOrderById(
        @Path("id") id: Int
    ): Call<Order>

    @POST("orders")
    fun createOrder(@Body orderRequest: OrderRequest): Call<Order>


    @GET("v1/products")
    fun getV1Products(
        @Query("q") keyword: String? = null,
        @Query("category") category: String? = null,
        @Query("page") page: Int = 1,
        @Query("per_page") perPage: Int = 20
    ): Call<ApiResponse<PaginatedData<Postingan>>>

    @GET("v1/products/recommendations")
    fun getRecommendedProducts(): Call<ApiResponse<List<Postingan>>>

    @GET("v1/auth/me")
    fun getMyProfile(): Call<ApiResponse<User>>

    @GET("v1/shipping/couriers")
    fun getCouriers(): Call<ApiResponse<List<com.example.bjbo.model.CourierOption>>>

    @POST("v1/orders/checkout")
    fun checkoutV1(@Body req: com.example.bjbo.model.CheckoutRequest): Call<ApiResponse<Order>>

    @GET("v1/orders")
    fun getV1Orders(@Query("role") role: String = "buyer"): Call<ApiResponse<List<Order>>>

    @POST("v1/orders/{id}/pay")
    fun payOrderV1(@Path("id") id: Int, @Body req: com.example.bjbo.model.PayOrderRequest): Call<ApiResponse<Order>>

    @GET("v1/chats")
    fun getChatConversations(): Call<ApiResponse<List<com.example.bjbo.model.ChatConversation>>>

    @GET("v1/chats/{otherUserId}")
    fun getChatMessages(@Path("otherUserId") otherUserId: Int): Call<ApiResponse<com.example.bjbo.model.ChatMessagesData>>

    @POST("v1/chats/send")
    fun sendChatMessage(@Body req: com.example.bjbo.model.SendChatRequest): Call<ApiResponse<com.example.bjbo.model.ChatMessage>>

    @POST("v1/auth/login")
    fun loginV1(@Body loginRequest: LoginRequest): Call<ApiResponse<LoginData>>

    @POST("v1/auth/logout")
    fun logoutV1(): Call<ApiResponse<Any>>

    //postingan
    @GET("postingan/search")
    fun searchPostingan(@Query("keyword") keyword: String): Call<List<Postingan>>

    @GET("postingan")
    fun getAllPostingan(): Call<ApiResponse<List<Postingan>>>

    @Multipart
    @POST("postingan")
    fun addPostingan(
        @Part("name") name: RequestBody,
        @Part("price") price: RequestBody,
        @Part("category") category: RequestBody,
        @Part("description") description: RequestBody,
        @Part image: MultipartBody.Part?,
        @Part("lokasi") lokasi: RequestBody,
        @Part("status") status: RequestBody,
        @Part("user_id") userId: RequestBody,
        @Part("username") username: RequestBody
    ): Call<ApiResponse<Postingan>>

    // PUT: Update postingan
    @PUT("postingan/{id}")
    fun updatePostingan(
        @Path("id") id: Int,
        @Body postingan: Postingan
    ): Call<Postingan>

    @GET("postingan/{id}")
    fun getPostinganById(
        @Path("id") id: Int // Parameter ID untuk mencari postingan
    ): Call<ApiResponse<Postingan>>

    @DELETE("postingan/{id}")
    fun deletePostingan(@Path("id") id: Int): Call<Unit>


    //Ulasan

    @GET("ulasans")
    fun getAllUlasans(): Call<ApiResponse<List<Ulasan>>>

    @GET("ulasans/{id}")
    fun getUlasanById(
        @Path("id") ulasanId: Int
    ): Call<ApiResponse<Ulasan>> // Respons akan berisi satu ulasan, bukan daftar

    @POST("ulasans")
    fun addUlasan(@Body ulasanRequest: UlasanRequest): Call<ApiResponse<Any>>

    @DELETE("ulasans/{id}")
    fun deleteUlasan(
        @Path("id") id: Int
    ): Call<ApiResponse<Any>>


    //user
    @POST("pengguna/login")
    fun loginUser(@Body loginRequest: LoginRequest): Call<UserRespons>

    @GET("pengguna/{id}")
    fun getUserById(@Path("id") userId: Int): Call<UserRespons>

    @POST("pengguna")
    fun registerUser(@Body registerRequest: RegisterRequest): Call<User>

    @PUT("pengguna/{id}")
    fun updateUserProfile(
        @Path("id") userId: Int,
        @Body profileRequest: ProfileRequest
    ): Call<UserRespons>


    //laporan
    @GET("laporans") // Mendapatkan semua laporan
    fun getAllLaporans(): Call<List<Laporan>>

    @POST("laporans")
    fun addLaporan(@Body laporan: LaporanRequest): Call<Void>

    @GET("laporans/{id}") // Mendapatkan detail laporan
    fun getLaporan(@Path("id") id: Int): Call<Laporan>

    @GET("v1/products/{postinganId}/reviews")
    fun getUlasansByPostinganId(
        @Path("postinganId") postinganId: Int
    ): Call<ApiResponse<ReviewListData>>

    //lokasi
    @GET("search")
    fun searchLocations(
        @Query("q") query: String,          // Nama lokasi yang dicari
        @Query("format") format: String = "json", // Format hasil JSON
        @Query("limit") limit: Int = 5      // Batas jumlah hasil
    ): Call<List<NominatimResponse>>

    //logout
    @POST("logout")
    fun logoutUser(
        @Header("Authorization") token: String
    ): Call<LogoutResponse>

    // --- FITUR BARU SESUAI WEB BJBO (v1) ---

    // 1. Keranjang Belanja (Cart)
    @GET("v1/cart")
    fun getCart(): Call<ApiResponse<CartData>>

    @POST("v1/cart")
    fun addToCart(@Body req: AddCartRequest): Call<ApiResponse<CartItem>>

    @PUT("v1/cart/{id}")
    fun updateCart(@Path("id") id: Int, @Body req: UpdateCartRequest): Call<ApiResponse<CartItem>>

    @DELETE("v1/cart/{id}")
    fun deleteCart(@Path("id") id: Int): Call<ApiResponse<Any>>

    // 2. Dompet Digital BJPay & Escrow Rekber
    @GET("v1/wallet/bjpay")
    fun getBjpayWallet(): Call<ApiResponse<BjpayWalletData>>

    @POST("v1/wallet/bjpay/topup")
    fun topupBjpay(@Body req: TopupRequest): Call<ApiResponse<BjpayWalletData>>

    @GET("v1/wallet/rekber")
    fun getRekberWallet(): Call<ApiResponse<RekberWalletData>>

    @POST("v1/wallet/rekber/withdraw")
    fun withdrawRekber(@Body req: WithdrawRequest): Call<ApiResponse<PencairanRekber>>

    @POST("v1/wallet/rekber/bank-accounts")
    fun addBankAccount(@Body req: BankAccountRequest): Call<ApiResponse<BankAccount>>

    @DELETE("v1/wallet/rekber/bank-accounts/{id}")
    fun deleteBankAccount(@Path("id") id: Int): Call<ApiResponse<Any>>

    // 3. Wishlist
    @GET("v1/wishlist")
    fun getWishlist(): Call<ApiResponse<List<Postingan>>>

    @POST("v1/wishlist/toggle")
    fun toggleWishlist(@Body req: Map<String, Int>): Call<ApiResponse<Any>>

    // 4. Promo & Diskon Voucher
    @GET("v1/promos/banners")
    fun getPromoBanners(): Call<ApiResponse<List<PromoBanner>>>

    @GET("v1/promos/vouchers")
    fun getPromoVouchers(): Call<ApiResponse<List<PromoVoucher>>>

    @POST("v1/promos/validate")
    fun validatePromo(@Body req: ValidatePromoRequest): Call<ApiResponse<ValidatePromoResponse>>

    // 5. Pelacakan Pesanan & Struk Digital (Invoice)
    @GET("v1/orders/{id}/tracking")
    fun getOrderTracking(@Path("id") id: Int): Call<ApiResponse<OrderTrackingData>>

    @GET("v1/orders/{id}/invoice")
    fun getOrderInvoice(@Path("id") id: Int): Call<ApiResponse<InvoiceData>>

    @POST("v1/orders/{id}/confirm")
    fun confirmOrder(@Path("id") id: Int, @Body req: OrderActionRequest): Call<ApiResponse<Any>>

    @POST("v1/orders/{id}/ship")
    fun shipOrder(@Path("id") id: Int, @Body req: ShipOrderRequest): Call<ApiResponse<Any>>

    @POST("v1/orders/{id}/deliver")
    fun deliverOrder(@Path("id") id: Int): Call<ApiResponse<Any>>

    // 6. Buka Toko
    @GET("v1/store/my-store")
    fun getMyStore(): Call<ApiResponse<StoreInfo>>

    @POST("v1/store/register")
    fun registerStore(@Body req: StoreRegisterRequest): Call<ApiResponse<StoreInfo>>

    // 7. Notifikasi
    @GET("v1/notifications")
    fun getNotifications(): Call<ApiResponse<NotificationListData>>

    @POST("v1/notifications/{id}/read")
    fun markNotificationRead(@Path("id") id: Int): Call<ApiResponse<Any>>

    // 8. OTP Verifikasi
    @POST("v1/auth/verify-otp")
    fun verifyOtp(@Body req: OtpVerifyRequest): Call<ApiResponse<Any>>

    @POST("v1/auth/resend-otp")
    fun resendOtp(@Body req: OtpResendRequest): Call<ApiResponse<OtpResponseData>>
}


