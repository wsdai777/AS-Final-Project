package com.example.final_project

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ConversationFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var chatAdapter: ChatAdapter
    private lateinit var editTextChatbox: EditText
    private lateinit var buttonSend: Button
    // 修正：將 Message 改為 ChatMessage
    private val messages = mutableListOf<ChatMessage>()
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    private var chatRoomId: String? = null
    private var chatPartnerName: String? = null

    companion object {
        private const val ARG_CHAT_ID = "chat_id"
        private const val ARG_CHAT_NAME = "chat_name"

        @JvmStatic
        fun newInstance(chatId: String, chatName: String) =
            ConversationFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_CHAT_ID, chatId)
                    putString(ARG_CHAT_NAME, chatName)
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            chatRoomId = it.getString(ARG_CHAT_ID)
            chatPartnerName = it.getString(ARG_CHAT_NAME)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? AppCompatActivity)?.supportActionBar?.title = chatPartnerName ?: "聊天"

        recyclerView = view.findViewById(R.id.recycler_view_chat)
        editTextChatbox = view.findViewById(R.id.edit_text_chatbox)
        buttonSend = view.findViewById(R.id.button_send)

        // 修正：ChatAdapter 現在只接收 messages 列表
        chatAdapter = ChatAdapter(messages)
        recyclerView.layoutManager = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true
        }
        recyclerView.adapter = chatAdapter

        loadMessages()

        buttonSend.setOnClickListener {
            sendMessage()
        }
    }

    private fun loadMessages() {
        val roomId = chatRoomId ?: return
        db.collection("chats").document(roomId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null || snapshots == null) return@addSnapshotListener
                
                messages.clear()
                for (doc in snapshots.documents) {
                    val text = doc.getString("text") ?: ""
                    val senderId = doc.getString("senderId") ?: ""
                    val time = doc.getLong("timestamp") ?: 0L
                    // 修正：使用 ChatMessage 並指定參數名稱
                    messages.add(ChatMessage(senderId = senderId, text = text, timestamp = time))
                }
                chatAdapter.notifyDataSetChanged()
                if (messages.isNotEmpty()) {
                    recyclerView.scrollToPosition(messages.size - 1)
                }
            }
    }

    private fun sendMessage() {
        val roomId = chatRoomId ?: return
        val currentUser = auth.currentUser ?: return
        val text = editTextChatbox.text.toString().trim()
        
        if (text.isEmpty()) return

        val timestamp = System.currentTimeMillis()
        val messageData = mapOf(
            "text" to text,
            "senderId" to currentUser.uid,
            "timestamp" to timestamp
        )

        db.collection("chats").document(roomId).collection("messages").add(messageData)
            .addOnSuccessListener {
                editTextChatbox.text.clear()
                
                val chatUpdate = mapOf(
                    "lastMessage" to text,
                    "timestamp" to timestamp
                )
                db.collection("chats").document(roomId).update(chatUpdate)
                
                val members = roomId.split("_")
                val otherUserId = members.find { it != currentUser.uid } ?: ""
                if (otherUserId.isNotEmpty()) {
                    db.collection("users").document(otherUserId).update("hasNewMessage", true)
                }
            }
            .addOnFailureListener {
                Toast.makeText(context, "發送失敗", Toast.LENGTH_SHORT).show()
            }
    }
}
