package com.example.bjbo.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bjbo.databinding.ItemUlasanBinding
import com.example.bjbo.model.Ulasan

class UlasanAdapter(
    private val ulasanList: List<Ulasan>
) : RecyclerView.Adapter<UlasanAdapter.UlasanViewHolder>() {

    inner class UlasanViewHolder(private val binding: ItemUlasanBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(ulasan: Ulasan) {
            binding.tvUser.text = ulasan.user?.name ?: "Pengguna"
            binding.rbRating.rating = ulasan.rating.toFloat()
            binding.tvKomentar.text = ulasan.komentar
            binding.tvTanggal.text = ulasan.created_at ?: "-"
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UlasanViewHolder {
        val binding = ItemUlasanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UlasanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UlasanViewHolder, position: Int) {
        holder.bind(ulasanList[position])
    }

    override fun getItemCount(): Int = ulasanList.size
}
