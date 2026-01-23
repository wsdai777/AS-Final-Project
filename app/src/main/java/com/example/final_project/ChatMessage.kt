package com.example.final_project

/**
 * 聊天訊息資料模型
 * @param senderId 發送者的 UID
 * @param text 訊息文字內容
 * @param imageUrl 如果訊息包含圖片，則為圖片的 URL
 * @param timestamp 訊息發送的時間戳記
 */
data class ChatMessage(
    val senderId: String = "",
    val text: String = "",
    val imageUrl: String? = null,
    val timestamp: Long = 0L
)
