package com.example.andkotfgb.adapter

import android.view.*
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.andkotfgb.R
import com.example.andkotfgb.model.Deposit

class DepositAdapter(private val list: List<Deposit>)
    : RecyclerView.Adapter<DepositAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val txt: TextView = v.findViewById(R.id.txtRow)
    }

    override fun onCreateViewHolder(p: ViewGroup, v: Int): VH {
        return VH(LayoutInflater.from(p.context)
            .inflate(R.layout.row_member_deposit, p, false))
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(h: VH, i: Int) {
        val d = list[i]
        h.txt.text = "${d.month}/${d.year} | ${d.amount} | ${d.status}"
    }
}