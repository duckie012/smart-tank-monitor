package com.smarttank.monitor.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.smarttank.monitor.data.local.entity.ReadingEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReadingAdapter(
    private var items: List<ReadingEntity> = emptyList()
) : RecyclerView.Adapter<ReadingAdapter.ViewHolder>() {

    private val dateFormat = SimpleDateFormat("MMM dd, HH:mm:ss", Locale.getDefault())

    fun submitList(newItems: List<ReadingEntity>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(
            android.R.layout.simple_list_item_2, parent, false
        )
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        val timeStr = dateFormat.format(Date(item.timestamp))
        holder.text1.text = "${item.waterLevelPercent}% (${item.volumeLitres.toInt()} L) — ${item.source}"
        holder.text2.text = "$timeStr | Distance: ${item.distanceCm} cm"
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val text1: TextView = view.findViewById(android.R.id.text1)
        val text2: TextView = view.findViewById(android.R.id.text2)
    }
}
