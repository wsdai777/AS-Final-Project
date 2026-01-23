package com.example.final_project

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import androidx.appcompat.app.ActionBar
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class EmployeeActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_employee)

        // --- Start: Custom ActionBar Title ---
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowCustomEnabled(true)
            setDisplayShowTitleEnabled(false)
            val customView = layoutInflater.inflate(R.layout.action_bar_title, null)
            // 將寬度改為 MATCH_PARENT 以撐開整個標頭空間，確保絕對置中
            val layoutParams = ActionBar.LayoutParams(
                ActionBar.LayoutParams.MATCH_PARENT,
                ActionBar.LayoutParams.MATCH_PARENT
            )
            setCustomView(customView, layoutParams)
        }
        // --- End: Custom ActionBar Title ---

        val rootView = findViewById<android.view.View>(R.id.employee_root)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        listenForNewMessages(bottomNavigation)

        bottomNavigation.setOnNavigationItemSelectedListener { item ->
            var selectedFragment: Fragment? = null
            when (item.itemId) {
                R.id.navigation_profile -> selectedFragment = ProfileFragment.newInstance("employee")
                R.id.navigation_matching -> selectedFragment = MatchingFragment()
                R.id.navigation_chat -> selectedFragment = ChatListFragment()
            }
            if (selectedFragment != null) {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, selectedFragment)
                    .commit()
            }
            true
        }

        if (savedInstanceState == null) {
            bottomNavigation.selectedItemId = R.id.navigation_matching
        }
    }

    private fun listenForNewMessages(bottomNavigation: BottomNavigationView) {
        val currentUser = auth.currentUser ?: return
        db.collection("users").document(currentUser.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null && snapshot.exists()) {
                    val hasNewMessage = snapshot.getBoolean("hasNewMessage") ?: false
                    val badge = bottomNavigation.getOrCreateBadge(R.id.navigation_chat)
                    badge.isVisible = hasNewMessage
                }
            }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            AlertDialog.Builder(this)
                .setTitle("登出")
                .setMessage("您確定要登出嗎？")
                .setPositiveButton("是") { _, _ ->
                    FirebaseAuth.getInstance().signOut()
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("否", null)
                .show()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
