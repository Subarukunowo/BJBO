# BJBO Android App

Aplikasi Android native berbasis **Kotlin** dengan arsitektur **MVVM (Model - View - ViewModel)** untuk komunitas jual beli Kabupaten Bengkalis (**BJBO Sedagho**). Aplikasi ini terintegrasi penuh dengan backend Laravel REST API (`/api/v1`), **Midtrans In-App Payment**, **OpenStreetMap (OSMDroid)** untuk pelacakan kurir & lokasi, serta **Dompet BJPay & Escrow Rekber**.

---

## Tangkapan Layar Aplikasi Mobile

### Beranda Terbaru, Flash Sale, & Profil Terpadu
| Beranda Utama (Header Ringkas, Promo, Flash Sale Timer, `1x6`) | Rekomendasi & Katalog `20x2` | Profil, Saldo BJPay/Rekber & Toko |
| :---: | :---: | :---: |
| ![Beranda BJBO Mobile](docs/screenshots/mobile_v2_beranda_top.png) | ![Katalog dan Rekomendasi](docs/screenshots/mobile_v2_beranda_grid.png) | ![Profil Terpadu](docs/screenshots/mobile_v2_profil.png) |

### Checkout Kurir, Midtrans In-App, & Struk Pelacakan
| Pilih Kurir & Metode Bayar | Pembayaran Midtrans & QRIS In-App | Struk & Peta Tracking Kurir |
| :---: | :---: | :---: |
| ![Checkout & Pilihan Kurir](docs/screenshots/mobile_v2_checkout_courier.png) | ![Midtrans In-App Dialog](docs/screenshots/mobile_v2_midtrans_inapp.png) | ![Struk & Tracking Kurir](docs/screenshots/mobile_v2_tracking_map.png) |

### Fitur Chat, Notifikasi, & Transaksi 2 POV (Pembeli vs Penjual)
| Chat Pembeli ke Penjual | Chat Balasan Penjual ke Pembeli | Notifikasi Pembeli | Notifikasi Penjual |
| :---: | :---: | :---: | :---: |
| ![Chat Pembeli](docs/screenshots/mobile_v2_chat_pembeli.png) | ![Chat Penjual](docs/screenshots/mobile_v2_chat_penjual.png) | ![Notifikasi Pembeli](docs/screenshots/mobile_v2_notifikasi_pembeli.png) | ![Notifikasi Penjual](docs/screenshots/mobile_v2_notifikasi_penjual.png) |

| Transaksi Pembelian (`Pembeli`) | Penjualan Masuk (`Penjual`) | Kontrol Kirim & Resi (`Penjual`) | Detail Produk & Keranjang |
| :---: | :---: | :---: | :---: |
| ![Daftar Transaksi Pembeli](docs/screenshots/mobile_v2_transaksi.png) | ![Penjualan Masuk Penjual](docs/screenshots/mobile_v2_transaksi_penjual.png) | ![Kontrol Penjual](docs/screenshots/mobile_v2_detail_penjual.png) | ![Detail Produk](docs/screenshots/mobile_03_detail_produk.png) |

| Login Akun | Keranjang Belanja | Dompet BJPay & Rekber | Buka Toko BJBO |
| :---: | :---: | :---: | :---: |
| ![Login](docs/screenshots/mobile_01_login.png) | ![Keranjang](docs/screenshots/mobile_04_keranjang.png) | ![Dompet BJPay](docs/screenshots/mobile_05_wallet.png) | ![Buka Toko](docs/screenshots/mobile_09_buka_toko.png) |

---

## Arsitektur Sistem (MVVM)

Aplikasi memisahkan layer UI, manajemen state, repository, dan jaringan secara terstruktur di `com.example.bjbo`:

