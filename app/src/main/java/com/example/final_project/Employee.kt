package com.example.final_project

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Employee(
    val id: String = "",
    val name: String = "",
    val photoUrl: String = "",
    val desiredPositions: List<String> = emptyList(), // 改為標籤化清單
    val skills: List<String> = emptyList(),
    val experience: String = "",
    val experienceCategory: String = "",
    val education: String = "",
    val educationType: String = "",
    val age: Int = 0
) : Parcelable {
    // 為了相容性保留 title 轉接邏輯，或在 MatchingFragment 處理
    val title: String get() = desiredPositions.joinToString(", ")
    
    companion object {
        fun getSampleEmployees() = listOf(
            Employee("emp1", "王小明", "https://i.pravatar.cc/150?u=emp1", listOf("Android 工程師", "Kotlin 開發者"), listOf("Kotlin", "MVVM", "Compose"), "5 年經驗", "三年以上", "學士", "公立", 28),
            Employee("emp2", "李曉華", "https://i.pravatar.cc/150?u=emp2", listOf("UI/UX 設計師", "產品設計"), listOf("Figma", "Sketch", "Prototyping"), "3 年經驗", "一～三年", "碩士", "私立", 25)
        )
    }
}
