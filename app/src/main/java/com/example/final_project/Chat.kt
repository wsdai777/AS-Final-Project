package com.example.final_project

data class Chat(
    val id: String = "",           // 聊天室 ID (chatRoomId)
    val name: String = "",         // 對方的姓名
    val lastMessage: String = "",  // 最後一則訊息
    val imageUrl: String? = null,  // 對方的頭像
    val timestamp: Long = 0,       // 時間戳
    val hasUnread: Boolean = false // 是否有未讀訊息
)
