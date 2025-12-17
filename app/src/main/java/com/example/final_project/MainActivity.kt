package com.example.final_project

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        supportActionBar?.hide()

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val emailEditText = findViewById<EditText>(R.id.edit_text_email)
        val passwordEditText = findViewById<EditText>(R.id.edit_text_password)
        val loginButton = findViewById<Button>(R.id.login_button)
        val registerNowTextView = findViewById<TextView>(R.id.register_now_textview)

        loginButton.setOnClickListener {
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "請填寫所有欄位", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        val user = auth.currentUser
                        db.collection("users").document(user!!.uid).get()
                            .addOnSuccessListener { document ->
                                val role = document.getString("role")
                                val intent = if (role == "employee") {
                                    Intent(this, EmployeeActivity::class.java)
                                } else {
                                    Intent(this, EmployerActivity::class.java)
                                }
                                startActivity(intent)
                                finish()
                            }
                    } else {
                        Toast.makeText(baseContext, "登入失敗: ${task.exception?.message}",
                            Toast.LENGTH_SHORT).show()
                    }
                }
        }

        registerNowTextView.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onStart() {
        super.onStart()
        val currentUser = auth.currentUser
        if (currentUser != null) {
            db.collection("users").document(currentUser.uid).get().addOnSuccessListener { document ->
                val role = document.getString("role")
                val intent = if (role == "employee") {
                    Intent(this, EmployeeActivity::class.java)
                } else {
                    Intent(this, EmployerActivity::class.java)
                }
                startActivity(intent)
                finish()
            }.addOnFailureListener {
                // Stay on MainActivity if DB call fails, allowing user to try logging in again.
            }
        }
    }
}
