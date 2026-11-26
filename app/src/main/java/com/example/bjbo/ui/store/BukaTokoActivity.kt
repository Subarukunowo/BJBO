package com.example.bjbo.ui.store

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.bjbo.R
import com.example.bjbo.databinding.ActivityBukaTokoBinding
import com.example.bjbo.model.StoreInfo
import com.example.bjbo.model.StoreRegisterRequest
import com.example.bjbo.model.UiState
import com.example.bjbo.viewmodel.StoreViewModel

class BukaTokoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBukaTokoBinding
    private val viewModel: StoreViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBukaTokoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        setupTypeSelector()
        setupSubmitAction()
        observeViewModel()
        viewModel.fetchStoreProfile()
    }

    private fun setupTypeSelector() {
        binding.rgStoreType.setOnCheckedChangeListener { _, checkedId ->
            binding.tilDocumentNumber.hint = if (checkedId == R.id.rbOfficial) {
                "Nomor NIB / NPWP Perusahaan"
            } else {
                "Nomor KTP (16 Digit)"
            }
        }
    }

    private fun observeViewModel() {
        viewModel.storeState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> binding.progressBar.visibility = View.VISIBLE
                is UiState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    val store = state.data
                    if (store != null) showStoreInfo(store) else showRegistrationForm()
                }
                is UiState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    showRegistrationForm()
                }
                UiState.Idle -> Unit
            }
        }

        viewModel.registerState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.btnSubmitStore.isEnabled = false
                }
                is UiState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSubmitStore.isEnabled = true
                    Toast.makeText(this, "Pendaftaran toko berhasil diajukan!", Toast.LENGTH_LONG).show()
                    showStoreInfo(state.data)
                }
                is UiState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSubmitStore.isEnabled = true
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
                UiState.Idle -> Unit
            }
        }
    }

    private fun showStoreInfo(store: StoreInfo) {
        binding.cardExistingStore.visibility = View.VISIBLE
        binding.layoutRegisterForm.visibility = View.GONE
        binding.tvTitle.text = "Toko Saya"

        binding.tvExistingStoreName.text = store.store_name
        binding.tvExistingStoreType.text = if (store.store_type.equals("official", ignoreCase = true)) {
            "Official Store"
        } else {
            "Toko Perorangan"
        }
        binding.tvExistingStoreStatus.text = if (store.is_verified) "Terverifikasi" else "Menunggu Peninjauan"
        binding.tvExistingStoreAddress.text = "Alamat: ${store.address ?: "-"}"
        binding.tvExistingStorePhone.text = "Telepon: ${store.phone_number ?: "-"}"
        binding.tvExistingStoreDesc.text = "Deskripsi: ${store.description ?: "-"}"
    }

    private fun showRegistrationForm() {
        binding.cardExistingStore.visibility = View.GONE
        binding.layoutRegisterForm.visibility = View.VISIBLE
        binding.tvTitle.text = "Buka Toko BJBO"
    }

    private fun setupSubmitAction() {
        binding.btnSubmitStore.setOnClickListener {
            val storeName = binding.etStoreName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val address = binding.etAddress.text.toString().trim()
            val docNumber = binding.etDocumentNumber.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()

            if (storeName.isEmpty()) {
                binding.tilStoreName.error = "Nama toko wajib diisi"
                return@setOnClickListener
            }
            binding.tilStoreName.error = null

            if (phone.isEmpty()) {
                binding.tilPhone.error = "Nomor WhatsApp wajib diisi"
                return@setOnClickListener
            }
            binding.tilPhone.error = null

            if (email.isEmpty()) {
                binding.tilEmail.error = "Email wajib diisi"
                return@setOnClickListener
            }
            binding.tilEmail.error = null

            if (address.isEmpty()) {
                binding.tilAddress.error = "Alamat wajib diisi"
                return@setOnClickListener
            }
            binding.tilAddress.error = null

            if (docNumber.isEmpty()) {
                binding.tilDocumentNumber.error = "Nomor identitas wajib diisi"
                return@setOnClickListener
            }
            binding.tilDocumentNumber.error = null

            val isOfficial = binding.rbOfficial.isChecked
            val req = StoreRegisterRequest(
                store_name = storeName,
                store_type = if (isOfficial) "official" else "perorangan",
                phone_number = phone,
                email = email,
                address = address,
                description = description.ifEmpty { "Toko resmi di BJBO" },
                ktp_number = if (!isOfficial) docNumber else null,
                nib_number = if (isOfficial) docNumber else null,
                npwp_company = if (isOfficial) docNumber else null
            )
            viewModel.registerStore(req)
        }
    }
}
