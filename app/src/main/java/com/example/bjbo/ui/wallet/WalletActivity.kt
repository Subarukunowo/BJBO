package com.example.bjbo.ui.wallet

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bjbo.databinding.ActivityWalletBinding
import com.example.bjbo.model.BjpayTransaction
import com.example.bjbo.model.UiState
import com.example.bjbo.ui.adapter.WalletTransactionAdapter
import com.example.bjbo.util.FormatUtils
import com.example.bjbo.viewmodel.WalletViewModel

class WalletActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWalletBinding
    private val transactions = mutableListOf<BjpayTransaction>()
    private lateinit var adapter: WalletTransactionAdapter
    private val viewModel: WalletViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWalletBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        viewModel.loadWallets()
    }

    private fun setupUI() {
        binding.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        adapter = WalletTransactionAdapter(transactions)
        binding.rvTransactions.layoutManager = LinearLayoutManager(this)
        binding.rvTransactions.adapter = adapter

        binding.btnTopupBjpay.setOnClickListener { showTopupDialog() }
        binding.btnWithdrawRekber.setOnClickListener { showWithdrawDialog() }
        binding.btnAddBank.setOnClickListener {
            Toast.makeText(this, "Kelola rekening bank terhubung di web BJBO.", Toast.LENGTH_SHORT).show()
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun observeViewModel() {
        viewModel.bjpayState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    binding.tvSaldoBjpay.text = FormatUtils.formatRupiah(state.data.balance)
                    transactions.clear()
                    transactions.addAll(state.data.transactions.orEmpty())
                    adapter.notifyDataSetChanged()
                    binding.tvEmptyTransactions.visibility =
                        if (transactions.isEmpty()) View.VISIBLE else View.GONE
                }
                is UiState.Error -> binding.tvSaldoBjpay.text = "Rp 0"
                else -> Unit
            }
        }

        viewModel.rekberState.observe(this) { state ->
            when (state) {
                is UiState.Success -> binding.tvSaldoRekber.text = FormatUtils.formatRupiah(state.data.balance)
                is UiState.Error -> binding.tvSaldoRekber.text = "Rp 0"
                else -> Unit
            }
        }

        viewModel.actionMessage.observe(this) { message ->
            message?.let { Toast.makeText(this, it, Toast.LENGTH_SHORT).show() }
        }
    }

    private fun showTopupDialog() {
        val input = EditText(this).apply {
            hint = "Nominal (Minimal Rp 10.000)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setPadding(48, 32, 48, 32)
        }

        AlertDialog.Builder(this)
            .setTitle("Top Up Saldo BJPay")
            .setMessage("Masukkan jumlah saldo yang ingin diisi ulang:")
            .setView(input)
            .setPositiveButton("Top Up") { _, _ ->
                val nominal = input.text.toString().trim().toLongOrNull()
                if (nominal != null && nominal >= 10000L) {
                    viewModel.topupBjpay(nominal)
                } else {
                    Toast.makeText(this, "Minimal top up Rp 10.000", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun showWithdrawDialog() {
        val input = EditText(this).apply {
            hint = "Nominal penarikan (Rp)"
            inputType = InputType.TYPE_CLASS_NUMBER
            setPadding(48, 32, 48, 32)
        }

        AlertDialog.Builder(this)
            .setTitle("Tarik Dana Rekber")
            .setMessage("Estimasi pencairan dana ke rekening Anda adalah 2x24 jam kerja.")
            .setView(input)
            .setPositiveButton("Ajukan") { _, _ ->
                val amount = input.text.toString().trim().toLongOrNull()
                if (amount != null && amount > 0L) {
                    viewModel.withdrawRekber(amount)
                } else {
                    Toast.makeText(this, "Nominal tidak valid", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
