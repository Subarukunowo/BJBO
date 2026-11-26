package com.example.bjbo.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.bjbo.R
import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.databinding.ItemCartBinding
import com.example.bjbo.model.CartItem
import com.example.bjbo.util.FormatUtils

class CartAdapter(
    private val items: MutableList<CartItem>,
    private val onQuantityChanged: (CartItem, Int) -> Unit,
    private val onDeleteItem: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemCartBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCartBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            val name = item.postingan?.name ?: "Produk #${item.postingan_id}"
            val price = item.postingan?.price ?: 0L

            tvItemName.text = name
            tvItemPrice.text = FormatUtils.formatRupiah(price)
            tvQuantity.text = item.quantity.toString()

            val fullImageUrl = ApiClient.getFullImageUrl(item.postingan?.image)
            Glide.with(root.context)
                .load(fullImageUrl)
                .placeholder(R.drawable.baseline_image_24)
                .error(R.drawable.baseline_broken_image_24)
                .into(ivItemImage)

            btnPlus.setOnClickListener {
                val newQty = item.quantity + 1
                item.quantity = newQty
                tvQuantity.text = newQty.toString()
                onQuantityChanged(item, newQty)
            }

            btnMinus.setOnClickListener {
                if (item.quantity > 1) {
                    val newQty = item.quantity - 1
                    item.quantity = newQty
                    tvQuantity.text = newQty.toString()
                    onQuantityChanged(item, newQty)
                }
            }

            btnDelete.setOnClickListener {
                onDeleteItem(item)
            }
        }
    }

    override fun getItemCount(): Int = items.size
}
