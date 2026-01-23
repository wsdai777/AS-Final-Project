package com.example.final_project

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class ChatListAdapter(
    private var chats: List<Chat>,
    private val onClick: (Chat) -> Unit
) : RecyclerView.Adapter<ChatListAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val chat = chats[position]
        holder.nameTextView.text = chat.name
        holder.lastMessageTextView.text = chat.lastMessage
        
        // 處理紅點顯示
        val unreadDot = holder.itemView.findViewById<View>(R.id.view_unread_dot)
        unreadDot.visibility = if (chat.hasUnread) View.VISIBLE else View.GONE

        if (chat.imageUrl.isNullOrEmpty()) {
            holder.imageView.setImageResource(R.drawable.ic_launcher_foreground)
        } else {
            if (isBase64(chat.imageUrl)) {
                try {
                    val decodedString = Base64.decode(chat.imageUrl, Base64.DEFAULT)
                    val decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
                    holder.imageView.setImageBitmap(decodedByte)
                    // 如果需要圓形效果，可以考慮自定義 ImageView 或使用特定庫處理 Bitmap
                } catch (e: Exception) {
                    holder.imageView.setImageResource(R.drawable.ic_launcher_foreground)
                }
            } else {
                Glide.with(holder.itemView.context)
                    .load(chat.imageUrl)
                    .placeholder(R.drawable.ic_launcher_foreground)
                    .circleCrop()
                    .into(holder.imageView)
            }
        }

        holder.itemView.setOnClickListener { onClick(chat) }
    }

    private fun isBase64(str: String): Boolean {
        return str.length > 100 && !str.startsWith("http")
    }

    override fun getItemCount(): Int = chats.size

    fun updateData(newChats: List<Chat>) {
        this.chats = newChats
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imageView: ImageView = view.findViewById(R.id.image_view_chat_user)
        val nameTextView: TextView = view.findViewById(R.id.text_view_chat_name)
        val lastMessageTextView: TextView = view.findViewById(R.id.text_view_chat_last_message)
    }
}
