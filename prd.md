# Product Requirements Document (PRD): BJBO Android Mobile App
**Versi:** 1.8.0  
**Status:** Tahap Pengembangan & Integrasi API Mobile  
**Target Platform:** Android Native (Kotlin, Min SDK 26, Target SDK 34, Compile SDK 35)  
**Backend Host:** Laravel 11 Backend API (`/api/v1`)  

---

## 1. Ikhtisar Produk

**BJBO Android Mobile App** adalah aplikasi mobile berbasis Android native (Kotlin) yang dirancang khusus untuk memfasilitasi aktivitas jual beli barang komunitas di wilayah Kabupaten Bengkalis (Bengkalis Kota, Mandau, Duri, Pinggir, Bukit Batu, Siak Kecil, Bandar Laksamana, Rupat, Rupat Utara, Bathin Solapan, Talang Muandau, dan Bantan).

Aplikasi ini beroperasi sebagai klien mobile yang terhubung ke backend API BJBO (`/api/v1`), dengan fokus pada pengalaman pengguna mobile yang responsif, pemanfaatan sensor perangkat (kamera dan GPS/lokasi), peta digital, sistem chat terenkripsi dengan sensor anti-nomor telepon, pembayaran COD & dompet digital BJPay, rekening bersama (Rekber), serta pelacakan pengiriman kurir.

---

## 2. Sasaran & Tujuan Produk

1. **Aksesibilitas Mobile**: Memudahkan warga Kabupaten Bengkalis memasang iklan barang jualan langsung dari ponsel pintar menggunakan kamera bawaan perangkat.
2. **Transaksi Lokasi Akurat**: Membantu pembeli menemukan lokasi barang dan penjual terdekat dengan dukungan peta OpenStreetMap (OSMDroid) dan Google Maps.
3. **Pembayaran Terintegrasi & Dompet Komunitas**: Menyediakan opsi pembayaran fleksibel melalui saldo dompet digital BJPay (dengan diskon ongkir Rp 5.000), Bayar di Tempat (COD), serta transfer QRIS Rekber.
4. **Keamanan Transaksi & Anti-Penipuan**: Menjaga transaksi aman lewat saldo Rekber escrow 2x24 jam kerja, enkripsi pesan obrolan, dan filter otomatis nomor telepon di ruang chat.
5. **Performa Ringan**: Aplikasi berjalan mulus pada perangkat Android modern (SDK 34+) dengan konsumsi memori efisien melalui caching gambar dan proses asinkron.

---

## 3. Persona Pengguna

### 3.1 Pembeli (Buyer)
- **Karakteristik**: Warga lokal yang mencari barang kebutuhan harian, elektronik seken, fashion, perabot, atau hobi di sekitar Bengkalis.
- **Kebutuhan Utama**:
  - Menjelajahi katalog barang dengan filter kategori, pencarian kata kunci, dan tab rekomendasi "For You".
  - Melihat detail kondisi barang, foto asli, dan lokasi penjual di peta.
  - Mengelola keranjang belanja (*cart*) dan daftar barang favorit (*wishlist*).
  - Melakukan checkout pesanan dengan metode transfer QRIS, COD, atau BJPay.
  - Melacak status kurir secara real-time di peta dan mengonfirmasi penerimaan barang.
  - Memberikan ulasan dan rating kepuasan produk bintang 1 sampai 5.

### 3.2 Penjual (Seller)
- **Karakteristik**: Pemilik barang pribadi yang ingin menjual barang preloved atau pelaku UMKM lokal Bengkalis.
- **Kebutuhan Utama**:
  - Mengambil foto produk langsung dari kamera atau galeri ponsel.
  - Mengisi data deskripsi, harga, kategori, dan menentukan lokasi penjualan.
  - Memantau metrik performa toko (produk aktif, terjual, total nilai katalog).
  - Mengelola pesanan masuk: konfirmasi terima/tolak, input nama kurir & resi.
  - Memantau dompet Rekber dan mengajukan pencairan dana ke rekening bank.

### 3.3 Pengawas Komunitas / Pelapor
- **Kebutuhan Utama**:
  - Melaporkan postingan mencurigakan atau pesan obrolan tidak pantas agar ditinjau oleh tim moderasi backend.

---

## 4. Arsitektur Komunikasi API & Standar Respons

