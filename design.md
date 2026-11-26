# Panduan Desain & UI/UX (design.md): BJBO Android Mobile App

## 1. Filosofi Desain Mobile

Desain antarmuka **BJBO Android Mobile App** berakar pada prinsip **Material Design 3 (Material Components)** yang disesuaikan untuk kebutuhan penggunaan perangkat bergerak (*mobile ergonomics*):

1. **Jangkauan Satu Tangan (*One-Hand Usability*)**: Menempatkan kontrol navigasi dan aksi utama pada area bawah layar yang mudah dijangkau oleh ibu jari (*thumb zone*).
2. **Keterbacaan & Hierarki Visual**: Memanfaatkan kontras warna yang jelas, tipografi berskala proporsional, serta tata letak berbasis kartu (*card-based layout*) untuk memisahkan informasi produk.
3. **Umpan Balik Taktil & Visual**: Setiap sentuhan tombol, perpindahan layar, dan proses pemuatan data wajib disertai indikator visual yang halus tanpa mengganggu alur pengguna.
4. **Efisiensi Ruang Layar**: Menghindari elemen visual yang berlebihan agar pengguna dapat langsung fokus pada foto produk, harga, dan lokasi barang.

---

## 2. Palet Warna (Color System)

Sistem warna BJBO mengombinasikan warna identitas maritim pesisir Kabupaten Bengkalis dengan warna fungsional:

| Peran Warna | Nilai HEX | Penggunaan di Aplikasi |
| :--- | :--- | :--- |
| **Primary Blue** | `#1E3A8A` | Tombol aksi utama, header dompet, tab aktif, tombol navigasi utama (selaras Web `bjbo-primary`). |
| **Primary Dark / Navy** | `#172554` | Latar timer countdown, gradien banner iklan promo (`bjbo-primary-hover`). |
| **Secondary Terracotta** | `#C2410C` | Aksen promo, kartu Flash Sale harian (`11.11`/`26.11`/`12.12`), badge diskon (`bjbo-accent`). |
| **Accent Emerald** | `#15803D` | Harga produk, status pembayaran berhasil, label lunas (`bjbo-success`). |
| **Warning Amber** | `#B45309` | Status pesanan menunggu konfirmasi, rating bintang (`bjbo-warning`). |
| **Danger Red** | `#B91C1C` | Pesan error, pelaporan barang, pembatalan (`bjbo-danger`). |
| **Background Light** | `#F8F9FA` | Latar belakang layar aktivitas dan fragmen (`bjbo-bg`). |
| **Surface White** | `#FFFFFF` | Latar kartu produk, dialog modal, bottom navigation. |
| **Text Primary** | `#18181B` | Judul produk, teks utama, angka harga. |
| **Text Secondary / Muted** | `#52525B` | Lokasi kecamatan, nama penjual, meta teks. |
| **Border & Divider** | `#E2E6EA` | Garis pemisah komponen, tepi kartu produk 1dp. |

---

## 3. Sistem Tipografi (Typography)

Aplikasi menggunakan keluarga font **Plus Jakarta Sans** yang dibundel secara lokal di `app/src/main/res/font/plus_jakarta_sans.xml` (`regular`, `medium`, `semibold`, `bold`) dan diterapkan secara global melalui `Base.Theme.BJBO` serta gaya `TextAppearance.BJBO.*` di `styles.xml`. Seluruh ukuran teks menggunakan satuan **Scalable Pixels (`sp`)** agar mengikuti preferensi ukuran teks perangkat pengguna:

| Gaya Teks | Ukuran (sp) | Ketebalan (*Weight*) | Contoh Penerapan di XML |
| :--- | :--- | :--- | :--- |
| **Display Header** | 24sp | Bold (`700`) | `TextAppearance.BJBO.Display`, judul selamat datang utama. |
| **Section Title** | 18sp | Semi-Bold (`600`) | `TextAppearance.BJBO.SectionTitle`: "Kategori Produk", "Produk Terbaru". |
| **Product Title** | 14sp - 16sp | Medium / Semi-Bold (`500`/`600`) | `TextAppearance.BJBO.TitleMedium` / `TitleSmall` pada kartu katalog (`tvPostinganName`). |
| **Price Tag** | 15sp | Bold (`700`) | `TextAppearance.BJBO.Price`: nominal harga barang (`tvPostinganPrice`, format `FormatUtils.formatRupiah`). |
| **Body Regular** | 13sp - 14sp | Regular (`400`) | `TextAppearance.BJBO.BodyLarge` / `BodyMedium`: deskripsi produk, teks formulir input. |
| **Caption & Meta** | 11sp - 12sp | Regular (`400`) | `TextAppearance.BJBO.BodySmall`: lokasi kecamatan, waktu upload, nama akun penjual. |

---

## 4. Standar Ukuran & Tata Letak (Metrics & Grid)

1. **Satuan Ukuran**: Seluruh margin, padding, lebar, dan tinggi elemen wajib menggunakan satuan **Density-independent Pixels (`dp`)**.
2. **Ukuran Target Sentuh Minimum (*Touch Target*)**:
   - Seluruh elemen yang dapat diklik (tombol, ikon navigasi, chip filter, checkbox) memiliki area sentuh minimal **48dp x 48dp**.
3. **Grid & Spacing Berbasis 4dp / 8dp**:
   - Spacing mikro: `4dp`, `8dp`
   - Spacing standar: `12dp`, `16dp`
   - Spacing kontainer: `20dp`, `24dp`
4. **Radius Sudut (*Corner Radius*)**:
   - Kartu produk (*CardView*): `12dp` - `16dp`
   - Tombol utama (*MaterialButton*): `8dp` - `12dp`
   - Chip kategori: `16dp` (bentuk kapsul / pill)
   - Bottom Sheet Dialog: `20dp` pada sudut atas

