package com.example.bjbo.ui.chat

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.bjbo.R
import com.example.bjbo.data.local.SharedPreferencesHelper
import com.example.bjbo.data.remote.ApiClient
import com.example.bjbo.databinding.ActivityChatBinding
import com.example.bjbo.databinding.ItemChatMessageBinding
import com.example.bjbo.model.ApiResponse
import com.example.bjbo.model.ChatConversation
import com.example.bjbo.model.ChatMessage
import com.example.bjbo.model.ChatMessagesData
import com.example.bjbo.model.SendChatRequest
import com.google.android.material.chip.Chip
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private val messages = mutableListOf<ChatMessage>()
    private lateinit var messageAdapter: MessageAdapter
    private var currentUserId: Int = -1
    private var activeReceiverId: Int = -1
    private var activePostinganId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentUserId = SharedPreferencesHelper.getUserId(this)
        activeReceiverId = intent.getIntExtra("receiver_id", -1)
        val initialName = intent.getStringExtra("receiver_name")
        if (!initialName.isNullOrBlank()) {
            binding.tvChatTitle.text = initialName
        }
        val extraPostId = intent.getIntExtra("postingan_id", 0)
        if (extraPostId > 0) {
            activePostinganId = extraPostId
        }

        binding.ivBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        messageAdapter = MessageAdapter(messages, currentUserId)
        binding.rvChatMessages.apply {
            layoutManager = LinearLayoutManager(this@ChatActivity)
            adapter = messageAdapter
        }

        binding.btnSendChat.setOnClickListener { sendMessage() }

        loadConversations()
        if (activeReceiverId > 0 && activeReceiverId != currentUserId) {
            loadMessages(activeReceiverId)
        }
    }

    private fun loadConversations() {
        ApiClient.instance.getChatConversations().enqueue(object : Callback<ApiResponse<List<ChatConversation>>> {
            override fun onResponse(
                call: Call<ApiResponse<List<ChatConversation>>>,
                response: Response<ApiResponse<List<ChatConversation>>>
            ) {
                val list = response.body()?.data.orEmpty()
                binding.chipGroupChatContacts.removeAllViews()

                if ((activeReceiverId <= 0 || activeReceiverId == currentUserId) && list.isNotEmpty()) {
                    val firstPartner = list.firstOrNull { (it.other_user?.id ?: it.user_id) != currentUserId }
                    if (firstPartner != null) {
                        activeReceiverId = firstPartner.other_user?.id ?: firstPartner.user_id
                        activePostinganId = firstPartner.postingan_id ?: activePostinganId
                        binding.tvChatTitle.text = firstPartner.other_user?.name ?: firstPartner.name ?: "Chat BJBO"
                        loadMessages(activeReceiverId)
                    }
                }

                list.take(8).forEach { conv ->
                    val partner = conv.other_user
                    val partnerId = partner?.id ?: conv.user_id
                    if (partnerId > 0 && partnerId != currentUserId) {
                        val chip = Chip(this@ChatActivity).apply {
                            text = partner?.name ?: conv.name ?: "Pengguna #$partnerId"
                            isCheckable = true
                            isChecked = partnerId == activeReceiverId
                            setOnClickListener {
                                activeReceiverId = partnerId
                                activePostinganId = conv.postingan_id
                                binding.tvChatTitle.text = text
                                loadMessages(partnerId)
                            }
                        }
                        binding.chipGroupChatContacts.addView(chip)
                    }
                }

                if (activeReceiverId <= 0 || list.isEmpty() && messages.isEmpty()) {
                    binding.tvEmptyChat.visibility = if (messages.isEmpty()) View.VISIBLE else View.GONE
                }
            }

            override fun onFailure(call: Call<ApiResponse<List<ChatConversation>>>, t: Throwable) {
                binding.tvEmptyChat.visibility = if (messages.isEmpty()) View.VISIBLE else View.GONE
            }
        })
    }

    private fun loadMessages(partnerId: Int) {
        ApiClient.instance.getChatMessages(partnerId).enqueue(object : Callback<ApiResponse<ChatMessagesData>> {
            @SuppressLint("NotifyDataSetChanged")
            override fun onResponse(
                call: Call<ApiResponse<ChatMessagesData>>,
                response: Response<ApiResponse<ChatMessagesData>>
            ) {
                val data = response.body()?.data
                data?.other_user?.name?.let { binding.tvChatTitle.text = it }
                messages.clear()
                messages.addAll(data?.messages.orEmpty())
                messageAdapter.notifyDataSetChanged()
                binding.tvEmptyChat.visibility = if (messages.isEmpty()) View.VISIBLE else View.GONE
                if (messages.isNotEmpty()) {
                    binding.rvChatMessages.scrollToPosition(messages.size - 1)
                }
            }

            override fun onFailure(call: Call<ApiResponse<ChatMessagesData>>, t: Throwable) {
                binding.tvEmptyChat.visibility = View.VISIBLE
            }
        })
    }

    private fun sendMessage() {
        val text = binding.etChatInput.text.toString().trim()
        if (text.isEmpty()) return
        if (activeReceiverId == currentUserId) {
            Toast.makeText(this, "Pilih penjual lain untuk chat.", Toast.LENGTH_SHORT).show()
            return
        }

        binding.etChatInput.text.clear()
        ApiClient.instance.sendChatMessage(
            SendChatRequest(receiver_id = activeReceiverId, postingan_id = activePostinganId, message = text)
        )
            .enqueue(object : Callback<ApiResponse<ChatMessage>> {
                override fun onResponse(call: Call<ApiResponse<ChatMessage>>, response: Response<ApiResponse<ChatMessage>>) {
                    val created = response.body()?.data
                    if (response.isSuccessful && created != null) {
                        messages.add(created)
                        messageAdapter.notifyItemInserted(messages.size - 1)
                        binding.tvEmptyChat.visibility = View.GONE
                        binding.rvChatMessages.scrollToPosition(messages.size - 1)
                    } else {
                        Toast.makeText(this@ChatActivity, "Gagal mengirim pesan", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<ApiResponse<ChatMessage>>, t: Throwable) {
                    Toast.makeText(this@ChatActivity, "Kesalahan jaringan", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private class MessageAdapter(
        private val items: List<ChatMessage>,
        private val myUserId: Int
    ) : RecyclerView.Adapter<MessageAdapter.ViewHolder>() {

        inner class ViewHolder(val binding: ItemChatMessageBinding) :
            RecyclerView.ViewHolder(binding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val b = ItemChatMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(b)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val msg = items[position]
            val isMine = msg.sender_id == myUserId
            val params = holder.binding.bubbleContainer.layoutParams as LinearLayout.LayoutParams
            params.gravity = if (isMine) Gravity.END else Gravity.START
            holder.binding.bubbleContainer.layoutParams = params
            val ctx = holder.binding.root.context
            holder.binding.bubbleContainer.backgroundTintList = ContextCompat.getColorStateList(
                ctx,
                if (isMine) R.color.primary_container else R.color.surface
            )
            holder.binding.tvChatMessageBody.setTextColor(
                ContextCompat.getColor(ctx, if (isMine) R.color.on_primary_container else R.color.text_primary)
            )
            holder.binding.tvChatMessageBody.text = msg.readableMessage()
            holder.binding.tvChatMessageTime.text = msg.created_at?.take(16)?.replace("T", " ") ?: "Baru saja"
        }

        override fun getItemCount(): Int = items.size
    }
}