### 4.1 Spesifikasi Teknis Jaringan (Network Layer)
- **Library Klien**: Retrofit 2 + OkHttp 3 + Kotlin Coroutines + Moshi / Gson Converter.
- **Base URL API**: `https://api.bjbo.bengkalis.go.id/api/v1` (atau `http://10.0.2.2:8000/api/v1` untuk Android Emulator).
- **Protokol Keamanan**: TLS 1.3, HTTPS, Bearer Token Authentication via `Authorization: Bearer <token>`.
- **Header Standar**:
  ```http
  Accept: application/json
  Content-Type: application/json
  Authorization: Bearer <plain_token>
  ```

### 4.2 Format Respons JSON Seragam
Setiap pemanggilan endpoint API menghasilkan struktur seragam:
```json
{
  "success": true,
  "message": "Pesan deskriptif keberhasilan",
  "data": { ... }
}
```
Untuk penanganan kesalahan (*error response*):
```json
{
  "success": false,
  "message": "Deskripsi kesalahan validasi atau otorisasi",
  "errors": {
    "field_name": ["Pesan detail kesalahan"]
  }
}
```

---

## 5. Matriks Endpoint API Mobile Backend (`/api/v1`)

### 5.1 Modul Autentikasi & Akun (`/auth`)
| Method | Endpoint | Auth | Deskripsi & Payload |
| :--- | :--- | :--- | :--- |
| `POST` | `/auth/register` | Publik | Registrasi akun baru. Body: `{ name, email, password, password_confirmation, phone }`. Mengirimkan OTP 6 digit ke email. |
| `POST` | `/auth/verify-otp` | Publik | Verifikasi OTP 6 digit. Body: `{ email, otp }`. Mengembalikan objek user dan `token` Bearer. |
| `POST` | `/auth/resend-otp` | Publik | Minta kirim ulang OTP. Body: `{ email }`. Menghasilkan `cooldown` detik (60 detik). |
| `POST` | `/auth/login` | Publik | Masuk dengan email & password. Body: `{ email, password }`. Mengembalikan data user dan `token` Bearer. |
| `GET` | `/auth/me` | Bearer | Mengambil profil user aktif, saldo BJPay, saldo Rekber, dan informasi toko. |
| `POST`/`PUT` | `/auth/profile` | Bearer | Ubah profil. Body multipart: `{ name, phone, password?, profile_picture? }`. |
| `POST` | `/auth/logout` | Bearer | Menghapus token akses aktif dari server backend. |

### 5.2 Modul Produk & Etalase Toko (`/products` & `/seller`)
| Method | Endpoint | Auth | Deskripsi & Payload |
| :--- | :--- | :--- | :--- |
| `GET` | `/products` | Publik | Katalog produk publik. Query: `q` (keyword), `category`, `sort` (`termurah`, `termahal`, `terbaru`), `per_page`. |
| `GET` | `/products/categories` | Publik | Daftar kategori barang beserta jumlah item aktif. |
| `GET` | `/products/{id}` | Publik | Detail produk lengkap, foto, ulasan, spesifikasi, dan produk terkait. |
| `GET` | `/products/{id}/reviews`| Publik | Daftar ulasan dan rating bintang pembeli untuk produk ini. |
| `GET` | `/products/recommendations` | Bearer | Algoritma rekomendasi personalisasi "For You" berbasis minat pengguna. |
| `POST` | `/products` | Bearer | Pasang iklan barang jualan baru. Body multipart: `{ name, price, category, description, lokasi, kondisi, tipe_penawaran, image }`. |
| `POST`/`PUT`| `/products/{id}` | Bearer | Ubah data barang jualan milik penjual yang sedang login. |
| `DELETE` | `/products/{id}` | Bearer | Hapus produk dari etalase. |
| `POST` | `/products/{id}/toggle-sold` | Bearer | Ubah status barang cepat: Tersedia atau Sudah Terjual. |
| `GET` | `/seller/metrics` | Bearer | Ringkasan metrik toko (total produk, aktif, diblokir, terjual, nilai katalog). |
| `GET` | `/seller/products` | Bearer | Daftar seluruh produk yang diunggah oleh penjual yang bersangkutan. |

