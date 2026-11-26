package com.example.bjbo.ui.order

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.bjbo.R
import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.databinding.ActivityOrderListBinding
import com.example.bjbo.databinding.ItemOrderSummaryBinding
import com.example.bjbo.model.ApiResponse
import com.example.bjbo.model.Order
import com.example.bjbo.ui.cart.CartActivity
import com.example.bjbo.ui.home.BerandaActivity
import com.example.bjbo.ui.profile.ProfileActivity
import com.example.bjbo.util.FormatUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class OrderListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOrderListBinding
    private val orders = mutableListOf<Order>()
    private lateinit var adapter: OrderAdapter
    private var currentRole = "buyer"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOrderListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = OrderAdapter(orders) { order ->
            val intent = Intent(this, InvoiceTrackingActivity::class.java).apply {
                putExtra("order_id", order.id)
                putExtra("is_seller", currentRole == "seller")
            }
            startActivity(intent)
        }
        binding.rvOrders.layoutManager = LinearLayoutManager(this)
        binding.rvOrders.adapter = adapter

        binding.ivCartShortcut.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        binding.btnRoleBuyer.setOnClickListener {
            currentRole = "buyer"
            updateRoleToggleUI()
            loadOrders()
        }

        binding.btnRoleSeller.setOnClickListener {
            currentRole = "seller"
            updateRoleToggleUI()
            loadOrders()
        }
        updateRoleToggleUI()

        binding.swipeOrders.setOnRefreshListener { loadOrders() }

        binding.bottomNavigation.selectedItemId = R.id.nav_orders
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, BerandaActivity::class.java))
                    true
                }
                R.id.nav_orders -> true
                R.id.nav_profile -> {
                    startActivity(Intent(this, ProfileActivity::class.java))
                    true
                }
                else -> false
            }
        }

        loadOrders()
    }

    private fun updateRoleToggleUI() {
        val isBuyer = currentRole == "buyer"
        val primaryColor = ContextCompat.getColorStateList(this, R.color.primary)
        val surfaceColor = ContextCompat.getColorStateList(this, R.color.surface)
        val whiteText = ContextCompat.getColor(this, R.color.white)
        val primaryText = ContextCompat.getColor(this, R.color.primary)

        binding.btnRoleBuyer.backgroundTintList = if (isBuyer) primaryColor else surfaceColor
        binding.btnRoleBuyer.setTextColor(if (isBuyer) whiteText else primaryText)
        binding.btnRoleSeller.backgroundTintList = if (isBuyer) surfaceColor else primaryColor
        binding.btnRoleSeller.setTextColor(if (isBuyer) primaryText else whiteText)
    }

    private fun loadOrders() {
        binding.swipeOrders.isRefreshing = true
        ApiClient.instance.getV1Orders(currentRole).enqueue(object : Callback<ApiResponse<List<Order>>> {
            @SuppressLint("NotifyDataSetChanged")
            override fun onResponse(call: Call<ApiResponse<List<Order>>>, response: Response<ApiResponse<List<Order>>>) {
                binding.swipeOrders.isRefreshing = false
                orders.clear()
                orders.addAll(response.body()?.data.orEmpty())
                adapter.notifyDataSetChanged()
                binding.tvEmptyOrders.visibility = if (orders.isEmpty()) View.VISIBLE else View.GONE
            }

            override fun onFailure(call: Call<ApiResponse<List<Order>>>, t: Throwable) {
                binding.swipeOrders.isRefreshing = false
                binding.tvEmptyOrders.visibility = if (orders.isEmpty()) View.VISIBLE else View.GONE
            }
        })
    }

    private class OrderAdapter(
        private val items: List<Order>,
        private val onClick: (Order) -> Unit
    ) : RecyclerView.Adapter<OrderAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemOrderSummaryBinding) : RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemOrderSummaryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.binding.apply {
                tvOrderNumber.text = "#${item.order_number ?: "BJBO-${item.id}"}"
                tvOrderProductName.text = item.postingan?.name ?: "Pesanan BJBO #${item.id}"
                val kurir = item.kurir_name ?: "Kurir Lokal Sedagho"
                val resi = item.nomor_resi ?: "-"
                tvOrderCourier.text = "$kurir • Resi $resi"
                tvOrderStatus.text = (item.shipping_status ?: item.status).replace("_", " ").uppercase()
                tvOrderTotal.text = FormatUtils.formatRupiah(item.total_harga.toLong())
                root.setOnClickListener { onClick(item) }
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
