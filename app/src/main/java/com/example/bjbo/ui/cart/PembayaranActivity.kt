package com.example.bjbo.ui.cart

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.bjbo.R
import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.databinding.ActivityPembayaranBinding
import com.example.bjbo.model.ApiResponse
import com.example.bjbo.model.CheckoutRequest
import com.example.bjbo.model.Order
import com.example.bjbo.model.PayOrderRequest
import com.example.bjbo.model.ValidatePromoRequest
import com.example.bjbo.model.ValidatePromoResponse
import com.example.bjbo.ui.order.InvoiceTrackingActivity
import com.example.bjbo.util.FormatUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PembayaranActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPembayaranBinding
    private var postinganId: Int = 1
    private var itemPrice: Long = 0L
    private var ongkirCost: Long = 10000L
    private var selectedCourierCode: String = "sedagho"
    private var selectedMetodePembayaran: String = ""
    private var potonganDiskon: Long = 0L
    private var appliedPromoCode: String? = null
    private var potonganBjpay: Long = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPembayaranBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        postinganId = intent.getIntExtra("postingan_id", 1)
        val name = intent.getStringExtra("name") ?: "Produk BJBO"
        itemPrice = intent.getLongExtra("price", 0L)

        binding.tvNamaBarang.text = name
        binding.tvHargaProduk.text = FormatUtils.formatRupiah(itemPrice)
        binding.tvBiayaAplikasi.text = "Gratis (Rp 0)"
        binding.tvBiayaTambahanLabel.text = "Ongkos Kirim (Sedagho)"
        binding.tvBiayaTambahan.text = FormatUtils.formatRupiah(ongkirCost)
        binding.radioBjpay.isChecked = true
        selectedMetodePembayaran = "bjpay"
        potonganBjpay = minOf(5000L, ongkirCost)
        updateTotal()
    }

    private fun updateTotal() {
        val totalPotongan = potonganDiskon + potonganBjpay
        val finalTotal = (itemPrice + ongkirCost - totalPotongan).coerceAtLeast(0L)

        if (totalPotongan > 0L) {
            binding.layoutDiskon.visibility = View.VISIBLE
            binding.tvDiskonLabel.text = when {
                potonganBjpay > 0L && potonganDiskon > 0L -> "Diskon Promo + Ongkir BJPay"
                potonganBjpay > 0L -> "Potongan Ongkir BJPay"
                else -> "Diskon Promo"
            }
            binding.tvDiskonAmount.text = "- ${FormatUtils.formatRupiah(totalPotongan)}"
        } else {
            binding.layoutDiskon.visibility = View.GONE
        }

        binding.tvBiayaTambahan.text = if (ongkirCost > 0L) FormatUtils.formatRupiah(ongkirCost) else "Gratis (Rp 0)"
        binding.tvTotal.text = FormatUtils.formatRupiah(finalTotal)
    }

    private fun setupListeners() {
        binding.radioGroupCourier.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.radioKurirJnt -> {
                    selectedCourierCode = "jnt"
                    ongkirCost = 18000L
                    binding.tvBiayaTambahanLabel.text = "Ongkos Kirim (J&T)"
                }
                R.id.radioKurirJne -> {
                    selectedCourierCode = "jne"
                    ongkirCost = 20000L
                    binding.tvBiayaTambahanLabel.text = "Ongkos Kirim (JNE)"
                }
                R.id.radioKurirPickup -> {
                    selectedCourierCode = "pickup"
                    ongkirCost = 0L
                    binding.tvBiayaTambahanLabel.text = "Ambil Sendiri"
                }
                else -> {
                    selectedCourierCode = "sedagho"
                    ongkirCost = 10000L
                    binding.tvBiayaTambahanLabel.text = "Ongkos Kirim (Sedagho)"
                }
            }
            potonganBjpay = if (selectedMetodePembayaran == "bjpay") minOf(5000L, ongkirCost) else 0L
            updateTotal()
        }

        binding.radioGroupMetodePembayaran.setOnCheckedChangeListener { _, checkedId ->
            selectedMetodePembayaran = when (checkedId) {
                R.id.radioBjpay -> {
                    potonganBjpay = minOf(5000L, ongkirCost)
                    "bjpay"
                }
                R.id.radioCod -> {
                    potonganBjpay = 0L
                    "cod"
                }
                R.id.radioEwallet -> {
                    potonganBjpay = 0L
                    "transfer"
                }
                else -> ""
            }
            updateTotal()
        }

        binding.btnApplyPromo.setOnClickListener {
            val code = binding.etPromoCode.text.toString().trim()
            if (code.isEmpty()) {
                Toast.makeText(this, "Masukkan kode promo terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            validatePromo(code)
        }

        binding.btnBayar.setOnClickListener {
            if (selectedMetodePembayaran.isEmpty()) {
                Toast.makeText(this, "Pilih metode pembayaran terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            submitCheckoutOrder()
        }

        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun validatePromo(code: String) {
        ApiClient.instance.validatePromo(ValidatePromoRequest(code = code, total_price = itemPrice))
            .enqueue(object : Callback<ApiResponse<ValidatePromoResponse>> {
                override fun onResponse(
                    call: Call<ApiResponse<ValidatePromoResponse>>,
                    response: Response<ApiResponse<ValidatePromoResponse>>
                ) {
                    val data = response.body()?.data
                    if (response.isSuccessful && data != null) {
                        appliedPromoCode = data.code
                        potonganDiskon = data.discount_amount
                        updateTotal()
                        Toast.makeText(this@PembayaranActivity, "Promo $code diterapkan!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@PembayaranActivity, response.body()?.message ?: "Kode promo tidak valid", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<ApiResponse<ValidatePromoResponse>>, t: Throwable) {
                    Toast.makeText(this@PembayaranActivity, "Gagal cek promo", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun submitCheckoutOrder() {
        binding.btnBayar.isEnabled = false
        val req = CheckoutRequest(
            postingan_id = postinganId,
            promo_code = appliedPromoCode,
            metode_pembayaran = selectedMetodePembayaran,
            kurir_code = selectedCourierCode
        )

        ApiClient.instance.checkoutV1(req).enqueue(object : Callback<ApiResponse<Order>> {
            override fun onResponse(call: Call<ApiResponse<Order>>, response: Response<ApiResponse<Order>>) {
                binding.btnBayar.isEnabled = true
                val order = response.body()?.data
                if (response.isSuccessful && order != null) {
                    handleOrderCreated(order)
                } else {
                    val msg = response.body()?.message ?: "Checkout gagal (${response.code()})"
                    Toast.makeText(this@PembayaranActivity, msg, Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<ApiResponse<Order>>, t: Throwable) {
                binding.btnBayar.isEnabled = true
                Toast.makeText(this@PembayaranActivity, "Kesalahan jaringan: ${t.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun handleOrderCreated(order: Order) {
        if (selectedMetodePembayaran == "transfer") {
            showInAppMidtransPayment(order)
        } else {
            openOrderTracking(order.id)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun showInAppMidtransPayment(order: Order) {
        val snapToken = order.snap_token.orEmpty()
        val finalPay = FormatUtils.formatRupiah(order.total_harga.toLong())

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 28, 40, 12)
        }

        val info = TextView(this).apply {
            text = "Order #${order.order_number ?: order.id}\nTotal Tagihan: $finalPay\nToken Midtrans: $snapToken\n\nPembayaran diproses langsung di dalam aplikasi BJBO (tanpa membuka browser)."
            textSize = 13f
            setPadding(0, 0, 0, 20)
        }
        container.addView(info)

        if (snapToken.isNotBlank() && !snapToken.startsWith("SIMULASI-")) {
            val snapWebView = WebView(this).apply {
                settings.javaScriptEnabled = true
                webViewClient = WebViewClient()
                loadUrl("https://app.sandbox.midtrans.com/snap/v2/vtweb/$snapToken")
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    720
                )
            }
            container.addView(snapWebView)
        }

        AlertDialog.Builder(this)
            .setTitle("Pembayaran In-App Midtrans")
            .setView(container)
            .setCancelable(false)
            .setPositiveButton("Selesaikan Pembayaran") { _, _ ->
                confirmInAppPayment(order.id)
            }
            .setNegativeButton("Cek Status Pesanan") { _, _ ->
                openOrderTracking(order.id)
            }
            .show()
    }

    private fun confirmInAppPayment(orderId: Int) {
        ApiClient.instance.payOrderV1(orderId, PayOrderRequest(payment_type = "midtrans_inapp"))
            .enqueue(object : Callback<ApiResponse<Order>> {
                override fun onResponse(call: Call<ApiResponse<Order>>, response: Response<ApiResponse<Order>>) {
                    Toast.makeText(this@PembayaranActivity, "Pembayaran berhasil diverifikasi!", Toast.LENGTH_SHORT).show()
                    openOrderTracking(orderId)
                }

                override fun onFailure(call: Call<ApiResponse<Order>>, t: Throwable) {
                    openOrderTracking(orderId)
                }
            })
    }

    private fun openOrderTracking(orderId: Int) {
        val intent = Intent(this, InvoiceTrackingActivity::class.java).apply {
            putExtra("order_id", orderId)
        }
        startActivity(intent)
        finish()
    }
}