### 5.3 Modul Keranjang Belanja (`/cart`) & Wishlist (`/wishlist`)
| Method | Endpoint | Auth | Deskripsi & Payload |
| :--- | :--- | :--- | :--- |
| `GET` | `/cart` | Bearer | Ambil seluruh barang di keranjang belanja, kuantitas, subtotal, dan total belanja. |
| `POST` | `/cart` | Bearer | Masukkan barang ke keranjang. Body: `{ postingan_id, quantity }`. |
| `PUT` | `/cart/{id}` | Bearer | Ubah jumlah kuantitas barang tertentu di keranjang. Body: `{ quantity }`. |
| `DELETE` | `/cart/{id}` | Bearer | Hapus item dari keranjang belanja. |
| `GET` | `/wishlist` | Bearer | Ambil daftar produk yang disimpan di wishlist pengguna. |
| `POST` | `/wishlist/toggle` | Bearer | Tambah atau hapus produk dari wishlist. Body: `{ postingan_id }`. |

### 5.4 Modul Transaksi & Pesanan (`/orders`)
| Method | Endpoint | Auth | Deskripsi & Payload |
| :--- | :--- | :--- | :--- |
| `GET` | `/shipping/couriers` | Publik | Daftar opsi kurir pengiriman (`sedagho`, `jnt`, `jne`, `pickup`) beserta tarif ongkir dan estimasi waktu. |
| `POST` | `/orders/checkout` | Bearer | Checkout pesanan. Body: `{ postingan_id, catatan?, promo_code?, metode_pembayaran, kurir_code? }`. |
| `POST` | `/orders/{id}/pay` | Bearer | Konfirmasi pembayaran Midtrans In-App / QRIS untuk menandai pesanan lunas dan membuat struk resmi. |
| `GET` | `/orders` | Bearer | Riwayat transaksi belanja. Query: `role=buyer` (pembelian) atau `role=seller` (penjualan). |
| `GET` | `/orders/{id}` | Bearer | Detail lengkap rincian status pesanan, kurir, dan pembayaran. |
| `GET` | `/orders/{id}/tracking` | Bearer | Data pelacakan pengiriman kurir: nama ekspedisi, nomor resi, koordinat origin, destination, dan current kurir untuk peta OSM. |
| `POST` | `/orders/{id}/confirm` | Bearer | Penjual merespons pesanan. Body: `{ action: "accept" / "reject", alasan_penolakan? }`. |
| `POST` | `/orders/{id}/ship` | Bearer | Penjual menginput resi kirim. Body: `{ kurir_name, nomor_resi }`. |
| `POST` | `/orders/{id}/deliver` | Bearer | Pembeli menyatakan barang telah sampai dan diterima dengan baik. Memicu pelepasan dana otomatis ke saldo Rekber penjual. |
| `GET` | `/orders/{id}/invoice` | Bearer | Mengambil data faktur transaksi resmi (nomor faktur, QR code token, rincian biaya). |

### 5.5 Modul Dompet Digital BJPay & Escrow Rekber (`/wallet`)
| Method | Endpoint | Auth | Deskripsi & Payload |
| :--- | :--- | :--- | :--- |
| `GET` | `/wallet/bjpay` | Bearer | Mengambil saldo aktif dompet BJPay dan 20 riwayat transaksi terakhir. |
| `POST` | `/wallet/bjpay/topup` | Bearer | Top up instan saldo BJPay. Body: `{ nominal }` (minimal Rp 10.000). |
| `GET` | `/wallet/rekber` | Bearer | Mengambil saldo escrow Rekber penjual, daftar rekening bank, dan histori penarikan. |
| `POST` | `/wallet/rekber/withdraw` | Bearer | Ajukan pencairan dana. Body: `{ amount, bank_account_id? }`. SLA estimasi 2x24 jam kerja. |
| `POST` | `/wallet/rekber/bank-accounts` | Bearer | Tambah rekening bank penampung. Body: `{ bank_name, account_number, account_name }`. |
| `DELETE` | `/wallet/rekber/bank-accounts/{id}` | Bearer | Hapus data rekening bank terdaftar. |

