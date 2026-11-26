# Panduan Keterampilan Teknis & Rekayasa Perangkat Lunak (skills.md): BJBO Android Mobile App

Dokumen ini merangkum seluruh keterampilan teknis (*technical skills*), pola arsitektur Android, standar rekayasa kode Kotlin, integrasi jaringan Retrofit, pemetaan OSMDroid / Google Maps, pemrosesan pembayaran Midtrans Mobile SDK, dan konvensi pengembangan aplikasi mobile **BJBO**.

---

## 1. Stack Teknologi & Kompetensi Inti Mobile

Aplikasi mobile BJBO dibangun menggunakan ekosistem Android Native berbasis **Kotlin** dengan spesifikasi:

```text
+-------------------------------------------------------------+
|                      BJBO Mobile Tech Stack                 |
+-------------------------+-----------------------------------+
| Bahasa Pemrograman      | Kotlin (JVM Target 17, Java 21)   |
| SDK Target & Kompatibel | Min 26, Target 34, Compile 35     |
| Build System            | Gradle Kotlin DSL (build.gradle)  |
| UI Binding              | ViewBinding (tanpa DataBinding)   |
| Tipografi               | Plus Jakarta Sans (res/font/)     |
| Asynchronous Execution  | Kotlinx Coroutines & Retrofit     |
| HTTP Client & Network   | Retrofit 2.9.0, Gson, OkHttp3     |
| Pemetaan Digital        | OSMDroid & Google Play Services   |
| Pencarian Lokasi        | OpenStreetMap Nominatim API       |
| Payment Gateway         | Midtrans Mobile UIKit 2.3.0       |
| Manajemen Media/Gambar  | Glide 4.15.1 & Picasso 2.8        |
| Penyimpanan Lokal       | SharedPreferences (AndroidX KTX)  |
| Pengujian Otomatis      | JUnit 4, AndroidX Test, Espresso  |
+-------------------------+-----------------------------------+
```

---

## 2. Pola Arsitektur & Manajemen Tampilan

### 2.1 ViewBinding & DataBinding
1. **Penghapusan `findViewById`**:
   Seluruh aktivitas dan fragmen menggunakan ViewBinding untuk menghasilkan kelas binding bertipe aman (*type-safe*), mencegah error `NullPointerException`, dan meningkatkan kecepatan runtime.
2. **Pola Penggunaan di Activity**:
   ```kotlin
   private lateinit var binding: ActivityBerandaBinding

   override fun onCreate(savedInstanceState: Bundle?) {
       super.onCreate(savedInstanceState)
       binding = ActivityBerandaBinding.inflate(layoutInflater)
       setContentView(binding.root)
   }
   ```
3. **Pola Penggunaan di Fragment (Pencegahan Kebocoran Memori)**:
   ```kotlin
   private var _binding: FragmentPostinganListBinding? = null
   private val binding get() = _binding!!

   override fun onCreateView(
       inflater: LayoutInflater, container: ViewGroup?,
       savedInstanceState: Bundle?
   ): View {
       _binding = FragmentPostinganListBinding.inflate(inflater, container, false)
       return binding.root
   }

   override fun onDestroyView() {
       super.onDestroyView()
       _binding = null // Mencegah memory leak saat view dihancurkan
   }
   ```

### 2.2 Struktur Paket Kode Sumber MVVM (`com.example.bjbo`)
Aplikasi disusun menggunakan arsitektur **MVVM (Model - View - ViewModel)** dengan pemisahan layer yang tegas:
- `MainApplication.kt`: Kelas `Application` utama yang terdaftar di `AndroidManifest.xml` untuk menghidrasi `ApiClient.authToken` dari `SharedPreferencesHelper` dan menginisialisasi SDK Midtrans.
- `data/`:
  - `data/local/`: Penyimpanan lokal (`SharedPreferencesHelper` berbasis AndroidX KTX, `BarangDBHelper`).
  - `data/remote/`: Klien HTTP Retrofit (`ApiClient`, `ApiClientNominatim`), antarmuka endpoint (`ApiService`, `NominatimApi`), interceptor Bearer Token, dan timeout 30 detik.
  - `data/repository/`: Layer Repository sebagai sumber kebenaran tunggal (`AuthRepository`, `ProductRepository`, `CartOrderRepository`, `WalletStoreRepository`).
