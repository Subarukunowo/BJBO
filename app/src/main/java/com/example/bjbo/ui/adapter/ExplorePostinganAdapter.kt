package com.example.bjbo.ui.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.example.bjbo.R
import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.databinding.ItemPostinganGridBinding
import com.example.bjbo.model.Postingan
import com.example.bjbo.ui.product.DetailPostinganActivity
import com.example.bjbo.util.FormatUtils

class ExplorePostinganAdapter(
    private val context: Context,
    private val postinganList: List<Postingan>
) : RecyclerView.Adapter<ExplorePostinganAdapter.ExplorePostinganViewHolder>() {

    inner class ExplorePostinganViewHolder(private val binding: ItemPostinganGridBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(postingan: Postingan) {
            binding.tvPostinganName.text = postingan.name
            binding.tvPostinganPrice.text = FormatUtils.formatRupiah(postingan.price)
            binding.tvPostinganLocation.text = postingan.lokasi

            Glide.with(context)
                .load(ApiClient.getFullImageUrl(postingan.image))
                .placeholder(R.drawable.baseline_image_24)
                .error(R.drawable.baseline_broken_image_24)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .centerCrop()
                .into(binding.ivPostinganImage)

            binding.root.setOnClickListener {
                val intent = Intent(context, DetailPostinganActivity::class.java).apply {
                    putExtra("postingan_id", postingan.id)
                    putExtra("name", postingan.name)
                    putExtra("price", postingan.price)
                    putExtra("location", postingan.lokasi)
                    putExtra("description", postingan.description)
                    putExtra("image", ApiClient.getFullImageUrl(postingan.image))
                    putExtra("seller_id", postingan.user_id)
                    putExtra("seller_name", postingan.username)
                }
                context.startActivity(intent)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ExplorePostinganViewHolder {
        val binding = ItemPostinganGridBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ExplorePostinganViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ExplorePostinganViewHolder, position: Int) {
        holder.bind(postinganList[position])
    }

    override fun getItemCount(): Int = postinganList.size
}
