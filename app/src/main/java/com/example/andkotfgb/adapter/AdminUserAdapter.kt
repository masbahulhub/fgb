package com.example.andkotfgb.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.TextView
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.RecyclerView
import com.example.andkotfgb.R
import com.example.andkotfgb.model.User

class AdminUserAdapter(private val list: List<User>) :
    RecyclerView.Adapter<AdminUserAdapter.VH>() {

    // Store entered amounts & status
    val depositData = mutableMapOf<Int, Pair<Double, String>>() // userId -> (amount, status)

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val tvName: TextView = v.findViewById(R.id.tvMemberName)
        val etAmount: EditText = v.findViewById(R.id.etAmount)
        val cbPaid: CheckBox = v.findViewById(R.id.cbPaid)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        return VH(
            LayoutInflater.from(parent.context)
                .inflate(R.layout.row_member_admin, parent, false)
        )
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val user = list[position]
        holder.tvName.text = user.name

        // Restore previous values if any
        depositData[user.id]?.let {
            holder.etAmount.setText(it.first.toString())
            holder.cbPaid.isChecked = it.second == "Paid"
        }

        // Listen for changes
        holder.etAmount.addTextChangedListener {
            val amount = it.toString().toDoubleOrNull() ?: 0.0
            val status = if (holder.cbPaid.isChecked) "Paid" else "Unpaid"
            depositData[user.id] = amount to status
        }
        holder.cbPaid.setOnCheckedChangeListener { _, isChecked ->
            val amount = holder.etAmount.text.toString().toDoubleOrNull() ?: 0.0
            val status = if (isChecked) "Paid" else "Unpaid"
            depositData[user.id] = amount to status
        }
    }
}