package com.example.final_project

import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth

class ChatAdapter(private val messages: List<ChatMessage>) :
    RecyclerView.Adapter<ChatAdapter.ChatViewHolder>() {

    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_chat_message, parent, false)
        return ChatViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChatViewHolder, position: Int) {
        val message = messages[position]
        val isSentByMe = message.senderId == currentUserId

        holder.messageText.text = message.text

        // 獲取佈局參數
        val bubbleLayoutParams = holder.bubbleLayout.layoutParams as RelativeLayout.LayoutParams

        if (isSentByMe) {
            // 我發送的訊息：靠右
            bubbleLayoutParams.addRule(RelativeLayout.ALIGN_PARENT_END)
            bubbleLayoutParams.removeRule(RelativeLayout.ALIGN_PARENT_START)
            holder.bubbleLayout.setBackgroundResource(R.drawable.bg_message_sent)
            holder.messageText.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.white))
        } else {
            // 我收到的訊息：靠左
            bubbleLayoutParams.addRule(RelativeLayout.ALIGN_PARENT_START)
            bubbleLayoutParams.removeRule(RelativeLayout.ALIGN_PARENT_END)
            holder.bubbleLayout.setBackgroundResource(R.drawable.bg_message_received)
            holder.messageText.setTextColor(ContextCompat.getColor(holder.itemView.context, android.R.color.black))
        }

        holder.bubbleLayout.layoutParams = bubbleLayoutParams

        // 圖片處理
        if (message.imageUrl != null) {
            holder.messageImage.visibility = View.VISIBLE
            Glide.with(holder.itemView.context).load(message.imageUrl).into(holder.messageImage)
        } else {
            holder.messageImage.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = messages.size

    class ChatViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val messageText: TextView = view.findViewById(R.id.text_view_message)
        val messageImage: ImageView = view.findViewById(R.id.image_view_message)
        val bubbleLayout: LinearLayout = view.findViewById(R.id.bubble_layout)
    }
}