- `model/`: Data classes POJO terstruktur (`Postingan`, `User`, `Ulasan`, `Order`, `Laporan`, `CartItem`, `WalletModels`, `PromoModels`, `OrderTrackingModels`, `NotificationModels`, `StoreModels`, `OtpModels`) serta `UiState<T>`.
- `viewmodel/`: State holder MVVM berbasis `ViewModel` + `LiveData` (`AuthViewModel`, `HomeViewModel`, `CartViewModel`, `WalletViewModel`, `OrderTrackingViewModel`, `StoreViewModel`, `NotificationViewModel`).
- `ui/`: Layer presentasi (Activity, Fragment, Adapter, Component) yang dikelompokkan berdasarkan fitur:
  - `ui/auth/`: `LoginActivity`, `RegisterActivity`, `LogoutActivity`
  - `ui/home/`: `BerandaActivity`, `ExploreActivity`, `FavoriteActivity`, `AdActivity`
  - `ui/product/`: `DetailPostinganActivity`, `JualActivity`, `PilihLokasiActivity`, `UlasanActivity`, `LaporanActivity`
  - `ui/cart/`: `CartActivity`, `PembayaranActivity`, `KonfirmasiActivity`
  - `ui/order/`: `OrderListActivity`, `InvoiceTrackingActivity`
  - `ui/chat/`: `ChatActivity`
  - `ui/wallet/`: `WalletActivity`
  - `ui/store/`: `BukaTokoActivity`
  - `ui/notification/`: `NotificationActivity`
  - `ui/profile/`: `ProfileActivity`, `AccountActivity`, `EditProfileActivity`
  - `ui/fragment/`: `PostinganListFragment`, `ExplorePostinganFragment`, `UlasanListFragment`, `BarangListFragment`
  - `ui/adapter/`: Seluruh `RecyclerView.Adapter` (`PostinganAdapter`, `ExplorePostinganAdapter`, `CartAdapter`, `WalletTransactionAdapter`, `NotificationAdapter`, `UlasanAdapter`, dll.)
  - `ui/component/`: Dialog kustom (`PopupMessage`, `PopupSplashScreen`)
- `util/`: Utilitas terpusat (`FormatUtils.formatRupiah`) menggunakan `Locale.Builder` agar konsisten di seluruh layar.

---

## 3. Komunikasi Jaringan & Operasi Asinkron (Retrofit & Coroutines)

### 3.1 Singleton HTTP Client (`ApiClient`)
Konfigurasi Retrofit dipusatkan menggunakan pola Singleton dengan interceptor Bearer Token, timeout 30 detik, dan pencatatan (*logging interceptor*):

```kotlin
object ApiClient {
    const val BASE_URL = "http://10.0.2.2:8000/api/"

    @Volatile
    var authToken: String? = null

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(ApiService::class.java)
    }
}
```

### 3.2 Eksekusi Asinkron (Kotlin Coroutines)
Seluruh operasi I/O dan kueri jaringan dijalankan di luar thread utama (*Main Thread*) menggunakan Coroutine Dispatcher IO untuk memastikan antarmuka pengguna tetap mulus tanpa *freeze*:

```kotlin
lifecycleScope.launch(Dispatchers.IO) {
    try {
        val response = ApiClient.instance.getAllPostingan().execute()
        withContext(Dispatchers.Main) {
            if (response.isSuccessful) {
                adapter.submitList(response.body()?.data)
            } else {
                showToast("Gagal memuat data produk.")
            }
        }
    } catch (e: Exception) {
        withContext(Dispatchers.Main) {
            showToast("Koneksi bermasalah: ${e.localizedMessage}")
        }
    }
}
```

### 3.3 Unggah Berkas Gambar (Multipart Form Data)
Pengunggahan foto produk dari kamera/galeri memanfaatkan format `MultipartBody.Part`:

```kotlin
val file = File(imagePath)
val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
val bodyImage = MultipartBody.Part.createFormData("image", file.name, requestFile)

val namePart = name.toRequestBody("text/plain".toMediaTypeOrNull())
val pricePart = price.toString().toRequestBody("text/plain".toMediaTypeOrNull())
```