---

## 5. Rancang Bangun Komponen Antarmuka (Component Blueprints)

### 5.1 Bilah Navigasi Bawah (Bottom Navigation View)
- Posisi: Menempel di bagian bawah layar (*fixed bottom*) dengan `labelVisibilityMode="labeled"` agar seluruh label tetap terlihat permanen di bawah ikon.
- Ketinggian kontainer: `64dp`.
- 3 Menu Utama:
  1. **Home**: Ikon rumah (`nav_home` -> `BerandaActivity`).
  2. **Transaksi**: Ikon pesanan (`nav_orders` -> `OrderListActivity`).
  3. **Profil**: Ikon akun (`nav_profile` -> `ProfileActivity`, memuat Saldo BJPay/Rekber, Toko, Favorit, Keranjang, Notifikasi, dan Akun).

### 5.2 Kartu Produk (Product Card - RecyclerView)
- Menggunakan `MaterialCardView` atau `CardView` dengan elevasi halus `2dp` - `4dp`.
- Elemen kartu:
  - **Gambar Produk**: Rasio aspek 1:1 (*square aspect ratio*), menggunakan `ImageView` dengan `scaleType="centerCrop"` dan sudut membulat atas.
  - **Label Status**: Badge kecil di sudut kiri atas untuk status barang baru atau seken.
  - **Nama Barang**: Maksimal 2 baris dengan `android:ellipsize="end"`.
  - **Harga**: Format Rupiah tebal (`Rp XXX.XXX`).
  - **Lokasi & Penjual**: Ikon pin lokasi kecil diikuti nama kecamatan di Bengkalis.

### 5.3 Bilah Pencarian Terpadu (Top Search Bar)
- Input pencarian menggunakan gaya kapsul memanjang (*rounded capsule*).
- Dilengkapi ikon kaca pembesar di sisi kiri dan tombol hapus teks di sisi kanan.
- Terhubung langsung dengan aksi keyboard `android:imeOptions="actionSearch"`.

### 5.4 Formulir Input Data (Jual & Edit Profil)
- Menggunakan `com.google.android.material.textfield.TextInputLayout` dengan mode `app:boxBackgroundMode="outline"`.
- Label mengambang (*floating label*) saat input aktif.
- Menampilkan pesan kesalahan secara inline di bawah input box (*helper/error text*).

### 5.5 Pratinjau Peta Lokasi (MapView)
- Memanfaatkan kontainer `org.osmdroid.views.MapView` atau `com.google.android.gms.maps.MapView`.
- Tinggi pratinjau: `180dp` - `220dp` pada halaman detail produk.
- Menampilkan marker pin lokasi penjual dan kontrol zoom sederhana.

### 5.6 Layar Ekosistem Transaksi & Beranda (v2)
- **Header Beranda Ringkas**: Foto profil bulat pengguna (`profileImage`), bilah pencarian kapsul berisi ikon kamera di dalam bar untuk pindai/cari barang (`ivSearchCamera`), serta ikon chat (`ivHeaderChat`). Saldo dan toko dipindahkan ke halaman `ProfileActivity`.
- **Iklan Promo & Flash Sale Dinamis**: Carousel banner promo di bagian atas disusul kartu **Flash Sale** bernuansa Terracotta (`#C2410C`) dengan countdown timer detik demi detik yang menyesuaikan tanggal aktif kalender.
- **Feed Terstruktur (`1x6` & Grid `20x2`)**: Strip horizontal ringkas `1x6` ("Pilihan Terbaru" dengan *Lihat Semua*), bagian personalisasi *"Untuk Pengguna"*, serta grid 2 kolom berfilter kategori (*Elektronik*, *Otomotif*, *Perabot*, *Fashion*, *Hobi*) hingga 40 item (`20x2`) dilengkapi tombol *"Muat Lebih Banyak"*.
- **Checkout In-App & Pelacakan Peta (`PembayaranActivity`, `OrderListActivity`, `InvoiceTrackingActivity`)**: Pilihan kurir & ongkos kirim, pembayaran Midtrans & QRIS langsung di dalam aplikasi tanpa redirect browser eksternal, struk resmi, dan peta OpenStreetMap (OSMDroid) berisi penanda asal, posisi kurir aktif, serta tujuan.
- **Obrolan Komunitas (`ChatActivity`) & Profil Terpadu (`ProfileActivity`)**: Ruang obrolan pembeli-penjual `/api/v1/chats`, serta halaman profil yang menghimpun kartu saldo BJPay & Rekber, Buka Toko, Favorit (`FavoriteActivity`), Keranjang (`CartActivity`), dan Notifikasi (`NotificationActivity`).

---

## 6. Animasi & Transisi Layar

Untuk menjaga aplikasi terasa responsif dan dinamis, diterapkan animasi transisi standar:

1. **Transisi Antar Aktivitas**:
   - Masuk dan keluar aktivitas menggunakan efek halus `overridePendingTransition(R.anim.fade_in, R.anim.fade_out)` atau slide horizontal.
2. **Efek Sentuhan Tombol**:
   - Menerapkan efek ripple bawaan Material (`?attr/selectableItemBackgroundBorderless`).
3. **Indikator Pemuatan (*Loading State*)**:
   - Pemuatan awal menggunakan placeholder shimmer atau skeleton layout.
   - Pemuatan ulang feed menggunakan `SwipeRefreshLayout` dengan indikator berputar warna Primary Blue.
4. **Pemberitahuan Pop-up**:
   - Notifikasi sukses atau galat ditampilkan menggunakan dialog kustom atau `Snackbar` yang meluncur dari bagian bawah layar.
