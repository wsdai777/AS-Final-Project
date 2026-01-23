package com.example.final_project

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ChatFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var chatAdapter: ChatAdapter
    private lateinit var editTextChatbox: EditText
    private lateinit var buttonSend: Button
    // 修正：將 Message 改為 ChatMessage
    private val messages = mutableListOf<ChatMessage>()
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private var chatRoomId: String = "sample_room_id"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val currentUserId = auth.currentUser?.uid ?: ""
        
        arguments?.getString("chat_room_id")?.let { chatRoomId = it }

        recyclerView = view.findViewById(R.id.recycler_view_chat)
        editTextChatbox = view.findViewById(R.id.edit_text_chatbox)
        buttonSend = view.findViewById(R.id.button_send)

        // 修正：ChatAdapter 現在內建 FirebaseAuth，不需要傳入 currentUserId
        chatAdapter = ChatAdapter(messages)
        recyclerView.layoutManager = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true
        }
        recyclerView.adapter = chatAdapter

        loadFirebaseMessages()

        buttonSend.setOnClickListener {
            sendMessageToFirebase(currentUserId)
        }
    }

    private fun loadFirebaseMessages() {
        db.collection("chats").document(chatRoomId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    return@addSnapshotListener
                }

                if (snapshots != null) {
                    messages.clear()
                    for (doc in snapshots.documents) {
                        // 修正：轉型為 ChatMessage
                        val msg = doc.toObject(ChatMessage::class.java)
                        if (msg != null) messages.add(msg)
                    }
                    chatAdapter.notifyDataSetChanged()
                    if (messages.isNotEmpty()) {
                        recyclerView.scrollToPosition(messages.size - 1)
                    }
                }
            }
    }

    private fun sendMessageToFirebase(senderId: String) {
        val text = editTextChatbox.text.toString().trim()
        if (text.isEmpty()) return

        val timestamp = System.currentTimeMillis()
        // 修正：使用 ChatMessage 模型
        val newMessage = ChatMessage(senderId = senderId, text = text, timestamp = timestamp)

        db.collection("chats").document(chatRoomId).collection("messages")
            .add(newMessage)
            .addOnSuccessListener {
                editTextChatbox.text.clear()
                
                val chatUpdate = mapOf(
                    "lastMessage" to text,
                    "timestamp" to timestamp
                )
                db.collection("chats").document(chatRoomId).set(chatUpdate, com.google.firebase.firestore.SetOptions.merge())
            }
            .addOnFailureListener {
                Toast.makeText(context, "發送失敗", Toast.LENGTH_SHORT).show()
            }
    }
}
