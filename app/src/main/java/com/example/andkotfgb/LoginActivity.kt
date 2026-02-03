package com.example.andkotfgb
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.andkotfgb.database.DatabaseHelper

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // 🔹 Correct way (no ViewBinding)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)

        val db = DatabaseHelper(this)

        btnLogin.setOnClickListener {

            val cursor = db.readableDatabase.rawQuery(
                "SELECT role, id FROM users WHERE username=? AND password=?",
                arrayOf(
                    etUsername.text.toString(),
                    etPassword.text.toString()
                )
            )

            if (cursor.moveToFirst()) {
                val role = cursor.getString(0)
                val userId = cursor.getInt(1)

                if (role == "admin") {
                    startActivity(Intent(this, AdminDashboardActivity::class.java))
                } else {
                    val intent = Intent(this, MemberDashboardActivity::class.java)
                    intent.putExtra("USER_ID", userId)
                    startActivity(intent)
                }
                finish()
            } else {
                Toast.makeText(
                    this,
                    "Invalid username or password",
                    Toast.LENGTH_SHORT
                ).show()
            }
            cursor.close()
        }
    }
}