package com.example.bjbo.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.bjbo.R
import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.databinding.ItemPromoBannerBinding
import com.example.bjbo.model.PromoBanner

class PromoBannerAdapter(
    private val banners: List<PromoBanner>,
    private val onBannerClick: (PromoBanner) -> Unit
) : RecyclerView.Adapter<PromoBannerAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemPromoBannerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: PromoBanner) {
            binding.tvPromoTag.text = item.code?.let { "KODE $it" } ?: "PROMO BJBO"
            binding.tvPromoTitle.text = item.title
            binding.tvPromoDesc.text = item.description ?: "Penawaran spesial komunitas Bengkalis"

            Glide.with(binding.root.context)
                .load(ApiClient.getFullImageUrl(item.image))
                .placeholder(R.drawable.logo)
                .error(R.drawable.logo)
                .centerCrop()
                .into(binding.ivPromoThumb)

            binding.root.setOnClickListener { onBannerClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPromoBannerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(banners[position])
    }

    override fun getItemCount(): Int = banners.size
}