- `data/local/`: `SharedPreferencesHelper` (sesi user & Bearer token), `BarangDBHelper`
- `data/remote/`: `ApiClient`, `ApiService` (`/api/v1`), `ApiClientNominatim`, `NominatimApi`
- `data/repository/`: `AuthRepository`, `ProductRepository`, `CartOrderRepository`, `WalletStoreRepository`
- `model/`: Model data POJO terstruktur dan `UiState<T>`
- `viewmodel/`: `AuthViewModel`, `HomeViewModel`, `CartViewModel`, `WalletViewModel`, `OrderTrackingViewModel`, `StoreViewModel`, `NotificationViewModel`
- `ui/`: Layar terkelompok per fitur (`auth`, `home`, `product`, `cart`, `order`, `chat`, `wallet`, `store`, `notification`, `profile`, `fragment`, `adapter`, `component`)
- `util/`: `FormatUtils` (format Rupiah konsisten)

```mermaid
graph TD
    subgraph UI Layer
        Activity[Activity / Fragment]
        XML[XML ViewBinding Layouts]
    end

    subgraph State & Repository
        VM[ViewModel & LiveData]
        Repo[Repository Layer]
    end

    subgraph Network & Platform
        Retrofit[Retrofit 2 & OkHttp 3]
        Maps[OSMDroid / Google Maps]
        Payment[Midtrans In-App Checkout]
    end

    Activity <-->|ViewBinding| XML
    Activity -->|Observe UiState| VM
    VM --> Repo
    Repo -->|REST API /api/v1| Retrofit
    Activity -->|Render Peta Tracking| Maps
    Activity -->|Bayar di Aplikasi| Payment
```

---

## Fitur Utama

1. **Beranda Ringkas & Dinamis**:
   - Header profil bulat pengguna, *search bar* dengan tombol kamera pemindai barang di dalamnya, dan pintasan chat.
   - Carousel banner promo di bagian atas serta kartu **Flash Sale** dengan *countdown timer* dinamis sesuai tanggal berjalan.
   - Strip horizontal `1x6` **Pilihan Terbaru**, bagian rekomendasi personal **Untuk Pengguna**, serta katalog grid 2 kolom berfilter kategori dengan tombol **Muat Lebih Banyak**.
2. **Navigasi Bawah 3 Tab Tetap**:
   - **Home** (`BerandaActivity`), **Transaksi** (`OrderListActivity`), dan **Profil** (`ProfileActivity`) dengan label permanen di bawah ikon.
3. **Checkout Kurir & Midtrans In-App**:
   - Pilihan kurir (*Kurir Lokal Sedagho Bengkalis*, *J&T Express*, *JNE Reguler*, dan *COD / Ambil Langsung*) terhitung otomatis ke total ongkir.
   - Pembayaran Midtrans diproses langsung di dalam aplikasi tanpa melempar pengguna ke browser eksternal, lalu diteruskan ke halaman **Struk Resmi & Peta Tracking OSMDroid**.
4. **Profil Terpadu, Dompet, & Buka Toko**:
   - Saldo **BJPay** (diskon ongkir Rp 5.000) dan **Escrow Rekber**, daftar **Favorit / Wishlist**, **Keranjang Belanja**, **Notifikasi**, serta pendaftaran **Toko Perorangan / Official Store** terpusat di menu Profil.

---

## Spesifikasi Teknis

- **Bahasa**: Kotlin (JVM Target 17, Java 21)
- **SDK**: Min SDK 26 (Android 8.0), Target SDK 34, Compile SDK 35
- **Tipografi**: Plus Jakarta Sans (`res/font/plus_jakarta_sans.xml`)
- **Dependensi Utama**:
  - Retrofit 2.9.0, Gson, OkHttp3 Logging Interceptor
  - Kotlinx Coroutines 1.6.4 & AndroidX Lifecycle ViewModel
  - Google Play Services (Maps & Location) & OSMDroid 6.1.14
  - Midtrans UIKit `2.3.0-SANDBOX`
  - Glide 4.15.1 & Picasso 2.8

---

## Cara Menjalankan

1. Klon repositori dan buka proyek di Android Studio.
2. Pastikan backend **BJBOweb** (`/api/v1`) berjalan di port `8000` (akses emulator melalui `http://10.0.2.2:8000/api/`).
3. Jalankan sinkronisasi Gradle (`.\gradlew.bat assembleDebug`).
4. Pilih perangkat fisik atau emulator `emulator_ringan` (API 30+), lalu klik **Run** (`Shift + F10`).