### 5.6 Modul Obrolan & Laporan Chat (`/chats`)
| Method | Endpoint | Auth | Deskripsi & Payload |
| :--- | :--- | :--- | :--- |
| `GET` | `/chats` | Bearer | Daftar kontak obrolan aktif, cuplikan pesan terakhir, dan jumlah pesan belum dibaca. |
| `GET` | `/chats/{otherUserId}` | Bearer | Riwayat percakapan dengan lawan bicara (pesan otomatis terdekripsi AES-256). Query: `postingan_id?`. |
| `POST` | `/chats/send` | Bearer | Kirim pesan chat. Body: `{ receiver_id, postingan_id?, message }`. Dilengkapi filter pencegahan nomor telepon (+62 / 08). |
| `POST` | `/chats/report/{messageId}` | Bearer | Laporkan pesan tidak sopan atau mencurigakan. Body: `{ alasan, keterangan? }`. |

### 5.7 Modul Promo, Toko, Ulasan, & Notifikasi
| Method | Endpoint | Auth | Deskripsi & Payload |
| :--- | :--- | :--- | :--- |
| `GET` | `/promos/banners` | Publik | Banner carousel promosi beranda aktif. |
| `GET` | `/promos/vouchers` | Publik | Daftar kode kupon diskon belanja aktif. |
| `POST` | `/promos/validate` | Bearer | Validasi kupon promo saat checkout. Body: `{ code, total_price }`. |
| `GET` | `/store/my-store` | Bearer | Data profil toko penjual aktif. |
| `POST` | `/store/register` | Bearer | Pendaftaran Toko Perorangan atau Official Store (lampiran KTP / NIB / NPWP). |
| `POST` | `/reviews` | Bearer | Kirim ulasan dan rating produk. Body: `{ postingan_id, rating: 1..5, komentar }`. |
| `GET` | `/notifications` | Bearer | Riwayat notifikasi aplikasi dan jumlah notifikasi belum dibaca. |
| `POST` | `/notifications/{id}/read` | Bearer | Tandai satu notifikasi sebagai dibaca. |
| `POST` | `/notifications/read-all` | Bearer | Tandai seluruh notifikasi sebagai sudah dibaca. |

---

## 6. Alur Fitur Kunci Aplikasi Mobile

### 6.1 Alur Registrasi & Otentikasi OTP
```
[User Form] -> POST /auth/register -> [Server Send 6-digit OTP to Email]
     |
     v
[Verify OTP Screen] -> POST /auth/verify-otp -> [Server Validate & Return Bearer Token]
     |
     v
[Save Token in EncryptedSharedPreferences] -> Navigate to Main Feed Activity
```

### 6.2 Alur Transaksi Belanja & Diskon Ongkir BJPay
1. Pembeli memilih produk dan menekan tombol Beli Langsung atau Checkout via Keranjang.
2. Pada layar Checkout, aplikasi memuat rincian harga dan memilih metode pembayaran:
   - **Saldo BJPay**: Mendapatkan diskon ongkir otomatis sebesar Rp 5.000. Saldo dipotong langsung secara atomik.
   - **Bayar di Tempat (COD)**: Pembeli membayar tunai kepada kurir saat barang tiba.
   - **Transfer QRIS**: Menampilkan kode pembayaran instan.
3. Setelah pesanan dibuat (`POST /orders/checkout`), penjual menerima notifikasi dan mengonfirmasi pesanan (`POST /orders/{id}/confirm`).
4. Penjual mengemas barang, menyerahkan ke kurir, dan mengisi nomor resi (`POST /orders/{id}/ship`).
5. Pembeli melacak pergerakan kurir di peta OSM (`GET /orders/{id}/tracking`).
6. Saat barang sampai, pembeli menekan Konfirmasi Selesai (`POST /orders/{id}/deliver`), dana transaksi otomatis diteruskan ke dompet Rekber penjual.
7. Pembeli memberikan rating bintang 1 sampai 5 dan komentar ulasan (`POST /reviews`).

### 6.3 Alur Obrolan & Sensor Nomor Telepon (Anti-HP)
- Obrolan antar-pengguna difasilitasi melalui endpoint `POST /chats/send`.
- Jika pesan berisi nomor ponsel (format `+62`, `08`, atau deretan angka 10-15 digit), server secara otomatis menyensor isi pesan menjadi *"pesan ini tidak dapat dikirim"*.
- Pesan tersimpan di server dengan enkripsi AES-256 dan hanya dapat dibaca oleh pengirim dan penerima melalui endpoint `GET /chats/{otherUserId}`.

---

## 7. Kebutuhan Non-Fungsional (Non-Functional Requirements)

