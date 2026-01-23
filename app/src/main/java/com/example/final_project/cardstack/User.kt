package com.example.final_project.cardstack

data class User(
    val id: String = "",            // 新增 ID 用於對應原始資料
    val name: String = "",
    val imageUrl: String = "",
    val age: Int = 0,
    val subtitle: String = "",
    val skills: List<String> = emptyList()
)
