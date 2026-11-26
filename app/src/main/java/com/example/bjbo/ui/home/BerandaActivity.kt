package com.example.bjbo.ui.home

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.CountDownTimer
import android.provider.MediaStore
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.bjbo.R
import com.example.bjbo.data.local.SharedPreferencesHelper
import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.databinding.ActivityBerandaBinding
import com.example.bjbo.model.Postingan
import com.example.bjbo.model.PromoBanner
import com.example.bjbo.model.UiState
import com.example.bjbo.ui.adapter.ExplorePostinganAdapter
import com.example.bjbo.ui.adapter.FlashSaleItemAdapter
import com.example.bjbo.ui.adapter.PostinganAdapter
import com.example.bjbo.ui.adapter.PromoBannerAdapter
import com.example.bjbo.ui.auth.LoginActivity
import com.example.bjbo.ui.chat.ChatActivity
import com.example.bjbo.ui.order.OrderListActivity
import com.example.bjbo.ui.product.JualActivity
import com.example.bjbo.ui.profile.ProfileActivity
import com.example.bjbo.viewmodel.HomeViewModel
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Locale

class BerandaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBerandaBinding
    private val viewModel: HomeViewModel by viewModels()

    private val stripSixItems = mutableListOf<Postingan>()
    private val forUserItems = mutableListOf<Postingan>()
    private val catalogItems = mutableListOf<Postingan>()
    private val flashSaleItems = mutableListOf<Postingan>()
    private val bannerItems = mutableListOf<PromoBanner>()

    private lateinit var stripAdapter: PostinganAdapter
    private lateinit var forUserAdapter: ExplorePostinganAdapter
    private lateinit var catalogAdapter: ExplorePostinganAdapter
    private lateinit var flashSaleAdapter: FlashSaleItemAdapter
    private lateinit var bannerAdapter: PromoBannerAdapter

    private var flashTimer: CountDownTimer? = null
    private var currentPage = 1
    private var activeCategory: String? = null
    private var activeKeyword: String? = null

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                showCameraScanActions()
            }
        }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) launchScannerCamera()
            else showCameraScanActions()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBerandaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val userId = SharedPreferencesHelper.getUserId(this)
        if (userId == -1) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val firstName = SharedPreferencesHelper.getUserName(this).substringBefore(" ")
        binding.tvForUserTitle.text = "Untuk $firstName (Sering Dicari)"

        setupRecyclerViews()
        setupListeners()
        observeViewModel()
        startDateMatchedFlashTimer(null)
        viewModel.loadHomeDashboard()
    }

    private fun setupRecyclerViews() {
        bannerAdapter = PromoBannerAdapter(bannerItems) { banner ->
            val msg = banner.code?.let { "Pakai kode $it saat checkout!" } ?: banner.title
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        }
        binding.rvPromoBanners.apply {
            layoutManager = LinearLayoutManager(this@BerandaActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = bannerAdapter
        }

        flashSaleAdapter = FlashSaleItemAdapter(this, flashSaleItems, 25)
        binding.rvFlashSale.apply {
            layoutManager = LinearLayoutManager(this@BerandaActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = flashSaleAdapter
        }

        stripAdapter = PostinganAdapter(this, stripSixItems)
        binding.rvStripSix.apply {
            layoutManager = LinearLayoutManager(this@BerandaActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = stripAdapter
        }

        forUserAdapter = ExplorePostinganAdapter(this, forUserItems)
        binding.rvForUserGrid.apply {
            layoutManager = GridLayoutManager(this@BerandaActivity, 2)
            adapter = forUserAdapter
        }

        catalogAdapter = ExplorePostinganAdapter(this, catalogItems)
        binding.rvCatalogGrid.apply {
            layoutManager = GridLayoutManager(this@BerandaActivity, 2)
            adapter = catalogAdapter
        }
    }

    private fun setupListeners() {
        binding.profileImage.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        binding.ivHeaderChat.setOnClickListener {
            startActivity(Intent(this, ChatActivity::class.java))
        }

        binding.ivSearchCamera.setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                launchScannerCamera()
            } else {
                permissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        binding.tvLihatSemuaStrip.setOnClickListener {
            startActivity(Intent(this, ExploreActivity::class.java))
        }

        binding.searchBar.setOnEditorActionListener { textView, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_UNSPECIFIED) {
                activeKeyword = textView.text.toString().trim().ifEmpty { null }
                currentPage = 1
                viewModel.loadApprovedPostingan(limit = 40, category = activeCategory, keyword = activeKeyword, page = 1)
                true
            } else false
        }

        binding.chipGroupCategory.setOnCheckedStateChangeListener { _, checkedIds ->
            activeCategory = when (checkedIds.firstOrNull()) {
                R.id.chipElektronik -> "Elektronik"
                R.id.chipOtomotif -> "Otomotif"
                R.id.chipPerabot -> "Perabot"
                R.id.chipFashion -> "Fashion"
                R.id.chipHobi -> "Hobi & Olahraga"
                else -> null
            }
            currentPage = 1
            viewModel.loadApprovedPostingan(limit = 40, category = activeCategory, keyword = activeKeyword, page = 1)
        }

        binding.btnLoadMore.setOnClickListener {
            currentPage += 1
            viewModel.loadApprovedPostingan(limit = 40, category = activeCategory, keyword = activeKeyword, page = currentPage)
        }

        binding.swipeRefreshHome.setOnRefreshListener {
            currentPage = 1
            viewModel.loadHomeDashboard(category = activeCategory, keyword = activeKeyword, page = 1)
        }

        binding.bottomNavigation.selectedItemId = R.id.nav_home
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_orders -> {
                    startActivity(Intent(this, OrderListActivity::class.java))
                    true
                }
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun observeViewModel() {
        viewModel.userState.observe(this) { user ->
            val avatarUrl = user?.profile_picture?.let { ApiClient.getFullImageUrl(it) }
            Glide.with(this)
                .load(avatarUrl)
                .placeholder(R.drawable.logo)
                .error(R.drawable.logo)
                .circleCrop()
                .into(binding.profileImage)
        }

        viewModel.bannersState.observe(this) { promos ->
            bannerItems.clear()
            bannerItems.addAll(promos.filter { it.type != "flash_sale" })
            bannerAdapter.notifyDataSetChanged()
            binding.rvPromoBanners.visibility = if (bannerItems.isEmpty()) View.GONE else View.VISIBLE

            val flashPromo = promos.firstOrNull { it.type == "flash_sale" }
            if (flashPromo != null) {
                binding.tvFlashTitle.text = resolveDateBadge(flashPromo.title)
                binding.tvFlashSubtitle.text = flashPromo.description ?: "Diskon kilat komunitas Bengkalis"
                startDateMatchedFlashTimer(flashPromo.end_date)
            }
        }

        viewModel.recommendedState.observe(this) { recs ->
            forUserItems.clear()
            forUserItems.addAll(recs.take(4))
            forUserAdapter.notifyDataSetChanged()
            val hasRecs = forUserItems.isNotEmpty()
            binding.tvForUserTitle.visibility = if (hasRecs) View.VISIBLE else View.GONE
            binding.rvForUserGrid.visibility = if (hasRecs) View.VISIBLE else View.GONE
        }

        viewModel.postinganState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> binding.swipeRefreshHome.isRefreshing = true
                is UiState.Success -> {
                    binding.swipeRefreshHome.isRefreshing = false
                    updateCatalogLists(state.data)
                }
                is UiState.Error -> {
                    binding.swipeRefreshHome.isRefreshing = false
                    Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show()
                }
                UiState.Idle -> Unit
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun updateCatalogLists(items: List<Postingan>) {
        if (currentPage == 1) {
            catalogItems.clear()
            stripSixItems.clear()
            stripSixItems.addAll(items.take(6))
            stripAdapter.notifyDataSetChanged()

            flashSaleItems.clear()
            flashSaleItems.addAll(items.take(6))
            flashSaleAdapter.notifyDataSetChanged()
        }
        catalogItems.addAll(items.take(40))
        catalogAdapter.notifyDataSetChanged()
        binding.btnLoadMore.visibility = if (items.size >= 20) View.VISIBLE else View.GONE
    }

    private fun resolveDateBadge(serverTitle: String?): String {
        val today = LocalDate.now()
        val dateStamp = String.format(Locale.US, "%02d.%02d", today.dayOfMonth, today.monthValue)
        return serverTitle?.takeIf { it.contains(dateStamp) || it.contains("FLASH", ignoreCase = true) }
            ?: "FLASH SALE $dateStamp"
    }

    private fun startDateMatchedFlashTimer(endDateIso: String?) {
        flashTimer?.cancel()
        val millisRemaining = computeRemainingMillis(endDateIso)
        flashTimer = object : CountDownTimer(millisRemaining, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val totalSec = millisUntilFinished / 1000L
                val hrs = totalSec / 3600L
                val mins = (totalSec % 3600L) / 60L
                val secs = totalSec % 60L
                binding.tvTimerHour.text = String.format(Locale.US, "%02d", hrs)
                binding.tvTimerMin.text = String.format(Locale.US, "%02d", mins)
                binding.tvTimerSec.text = String.format(Locale.US, "%02d", secs)
            }

            override fun onFinish() {
                binding.tvTimerHour.text = "00"
                binding.tvTimerMin.text = "00"
                binding.tvTimerSec.text = "00"
            }
        }.start()
    }

    private fun computeRemainingMillis(endDateIso: String?): Long {
        if (!endDateIso.isNullOrBlank()) {
            runCatching {
                val end = Instant.parse(endDateIso)
                val diff = Duration.between(Instant.now(), end).toMillis()
                if (diff > 1000L) return diff
            }
        }
        val now = LocalTime.now(ZoneId.systemDefault())
        val endOfDay = LocalTime.of(23, 59, 59)
        return Duration.between(now, endOfDay).toMillis().coerceAtLeast(3600_000L)
    }

    private fun launchScannerCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        runCatching { cameraLauncher.launch(intent) }
            .onFailure { showCameraScanActions() }
    }

    private fun showCameraScanActions() {
        val quickLabels = arrayOf("Cari Elektronik dari Foto", "Cari Perabot Rumah", "Jual Barang Baru (Foto)")
        AlertDialog.Builder(this)
            .setTitle("Pindai Barang dengan Kamera")
            .setItems(quickLabels) { _, which ->
                when (which) {
                    0 -> applyVisualSearch("TV")
                    1 -> applyVisualSearch("Rak")
                    2 -> startActivity(Intent(this, JualActivity::class.java))
                }
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun applyVisualSearch(keyword: String) {
        binding.searchBar.setText(keyword)
        activeKeyword = keyword
        currentPage = 1
        viewModel.loadApprovedPostingan(limit = 40, category = activeCategory, keyword = keyword, page = 1)
    }

    override fun onDestroy() {
        flashTimer?.cancel()
        super.onDestroy()
    }
}