1. **Kompatibilitas Platform**:
   - Sistem Operasi: Android 8.0+ (API Level 26 minimum agar kompatibel dengan perangkat dan `emulator_ringan`, API Level 34 target, API Level 35 compile SDK).
   - Arsitektur: 64-bit ARM (`arm64-v8a`) dan `x86_64`.
2. **Performa & Konsumsi Sumber Daya**:
   - Seluruh pemanggilan jaringan dan operasi disk wajib berjalan di background thread menggunakan Kotlin Coroutines & Flow.
   - Caching gambar wajib menggunakan Glide / Coil dengan batasan memori cerdas untuk mencegah *Out-Of-Memory* (OOM).
3. **Keamanan & Izin Perangkat**:
   - Token otentikasi Bearer disimpan secara aman menggunakan `EncryptedSharedPreferences` (AndroidX Security Crypto).
   - Permintaan izin runtime dinamis untuk `android.permission.CAMERA` dan `android.permission.INTERNET`.
4. **Ketahanan Jaringan**:
   - Interceptor OkHttp disiapkan untuk menangani *timeout* (30 detik koneksi/baca), otomatis menyertakan header `Authorization: Bearer <token>`, dan menangani status HTTP 401 dengan mekanisme pengalihan ke layar Login.

---

## 8. Batasan Sistem & Ruang Lingkup

- Aplikasi Android BJBO berfokus pada sisi pengguna publik (pembeli dan penjual) di Kabupaten Bengkalis.
- Seluruh fungsi moderasi konten terlarang, verifikasi pendaftaran official store, serta pengelolaan master data administratif dikelola melalui portal web backend.
- Seluruh komunikasi data wajib mengacu secara presisi pada endpoint REST API `/api/v1` yang didokumentasikan dalam dokumen ini.

---

## 9. Panduan Eksekusi & Lingkungan Pengujian Lokal (Local Run & Emulator Guide)

### 9.1 Konfigurasi Lingkungan Runtime
Untuk memastikan proses build dan eksekusi berjalan stabil tanpa kendala kompatibilitas:
* **Java SDK Terpilih**: **Java 21 LTS** (`D:\folder_coding\tools-sdk\java 21`).
  * *Alasan Pemilihan*: Java 21 adalah rilis LTS modern yang didukung penuh oleh Gradle 8.7 dan Android Gradle Plugin (AGP) 8.5.2, memberikan stabilitas maksimal dibanding Java 26 yang masih eksperimental untuk tooling Android.
* **Android SDK Location**: `D:\folder_coding\tools-sdk\android-sdk`
* **Android Virtual Device (AVD)**: `emulator_ringan` (profil AVD ringan hemat memori).

---

### 9.2 Langkah Demi Langkah Menjalankan Aplikasi (Step-by-Step Execution)

#### Langkah 1: Persiapan Variabel Lingkungan (Environment Variables)
Buka terminal PowerShell dan arahkan runtime ke Java 21 serta Android SDK:
```powershell
$env:JAVA_HOME = "D:\folder_coding\tools-sdk\java 21"
$env:ANDROID_HOME = "D:\folder_coding\tools-sdk\android-sdk"
$env:PATH = "$env:JAVA_HOME\bin;$env:ANDROID_HOME\platform-tools;$env:ANDROID_HOME\emulator;$env:PATH"
```

#### Langkah 2: Menyalakan Emulator AVD (`emulator_ringan`)
Jalankan emulator ringan di background atau jendela terpisah:
```powershell
& "D:\folder_coding\tools-sdk\android-sdk\emulator\emulator.exe" -avd emulator_ringan -no-snapshot-load
```

#### Langkah 3: Verifikasi Koneksi Emulator via ADB
Tunggu hingga emulator selesai booting dan pastikan terdeteksi:
```powershell
adb wait-for-device
adb devices
```

#### Langkah 4: Kompilasi dan Build APK Debug
Lakukan build debug APK menggunakan Gradle wrapper:
```powershell
.\gradlew.bat assembleDebug
```

#### Langkah 5: Instalasi APK ke Emulator
Pasang file APK hasil build ke dalam emulator:
```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

#### Langkah 6: Menjalankan Aplikasi BJBO
Luncurkan aktivitas utama aplikasi (`ui.auth.LoginActivity` sebagai launcher entry point) di layar emulator:
```powershell
adb shell am start -n com.example.bjbo/.ui.auth.LoginActivity
```

