package com.example.final_project

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.final_project.cardstack.CardStackAdapter
import com.example.final_project.cardstack.User
import com.yuyakaido.android.cardstackview.CardStackLayoutManager
import com.yuyakaido.android.cardstackview.CardStackListener
import com.yuyakaido.android.cardstackview.CardStackView
import com.yuyakaido.android.cardstackview.Direction

class MatchingFragment : Fragment(), CardStackListener {

    private lateinit var cardStackView: CardStackView
    private lateinit var manager: CardStackLayoutManager
    private val adapter by lazy { CardStackAdapter() }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_matching, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        manager = CardStackLayoutManager(requireContext(), this)
        cardStackView = view.findViewById(R.id.card_stack_view)
        setupCardStackView()
        loadUsers()
    }

    override fun onCardDragging(direction: Direction, ratio: Float) {}

    override fun onCardSwiped(direction: Direction) {}

    override fun onCardRewound() {}

    override fun onCardCanceled() {}

    override fun onCardAppeared(view: View, position: Int) {}

    override fun onCardDisappeared(view: View, position: Int) {}

    private fun setupCardStackView() {
        cardStackView.layoutManager = manager
        cardStackView.adapter = adapter
    }

    private fun loadUsers() {
        // This is a sample, you should replace it with your actual data source
        val users = listOf(
            User(name = "Yuki", imageUrl = "https://randomuser.me/api/portraits/women/1.jpg"),
            User(name = "Hana", imageUrl = "https://randomuser.me/api/portraits/women/2.jpg"),
            User(name = "Taro", imageUrl = "https://randomuser.me/api/portraits/men/1.jpg"),
            User(name = "Kenji", imageUrl = "https://randomuser.me/api/portraits/men/2.jpg"),
            User(name = "Miki", imageUrl = "https://randomuser.me/api/portraits/women/3.jpg")
        )
        adapter.setUsers(users)
    }
}
