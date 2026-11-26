package com.example.bjbo.ui.order

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.bjbo.R
import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.databinding.ActivityInvoiceTrackingBinding
import com.example.bjbo.model.ApiResponse
import com.example.bjbo.model.OrderActionRequest
import com.example.bjbo.model.OrderTrackingData
import com.example.bjbo.model.ShipOrderRequest
import com.example.bjbo.model.UiState
import com.example.bjbo.util.FormatUtils
import com.example.bjbo.viewmodel.OrderTrackingViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class InvoiceTrackingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInvoiceTrackingBinding
    private var orderId: Int = 22
    private var isSellerMode: Boolean = false
    private var currentShippingStatus: String = "diproses"
    private var activeCourierName: String = "Kurir Lokal Sedagho Bengkalis"
    private var activeResi: String = "BKS-8842109"
    private val viewModel: OrderTrackingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Configuration.getInstance().load(
            applicationContext,
            applicationContext.getSharedPreferences("${packageName}_osmdroid", MODE_PRIVATE)
        )
        Configuration.getInstance().userAgentValue = "BJBOSedaghoAndroid/2.1 (+https://github.com/Subarukunowo/BJBO)"

        binding = ActivityInvoiceTrackingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        orderId = intent.getIntExtra("order_id", 22)
        isSellerMode = intent.getBooleanExtra("is_seller", false)

        setupMapDefaults()
        setupUI()
        observeViewModel()
        viewModel.loadOrderDetails(orderId)
    }

    private fun setupMapDefaults() {
        binding.mapTracking.apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(14.5)
            controller.setCenter(GeoPoint(1.4820, 102.1410))
        }
    }

    private fun setupUI() {
        binding.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding.btnConfirmDelivered.setOnClickListener {
            if (isSellerMode) {
                handleSellerAction()
            } else {
                AlertDialog.Builder(this)
                    .setTitle("Konfirmasi Terima Barang")
                    .setMessage("Apakah barang pesanan sudah Anda terima dengan baik? Dana akan otomatis diteruskan ke penjual.")
                    .setPositiveButton("Ya, Selesai") { _, _ ->
                        viewModel.confirmDelivered(orderId)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
        updateActionButtonState()
    }

    private fun handleSellerAction() {
        if (currentShippingStatus == "menunggu_konfirmasi") {
            ApiClient.instance.confirmOrder(orderId, OrderActionRequest(action = "accept"))
                .enqueue(object : Callback<ApiResponse<Any>> {
                    override fun onResponse(call: Call<ApiResponse<Any>>, response: Response<ApiResponse<Any>>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@InvoiceTrackingActivity, "Pesanan diterima! Siap dikirim ke pembeli.", Toast.LENGTH_SHORT).show()
                            currentShippingStatus = "diproses"
                            binding.tvStatusBadge.text = "DIPROSES"
                            updateActionButtonState()
                        } else {
                            Toast.makeText(this@InvoiceTrackingActivity, "Gagal konfirmasi pesanan", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<ApiResponse<Any>>, t: Throwable) {
                        Toast.makeText(this@InvoiceTrackingActivity, "Kesalahan jaringan", Toast.LENGTH_SHORT).show()
                    }
                })
        } else if (currentShippingStatus == "diproses") {
            ApiClient.instance.shipOrder(orderId, ShipOrderRequest(kurir_name = activeCourierName, nomor_resi = activeResi))
                .enqueue(object : Callback<ApiResponse<Any>> {
                    override fun onResponse(call: Call<ApiResponse<Any>>, response: Response<ApiResponse<Any>>) {
                        if (response.isSuccessful) {
                            Toast.makeText(this@InvoiceTrackingActivity, "Pesanan dikirim via $activeCourierName!", Toast.LENGTH_SHORT).show()
                            currentShippingStatus = "dikirim"
                            binding.tvStatusBadge.text = "DIKIRIM"
                            updateActionButtonState()
                        } else {
                            Toast.makeText(this@InvoiceTrackingActivity, "Gagal mengirim pesanan", Toast.LENGTH_SHORT).show()
                        }
                    }

                    override fun onFailure(call: Call<ApiResponse<Any>>, t: Throwable) {
                        Toast.makeText(this@InvoiceTrackingActivity, "Kesalahan jaringan", Toast.LENGTH_SHORT).show()
                    }
                })
        }
    }

    private fun updateActionButtonState() {
        if (!isSellerMode) {
            val done = currentShippingStatus == "sampai_tujuan"
            binding.btnConfirmDelivered.isEnabled = !done
            binding.btnConfirmDelivered.text = if (done) "Pesanan Selesai • Dana Diteruskan" else "Konfirmasi Barang Diterima"
            return
        }

        when (currentShippingStatus) {
            "menunggu_konfirmasi" -> {
                binding.btnConfirmDelivered.isEnabled = true
                binding.btnConfirmDelivered.text = "Penjual: Terima & Proses Pesanan"
            }
            "diproses" -> {
                binding.btnConfirmDelivered.isEnabled = true
                binding.btnConfirmDelivered.text = "Penjual: Kirim Barang & Aktifkan Resi"
            }
            "dikirim" -> {
                binding.btnConfirmDelivered.isEnabled = false
                binding.btnConfirmDelivered.text = "Penjual: Paket Dalam Pengiriman Kurir"
            }
            else -> {
                binding.btnConfirmDelivered.isEnabled = false
                binding.btnConfirmDelivered.text = "Penjual: Selesai • Dana Rekber Cair"
            }
        }
    }

    private fun observeViewModel() {
        viewModel.invoiceState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    val inv = state.data
                    binding.tvInvoiceNumber.text = inv.invoice_number ?: "INV/2026/BJBO"
                    binding.tvInvoiceDate.text = "Diterbitkan: ${inv.created_at ?: "-"}"
                    binding.tvPaymentMethod.text = inv.payment_method ?: "Dompet BJPay"
                    binding.tvStatusBadge.text = (inv.status ?: "DIPROSES").uppercase()
                    binding.tvQrToken.text = "Token Verifikasi: ${inv.verification_token ?: "-"}"
                    binding.tvTotalAmount.text = FormatUtils.formatRupiah(inv.total_amount)
                }
                is UiState.Error -> setDefaultInvoice()
                else -> Unit
            }
        }

        viewModel.trackingState.observe(this) { state ->
            when (state) {
                is UiState.Success -> renderTrackingDetails(state.data)
                is UiState.Error -> renderFallbackTracking()
                else -> Unit
            }
        }

        viewModel.deliverState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    Toast.makeText(this, state.data, Toast.LENGTH_LONG).show()
                    binding.tvStatusBadge.text = "SELESAI"
                    binding.btnConfirmDelivered.isEnabled = false
                    binding.btnConfirmDelivered.text = "Pesanan Selesai"
                }
                is UiState.Error -> Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                else -> Unit
            }
        }
    }

    private fun renderTrackingDetails(data: OrderTrackingData) {
        val kurir = data.kurir_name ?: "Kurir Lokal Bengkalis"
        val resi = data.nomor_resi ?: "BKS-SEDAGHO"
        val checkpoint = data.last_checkpoint ?: "Paket sedang dibawa kurir menuju tujuan."
        activeCourierName = kurir
        activeResi = resi
        currentShippingStatus = data.status ?: currentShippingStatus
        updateActionButtonState()
        binding.tvKurirName.text = kurir
        binding.tvNomorResi.text = resi
        binding.tvLastCheckpoint.text = "Posisi ($kurir): $checkpoint"

        val originPt = GeoPoint(data.origin?.lat ?: 1.4877, data.origin?.lng ?: 102.1334)
        val currPt = GeoPoint(data.current_location?.lat ?: 1.4820, data.current_location?.lng ?: 102.1410)
        val destPt = GeoPoint(data.destination?.lat ?: 1.4725, data.destination?.lng ?: 102.1520)
        drawMapMarkers(originPt, currPt, destPt, kurir, checkpoint)
    }

    private fun renderFallbackTracking() {
        binding.tvKurirName.text = "Kurir Lokal Bengkalis"
        binding.tvNomorResi.text = "BKS-7749201"
        binding.tvLastCheckpoint.text = "Posisi: Hub Bengkalis Kota menuju alamat penerima."
        drawMapMarkers(
            GeoPoint(1.4877, 102.1334),
            GeoPoint(1.4820, 102.1410),
            GeoPoint(1.4725, 102.1520),
            "Kurir Lokal Bengkalis",
            "Menuju alamat penerima"
        )
    }

    private fun drawMapMarkers(
        origin: GeoPoint,
        current: GeoPoint,
        dest: GeoPoint,
        kurirName: String,
        checkpoint: String
    ) {
        binding.mapTracking.overlays.clear()

        val routeLine = Polyline().apply {
            addPoint(origin)
            addPoint(current)
            addPoint(dest)
            outlinePaint.color = ContextCompat.getColor(this@InvoiceTrackingActivity, R.color.primary)
            outlinePaint.strokeWidth = 7f
        }
        binding.mapTracking.overlays.add(routeLine)

        val originMarker = Marker(binding.mapTracking).apply {
            position = origin
            title = "Asal Penjual (Bengkalis)"
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        }
        val courierMarker = Marker(binding.mapTracking).apply {
            position = current
            title = "Kurir: $kurirName"
            snippet = checkpoint
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        }
        val destMarker = Marker(binding.mapTracking).apply {
            position = dest
            title = "Tujuan Pembeli"
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
        }

        binding.mapTracking.overlays.addAll(listOf(originMarker, courierMarker, destMarker))
        binding.mapTracking.controller.setCenter(current)
        courierMarker.showInfoWindow()
        binding.mapTracking.invalidate()
    }

    private fun setDefaultInvoice() {
        binding.tvInvoiceNumber.text = "INV/20261126/BJBO/008291"
        binding.tvInvoiceDate.text = "Diterbitkan: 26 Nov 2026, 15:10 WIB"
        binding.tvPaymentMethod.text = "Dompet BJPay"
        binding.tvStatusBadge.text = "DIKIRIM"
        binding.tvTotalAmount.text = "Rp 290.000"
        binding.tvQrToken.text = "Token: f8e92a...selatbengkalis"
    }

    override fun onResume() {
        super.onResume()
        binding.mapTracking.onResume()
    }

    override fun onPause() {
        binding.mapTracking.onPause()
        super.onPause()
    }
}
