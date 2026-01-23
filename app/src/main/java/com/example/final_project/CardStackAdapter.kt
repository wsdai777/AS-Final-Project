package com.example.final_project

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

data class UserItem(
    val id: String = "",        // 唯一 ID (員工 UID 或 職缺 ID)
    val ownerId: String = "",   // 擁有者的 UID
    val title: String = "",     // 顯示在第一行 (姓名)
    val subtitle: String = "",  // 顯示在第二行 (職位名稱)
    val imageUrl: String? = null,
    val type: String = "employee", // "employee" 或 "job"
    val age: Int = 0,           // 新增：年齡
    val skills: List<String> = emptyList() // 新增：技能
)

class CardStackAdapter(
    private var items: List<UserItem> = emptyList(),
    private val onItemClick: (UserItem) -> Unit
) : RecyclerView.Adapter<CardStackAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.title.text = item.title
        holder.subtitle.text = item.subtitle

        // 處理年齡顯示
        if (item.type == "employee" && item.age > 0) {
            holder.ageText.visibility = View.VISIBLE
            holder.ageText.text = "${item.age} 歲"
        } else {
            holder.ageText.visibility = View.GONE
        }

        // 處理技能 ChipGroup
        holder.skillsGroup.removeAllViews()
        if (item.skills.isNotEmpty()) {
            holder.skillsGroup.visibility = View.VISIBLE
            // 最多顯示 3 個技能以免過於擁擠
            item.skills.take(3).forEach { skill ->
                val chip = Chip(holder.itemView.context).apply {
                    text = skill
                    textSize = 10f
                    chipMinHeight = 24f
                    isClickable = false
                    setEnsureMinTouchTargetSize(false)
                }
                holder.skillsGroup.addView(chip)
            }
        } else {
            holder.skillsGroup.visibility = View.GONE
        }

        Glide.with(holder.image)
            .load(item.imageUrl)
            .placeholder(R.drawable.ic_launcher_foreground)
            .into(holder.image)

        holder.itemView.setOnClickListener { onItemClick(item) }
    }

    override fun getItemCount(): Int = items.size

    fun setItems(newItems: List<UserItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val image: ImageView = view.findViewById(R.id.item_image)
        val title: TextView = view.findViewById(R.id.item_name)
        val subtitle: TextView = view.findViewById(R.id.item_city)
        val ageText: TextView = view.findViewById(R.id.item_age) // 需要在 XML 中新增
        val skillsGroup: ChipGroup = view.findViewById(R.id.item_skills_group) // 需要在 XML 中新增
    }
}
