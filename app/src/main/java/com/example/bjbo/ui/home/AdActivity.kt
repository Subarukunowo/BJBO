package com.example.bjbo.ui.home

import com.example.bjbo.R

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.bjbo.databinding.ActivityAdBinding

class AdActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.ivAdImage.setImageResource(R.drawable.iklan9)
        binding.tvAdTitle.text = "Promo Spesial Bulan Ini!"
        binding.tvAdDescription.text = "Diskon hingga 50% untuk semua produk lokal Bengkalis."

        binding.btnCloseAd.setOnClickListener {
            finish()
        }
    }
}
