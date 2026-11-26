package com.example.bjbo.ui.profile

import com.example.bjbo.R
import com.example.bjbo.ui.auth.LogoutActivity
import com.example.bjbo.ui.home.ExploreActivity
import com.example.bjbo.ui.home.FavoriteActivity
import com.example.bjbo.ui.notification.NotificationActivity
import com.example.bjbo.ui.order.InvoiceTrackingActivity
import com.example.bjbo.ui.store.BukaTokoActivity
import com.example.bjbo.ui.wallet.WalletActivity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.bjbo.databinding.ActivityProfileBinding

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding

    @Suppress("DEPRECATION")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Tutup aktivitas (Close Icon)
        binding.closeIcon.setOnClickListener {
            finish()
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        loadProfileSummary()

        binding.cardProfileWallet.setOnClickListener {
            startActivity(Intent(this, WalletActivity::class.java))
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        // Akun Saya
        val openAccount = {
            val intent = Intent(this, AccountActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
        binding.ivAkun.setOnClickListener { openAccount() }
        binding.rowAkunSaya.setOnClickListener { openAccount() }

        // Notifikasi
        val openNotification = {
            val intent = Intent(this, NotificationActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
        binding.ivNotifikasi.setOnClickListener { openNotification() }
        binding.rowNotifikasi.setOnClickListener { openNotification() }

        // Produk Disukai (Wishlist)
        val openFavorites = {
            val intent = Intent(this, FavoriteActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
        binding.ivProdukDisukai.setOnClickListener { openFavorites() }
        binding.rowProdukDisukai.setOnClickListener { openFavorites() }

        // Transaksi & Orderan Saya (Daftar Pesanan -> Struk & Pelacakan)
        val openOrders = {
            val intent = Intent(this, com.example.bjbo.ui.order.OrderListActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
        binding.ivTransaksiSaya.setOnClickListener { openOrders() }
        binding.rowTransaksiSaya.setOnClickListener { openOrders() }
        binding.ivOrderanSaya.setOnClickListener { openOrders() }
        binding.rowOrderanSaya.setOnClickListener { openOrders() }

        // Dompet BJPay & Rekber
        binding.rowDompet.setOnClickListener {
            val intent = Intent(this, WalletActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        // Buka Toko / Toko Saya
        binding.rowBukaToko.setOnClickListener {
            val intent = Intent(this, BukaTokoActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        // Produk Dijual
        binding.ivProdukDijual.setOnClickListener {
            val intent = Intent(this, ExploreActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
        binding.rowProdukDijual.setOnClickListener {
            val intent = Intent(this, ExploreActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        // Tombol Settings
        binding.btnSettings.setOnClickListener {
            val intent = Intent(this, AccountActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }

        // Tombol Logout
        binding.btnLogout.setOnClickListener {
            val intent = Intent(this, LogoutActivity::class.java)
            startActivity(intent)
            overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
        }
    }

    private fun loadProfileSummary() {
        val localName = com.example.bjbo.data.local.SharedPreferencesHelper.getUserName(this)
        binding.tvProfileUserName.text = localName

        com.example.bjbo.data.remote.ApiClient.instance.getMyProfile().enqueue(
            object : retrofit2.Callback<com.example.bjbo.model.ApiResponse<com.example.bjbo.model.User>> {
                override fun onResponse(
                    call: retrofit2.Call<com.example.bjbo.model.ApiResponse<com.example.bjbo.model.User>>,
                    response: retrofit2.Response<com.example.bjbo.model.ApiResponse<com.example.bjbo.model.User>>
                ) {
                    val user = response.body()?.data ?: return
                    binding.tvProfileUserName.text = user.name
                    binding.tvProfileUserEmail.text = user.email
                    val avatarUrl = com.example.bjbo.data.remote.ApiClient.getFullImageUrl(user.profile_picture)
                    com.bumptech.glide.Glide.with(this@ProfileActivity)
                        .load(avatarUrl)
                        .placeholder(R.drawable.logo)
                        .error(R.drawable.logo)
                        .circleCrop()
                        .into(binding.logoImage)
                }
                override fun onFailure(
                    call: retrofit2.Call<com.example.bjbo.model.ApiResponse<com.example.bjbo.model.User>>,
                    t: Throwable
                ) = Unit
            }
        )

        com.example.bjbo.data.remote.ApiClient.instance.getBjpayWallet().enqueue(
            object : retrofit2.Callback<com.example.bjbo.model.ApiResponse<com.example.bjbo.model.BjpayWalletData>> {
                override fun onResponse(
                    call: retrofit2.Call<com.example.bjbo.model.ApiResponse<com.example.bjbo.model.BjpayWalletData>>,
                    response: retrofit2.Response<com.example.bjbo.model.ApiResponse<com.example.bjbo.model.BjpayWalletData>>
                ) {
                    val bal = response.body()?.data?.balance ?: 0L
                    binding.tvProfileSaldoBjpay.text = com.example.bjbo.util.FormatUtils.formatRupiah(bal)
                }
                override fun onFailure(
                    call: retrofit2.Call<com.example.bjbo.model.ApiResponse<com.example.bjbo.model.BjpayWalletData>>,
                    t: Throwable
                ) = Unit
            }
        )

        com.example.bjbo.data.remote.ApiClient.instance.getRekberWallet().enqueue(
            object : retrofit2.Callback<com.example.bjbo.model.ApiResponse<com.example.bjbo.model.RekberWalletData>> {
                override fun onResponse(
                    call: retrofit2.Call<com.example.bjbo.model.ApiResponse<com.example.bjbo.model.RekberWalletData>>,
                    response: retrofit2.Response<com.example.bjbo.model.ApiResponse<com.example.bjbo.model.RekberWalletData>>
                ) {
                    val bal = response.body()?.data?.balance ?: 0L
                    binding.tvProfileSaldoRekber.text = com.example.bjbo.util.FormatUtils.formatRupiah(bal)
                }
                override fun onFailure(
                    call: retrofit2.Call<com.example.bjbo.model.ApiResponse<com.example.bjbo.model.RekberWalletData>>,
                    t: Throwable
                ) = Unit
            }
        )
    }
}
