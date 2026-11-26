package com.example.bjbo.model

data class NotificationListData(
    val notifications: PaginatedData<NotificationItem>? = null,
    val unread_count: Int = 0
)

data class NotificationItem(
    val id: Int = 0,
    val title: String? = null,
    val message: String? = null,
    val type: String? = "system", // 'order', 'promo', 'chat', 'system'
    var is_read: Boolean = false,
    val created_at: String? = null
)
