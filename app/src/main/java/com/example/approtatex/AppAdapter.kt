package com.example.approtatex

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AppAdapter(private val items: List<AppInfo>) : RecyclerView.Adapter<AppAdapter.VH>() {
    
    // Menyimpan aplikasi yang dicentang SESUAI URUTAN KLIK
    private val selectedApps = mutableListOf<AppInfo>()

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        val check: CheckBox = view.findViewById(R.id.checkBox)
        val name: TextView = view.findViewById(R.id.tvAppName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.name.text = item.label
        holder.check.setOnCheckedChangeListener(null)
        holder.check.isChecked = selectedApps.contains(item)
        
        holder.check.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (!selectedApps.contains(item)) selectedApps.add(item)
            } else {
                selectedApps.remove(item)
            }
        }
        
        holder.itemView.setOnClickListener {
            holder.check.isChecked = !holder.check.isChecked
        }
    }

    override fun getItemCount() = items.size

    fun getSelectedApps(): List<AppInfo> = selectedApps
}