package com.example.bjbo.ui.notification

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.bjbo.databinding.ActivityNotificationBinding
import com.example.bjbo.model.NotificationItem
import com.example.bjbo.model.UiState
import com.example.bjbo.ui.adapter.NotificationAdapter
import com.example.bjbo.viewmodel.NotificationViewModel

class NotificationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNotificationBinding
    private val notifications = mutableListOf<NotificationItem>()
    private lateinit var adapter: NotificationAdapter
    private val viewModel: NotificationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNotificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        observeViewModel()
        viewModel.loadNotifications()
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun setupUI() {
        binding.ivBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        adapter = NotificationAdapter(notifications) { item ->
            viewModel.markRead(item)
        }

        binding.rvNotifications.layoutManager = LinearLayoutManager(this)
        binding.rvNotifications.adapter = adapter

        binding.btnMarkAllRead.setOnClickListener {
            viewModel.markAllRead()
            adapter.notifyDataSetChanged()
            Toast.makeText(this, "Semua notifikasi ditandai dibaca", Toast.LENGTH_SHORT).show()
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun observeViewModel() {
        viewModel.notificationsState.observe(this) { state ->
            when (state) {
                is UiState.Success -> {
                    notifications.clear()
                    notifications.addAll(state.data)
                    adapter.notifyDataSetChanged()
                    binding.tvEmptyNotif.visibility = if (notifications.isEmpty()) View.VISIBLE else View.GONE
                }
                is UiState.Error -> {
                    binding.tvEmptyNotif.visibility = if (notifications.isEmpty()) View.VISIBLE else View.GONE
                }
                else -> Unit
            }
        }
    }
}
