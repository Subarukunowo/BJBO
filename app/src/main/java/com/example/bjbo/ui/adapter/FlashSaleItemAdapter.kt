package com.example.bjbo.ui.adapter

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.bjbo.R
import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.databinding.ItemFlashPromoBinding
import com.example.bjbo.model.Postingan
import com.example.bjbo.ui.product.DetailPostinganActivity
import com.example.bjbo.util.FormatUtils

class FlashSaleItemAdapter(
    private val context: Context,
    private val items: List<Postingan>,
    private val discountPercent: Int = 25
) : RecyclerView.Adapter<FlashSaleItemAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemFlashPromoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Postingan) {
            val discountedPrice = (item.price * (100 - discountPercent)) / 100
            binding.tvFlashBadge.text = "-$discountPercent%"
            binding.tvFlashName.text = item.name
            binding.tvFlashPrice.text = FormatUtils.formatRupiah(discountedPrice)
            binding.tvFlashOriginal.text = FormatUtils.formatRupiah(item.price)
            binding.tvFlashOriginal.paintFlags =
                binding.tvFlashOriginal.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

            Glide.with(context)
                .load(ApiClient.getFullImageUrl(item.image))
                .placeholder(R.drawable.baseline_image_24)
                .error(R.drawable.baseline_broken_image_24)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .centerCrop()
                .into(binding.ivFlashImage)

            binding.root.setOnClickListener {
                val intent = Intent(context, DetailPostinganActivity::class.java).apply {
                    putExtra("postingan_id", item.id)
                    putExtra("name", item.name)
                    putExtra("price", discountedPrice)
                    putExtra("location", item.lokasi)
                    putExtra("description", item.description)
                    putExtra("image", ApiClient.getFullImageUrl(item.image))
                    putExtra("seller_id", item.user_id)
                    putExtra("seller_name", item.username)
                }
                context.startActivity(intent)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemFlashPromoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size
}
