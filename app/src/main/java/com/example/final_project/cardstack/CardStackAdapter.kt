package com.example.final_project.cardstack

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.final_project.R
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class CardStackAdapter(
    private var users: List<User> = emptyList(),
    private val onItemClick: (User) -> Unit = {}
) : RecyclerView.Adapter<CardStackAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return ViewHolder(inflater.inflate(R.layout.item_card, parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = users[position]
        
        // 綁定姓名
        holder.name.text = user.name
        
        // 綁定年齡
        if (user.age > 0) {
            holder.age.visibility = View.VISIBLE
            holder.age.text = "${user.age} 歲"
        } else {
            holder.age.visibility = View.GONE
        }
        
        // 綁定職位/地點 (Subtitle)
        holder.subtitle.text = user.subtitle

        // 綁定技能 (ChipGroup)
        holder.skillsGroup.removeAllViews()
        if (user.skills.isNotEmpty()) {
            holder.skillsGroup.visibility = View.VISIBLE
            user.skills.take(3).forEach { skill ->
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

        // 修正：支援加載 Base64 格式的圖片
        val imageUrl = user.imageUrl
        if (!imageUrl.isNullOrEmpty()) {
            if (imageUrl.length > 500) { // 簡單判斷是否為長字串 (Base64)
                try {
                    val decodedString = Base64.decode(imageUrl, Base64.DEFAULT)
                    val decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
                    holder.image.setImageBitmap(decodedByte)
                } catch (e: Exception) {
                    loadWithGlide(holder.image, imageUrl)
                }
            } else {
                loadWithGlide(holder.image, imageUrl)
            }
        } else {
            holder.image.setImageResource(R.drawable.ic_launcher_foreground)
        }
            
        holder.itemView.setOnClickListener { onItemClick(user) }
    }

    private fun loadWithGlide(imageView: ImageView, url: String) {
        Glide.with(imageView.context)
            .load(url)
            .placeholder(R.drawable.ic_launcher_foreground)
            .into(imageView)
    }

    override fun getItemCount(): Int = users.size

    fun setUsers(users: List<User>) {
        this.users = users
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.item_name)
        val age: TextView = view.findViewById(R.id.item_age)
        val subtitle: TextView = view.findViewById(R.id.item_city)
        val image: ImageView = view.findViewById(R.id.item_image)
        val skillsGroup: ChipGroup = view.findViewById(R.id.item_skills_group)
    }
}
