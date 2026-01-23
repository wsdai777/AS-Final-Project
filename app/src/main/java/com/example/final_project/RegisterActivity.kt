package com.example.final_project

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        supportActionBar?.hide()

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        val backButton = findViewById<ImageButton>(R.id.back_button)
        val emailEditText = findViewById<EditText>(R.id.edit_text_email)
        val passwordEditText = findViewById<EditText>(R.id.edit_text_password)
        val confirmPasswordEditText = findViewById<EditText>(R.id.edit_text_confirm_password)
        val nameEditText = findViewById<EditText>(R.id.edit_text_name)
        val roleRadioGroup = findViewById<RadioGroup>(R.id.radio_group_role)
        val registerButton = findViewById<Button>(R.id.register_button)

        backButton.setOnClickListener {
            finish()
        }

        registerButton.setOnClickListener {
            val name = nameEditText.text.toString().trim()
            val email = emailEditText.text.toString().trim()
            val password = passwordEditText.text.toString().trim()
            val confirmPassword = confirmPasswordEditText.text.toString().trim()
            val selectedRoleId = roleRadioGroup.checkedRadioButtonId

            if (name.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty() || selectedRoleId == -1) {
                Toast.makeText(this, "請填寫所有欄位", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password != confirmPassword) {
                Toast.makeText(this, "兩次輸入的密碼不一致", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "密碼至少需要 6 位", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val role = if (findViewById<RadioButton>(selectedRoleId).id == R.id.radio_button_employee) "employee" else "employer"

            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { task ->
                    if (task.isSuccessful) {
                        val user = auth.currentUser
                        
                        // 修正：針對雇主額外存入 companyName 欄位
                        val userMap = hashMapOf<String, Any>(
                            "name" to name,
                            "role" to role,
                            "email" to email
                        )
                        
                        if (role == "employer") {
                            userMap["companyName"] = name
                        }

                        db.collection("users").document(user!!.uid).set(userMap)
                            .addOnSuccessListener {
                                Toast.makeText(this, "註冊成功，請登入", Toast.LENGTH_SHORT).show()
                                finish()
                            }
                            .addOnFailureListener {
                                Toast.makeText(baseContext, "資料儲存失敗: ${it.message}", Toast.LENGTH_SHORT).show()
                            }
                    } else {
                        Toast.makeText(baseContext, "註冊失敗: ${task.exception?.message}",
                            Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }
}
