package com.example.bjbo.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.bjbo.R
import com.example.bjbo.databinding.ItemNotificationBinding
import com.example.bjbo.model.NotificationItem

class NotificationAdapter(
    private val notifications: List<NotificationItem>,
    private val onItemClick: (NotificationItem) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemNotificationBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemNotificationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = notifications[position]
        holder.binding.apply {
            tvNotifTitle.text = item.title ?: "Notifikasi"
            tvNotifMessage.text = item.message.orEmpty()
            tvNotifTime.text = item.created_at ?: "-"
            viewUnreadDot.visibility = if (!item.is_read) View.VISIBLE else View.GONE

            root.setOnClickListener {
                item.is_read = true
                viewUnreadDot.visibility = View.GONE
                onItemClick(item)
            }
        }
    }

    override fun getItemCount(): Int = notifications.size
}
