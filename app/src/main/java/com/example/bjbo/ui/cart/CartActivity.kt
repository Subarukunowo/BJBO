package com.example.bjbo.ui.cart

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bjbo.databinding.ActivityCartBinding
import com.example.bjbo.model.CartItem
import com.example.bjbo.ui.adapter.CartAdapter
import com.example.bjbo.util.FormatUtils
import com.example.bjbo.viewmodel.CartViewModel

class CartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCartBinding
    private val cartItems = mutableListOf<CartItem>()
    private lateinit var adapter: CartAdapter
    private val viewModel: CartViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        viewModel.loadCart()
    }

    private fun setupUI() {
        binding.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        adapter = CartAdapter(
            cartItems,
            onQuantityChanged = { item, newQty -> viewModel.updateQuantity(item, newQty) },
            onDeleteItem = { item -> viewModel.deleteItem(item) }
        )

        binding.rvCartItems.layoutManager = LinearLayoutManager(this)
        binding.rvCartItems.adapter = adapter

        binding.btnCheckout.setOnClickListener {
            if (cartItems.isEmpty()) {
                Toast.makeText(this, "Keranjang belanja Anda kosong", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val firstItem = cartItems.first()
            val intent = Intent(this, PembayaranActivity::class.java).apply {
                putExtra("name", firstItem.postingan?.name ?: "Pesanan Keranjang")
                putExtra("price", viewModel.calculateTotal())
                putExtra("location", firstItem.postingan?.lokasi ?: "Bengkalis")
                putExtra("description", "Checkout keranjang belanja BJBO")
                putExtra("image", firstItem.postingan?.image ?: "")
            }
            startActivity(intent)
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun observeViewModel() {
        viewModel.cartItems.observe(this) { items ->
            cartItems.clear()
            cartItems.addAll(items)
            adapter.notifyDataSetChanged()
            binding.tvTotalHarga.text = FormatUtils.formatRupiah(viewModel.calculateTotal())
            binding.layoutEmptyCart.visibility = if (cartItems.isEmpty()) View.VISIBLE else View.GONE
            binding.rvCartItems.visibility = if (cartItems.isEmpty()) View.GONE else View.VISIBLE
        }
    }
}
