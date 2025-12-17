package com.example.final_project

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.ActionBar
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.final_project.cardstack.CardStackAdapter
import com.example.final_project.cardstack.User
import com.yuyakaido.android.cardstackview.CardStackLayoutManager
import com.yuyakaido.android.cardstackview.CardStackListener
import com.yuyakaido.android.cardstackview.CardStackView
import com.yuyakaido.android.cardstackview.Direction

class MatchingActivity : AppCompatActivity(), CardStackListener {

    private val cardStackView by lazy { findViewById<CardStackView>(R.id.card_stack_view) }
    private val manager by lazy { CardStackLayoutManager(this, this) }
    private val adapter by lazy { CardStackAdapter() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_matching)

        // --- Start: Custom ActionBar Title ---
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowCustomEnabled(true)
            setDisplayShowTitleEnabled(false)
            val customView = layoutInflater.inflate(R.layout.action_bar_title, null)
            val layoutParams = ActionBar.LayoutParams(
                ActionBar.LayoutParams.WRAP_CONTENT,
                ActionBar.LayoutParams.WRAP_CONTENT,
                android.view.Gravity.CENTER
            )
            setCustomView(customView, layoutParams)
        }
        // --- End: Custom ActionBar Title ---

        val rootView = findViewById<android.view.View>(R.id.matching_root)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupCardStackView()
        setupButton()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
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

    private fun setupButton() {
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
