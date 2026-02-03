package com.example.andkotfgb

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.andkotfgb.adapter.DepositAdapter
import com.example.andkotfgb.database.DatabaseHelper

class MemberDashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_member_dashboard)

        // 🔹 Views from XML
        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        val recyclerMembers = findViewById<RecyclerView>(R.id.recyclerMembers)

        // 🔹 Get logged-in user id
        val userId = intent.getIntExtra("USER_ID", 0)

        // 🔹 Update title (optional)
        tvTitle.text = "My Deposit History"

        // 🔹 Database
        val db = DatabaseHelper(this)

        // 🔹 Setup RecyclerView
        recyclerMembers.layoutManager = LinearLayoutManager(this)
        recyclerMembers.adapter = DepositAdapter(db.getDeposits(userId))
    }
}