---

## 4. Integrasi Pemetaan Digital & Pencarian Lokasi

### 4.1 Render Peta (OSMDroid & Google Maps)
1. **OSMDroid (OpenStreetMap)**:
   - Digunakan sebagai peta open-source ringan tanpa ketergantungan API key berbayar.
   - Konfigurasi cache direktori lokal melalui `Configuration.getInstance().load()`.
2. **Penentuan Titik Lokasi**:
   - Pemanfaatan `GeoPoint(latitude, longitude)` untuk menempatkan pin marker posisi barang jualan.

### 4.2 Pencarian Geocoding Nominatim
Integrasi pencarian alamat desa atau kecamatan di Kabupaten Bengkalis menggunakan antarmuka `NominatimApi`:
```kotlin
@GET("search")
fun searchLocations(
    @Query("q") query: String,
    @Query("format") format: String = "json",
    @Query("limit") limit: Int = 5
): Call<List<NominatimResponse>>
```

---

## 5. Pemrosesan Gambar & Caching (Glide & Picasso)

Untuk meminimalkan penggunaan kuota internet dan menjaga konsumsi RAM tetap rendah:
1. **Pemuatan Gambar dengan Glide**:
   ```kotlin
   Glide.with(context)
       .load(imageUrl)
       .placeholder(R.drawable.placeholder_image)
       .error(R.drawable.error_image)
       .diskCacheStrategy(DiskCacheStrategy.ALL)
       .centerCrop()
       .into(binding.ivProduct)
   ```
2. **Daur Ulang Tampilan (RecyclerView)**:
   - Menggunakan ViewHolder yang efisien dengan pembersihan referensi gambar saat item dilepaskan (*unbind/recycled*).

---

## 6. Integrasi Pembayaran Digital (Midtrans Mobile SDK)

1. **Alur Transaksi Mobile**:
   - Pengguna memilih barang dan mengonfirmasi pesanan.
   - Aplikasi memanggil endpoint backend `POST /orders` untuk menghasilkan transaksi dan memperoleh `snap_token`.
2. **Membuka Antarmuka Pembayaran Midtrans UIKit**:
   ```kotlin
   MidtransSDK.getInstance().startPaymentUiFlow(
       this@PembayaranActivity,
       snapToken
   )
   ```
3. **Penerimaan Umpan Balik Status Transaksi**:
   - Menangani callback status transaksi (`STATUS_SUCCESS`, `STATUS_PENDING`, `STATUS_FAILED`) dan memperbarui riwayat transaksi lokal.

---

## 7. Keamanan Sesi & Penyimpanan Lokal

1. **`SharedPreferencesHelper`**:
   - Digunakan untuk menyimpan informasi identitas sesi login pengguna:
     - `USER_ID`
     - `USER_NAME`
     - `USER_EMAIL`
     - `AUTH_TOKEN`
2. **Pembersihan Sesi**:
   - Saat pengguna logout, seluruh data sesi di SharedPreferences dibersihkan secara instan sebelum mengarahkan ke `LoginActivity`.
3. **Manajemen Izin Runtime (Android 14+)**:
   - Pengecekan izin kamera (`Manifest.permission.CAMERA`) dan penyimpanan secara dinamis sebelum membuka antarmuka pemotretan foto produk.

---

## 8. Standar Kualitas Kode

1. **Hindari Looping Prosedural Jika Dapat Menggunakan Koleksi Fungsional**:
   Manfaatkan fungsi ekstensi koleksi Kotlin seperti `map`, `filter`, `firstOrNull`, `any`, dan `forEach` untuk menjaga keterbacaan kode.
2. **Bebas Tanda Em Dash**:
   Seluruh komentar kode, string pesan pengguna, dan dokumentasi dilarang menggunakan karakter em dash. Gunakan tanda hubung biasa (-) atau titik dua (:).
3. **Pesan Kesalahan Informatif**:
   Setiap interaksi yang gagal wajib menampilkan dialog atau pesan pop-up yang mudah dipahami oleh pengguna tanpa mengekspos rincian teknis crash stack-trace mentah.
