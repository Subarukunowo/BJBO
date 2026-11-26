package com.example.bjbo.ui.home

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.bjbo.databinding.FragmentFavoriteBinding
import com.example.bjbo.model.Postingan
import com.example.bjbo.model.UiState
import com.example.bjbo.ui.adapter.ExplorePostinganAdapter
import com.example.bjbo.viewmodel.HomeViewModel

class FavoriteActivity : AppCompatActivity() {

    private lateinit var binding: FragmentFavoriteBinding
    private lateinit var adapter: ExplorePostinganAdapter
    private val favoriteItems = mutableListOf<Postingan>()
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = FragmentFavoriteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ExplorePostinganAdapter(this, favoriteItems)
        binding.recyclerViewFavorite.apply {
            layoutManager = GridLayoutManager(this@FavoriteActivity, 2)
            adapter = this@FavoriteActivity.adapter
        }

        binding.swipeRefreshFavorite.setOnRefreshListener {
            viewModel.loadFavorites(this)
        }

        observeViewModel()
        viewModel.loadFavorites(this)
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun observeViewModel() {
        viewModel.favoritesState.observe(this) { state ->
            when (state) {
                is UiState.Loading -> binding.swipeRefreshFavorite.isRefreshing = true
                is UiState.Success -> {
                    binding.swipeRefreshFavorite.isRefreshing = false
                    favoriteItems.clear()
                    favoriteItems.addAll(state.data)
                    adapter.notifyDataSetChanged()
                    val isEmpty = favoriteItems.isEmpty()
                    binding.tvEmptyState.visibility = if (isEmpty) View.VISIBLE else View.GONE
                    binding.recyclerViewFavorite.visibility = if (isEmpty) View.GONE else View.VISIBLE
                }
                is UiState.Error -> {
                    binding.swipeRefreshFavorite.isRefreshing = false
                    binding.tvEmptyState.visibility = View.VISIBLE
                    binding.recyclerViewFavorite.visibility = View.GONE
                }
                UiState.Idle -> Unit
            }
        }
    }
}
