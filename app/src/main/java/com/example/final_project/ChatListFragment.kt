package com.example.final_project

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

class ChatListFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var chatListAdapter: ChatListAdapter
    private val chatList = mutableListOf<Chat>()
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_chat_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recycler_view_chat_list)
        chatListAdapter = ChatListAdapter(chatList) { chat ->
            // 點擊後進入具體聊天頁面
            val conversationFragment = ConversationFragment.newInstance(chat.id, chat.name)
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, conversationFragment)
                .addToBackStack(null)
                .commit()
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = chatListAdapter

        clearRedDot()
        loadChatRooms()
    }

    private fun clearRedDot() {
        val currentUser = auth.currentUser ?: return
        db.collection("users").document(currentUser.uid).update("hasNewMessage", false)
    }

    private fun loadChatRooms() {
        val currentUser = auth.currentUser ?: return
        
        db.collection("chats")
            .whereArrayContains("members", currentUser.uid)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null || snapshots == null) return@addSnapshotListener
                
                val newChats = mutableListOf<Chat>()
                var processedCount = 0
                
                if (snapshots.isEmpty) {
                    chatListAdapter.updateData(emptyList())
                    return@addSnapshotListener
                }

                for (doc in snapshots.documents) {
                    val members = doc.get("members") as? List<String> ?: emptyList()
                    val otherUserId = members.find { it != currentUser.uid } ?: ""
                    val lastMsg = doc.getString("lastMessage") ?: ""
                    val time = doc.getLong("timestamp") ?: 0L
                    
                    // 判斷是否為未讀：最後一則訊息發送者不是我
                    val lastSenderId = doc.getString("lastSenderId") ?: ""
                    val hasUnread = lastSenderId.isNotEmpty() && lastSenderId != currentUser.uid

                    db.collection("users").document(otherUserId).get().addOnSuccessListener { userDoc ->
                        val name = if (userDoc.exists()) {
                            userDoc.getString("name") ?: userDoc.getString("companyName") ?: "未知用戶"
                        } else {
                            "未知用戶"
                        }
                        val imageUrl = userDoc.getString("photoUrl") ?: userDoc.getString("logoUrl")
                        
                        newChats.add(Chat(doc.id, name, lastMsg, imageUrl, time, hasUnread))
                        
                        processedCount++
                        if (processedCount == snapshots.size()) {
                            newChats.sortByDescending { it.timestamp }
                            chatListAdapter.updateData(newChats)
                        }
                    }
                }
            }
    }
}
