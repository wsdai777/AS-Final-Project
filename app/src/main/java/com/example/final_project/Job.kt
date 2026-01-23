package com.example.final_project

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Job(
    var id: String = "",
    val title: String = "",
    val description: String = "",
    val salary: String = "",
    val city: String = "",
    val skills: List<String> = emptyList(),
    val benefits: List<String> = emptyList(),
    val companyId: String = "",
    val companyName: String = "",
    val logoUrl: String = "",
    val companyDescription: String = "" // 新增公司簡介欄位
) : Parcelable {
    companion object {
        fun getSampleJobs() = listOf(
            Job("job1", "Android 工程師", "負責開發高品質的 Android 應用程式。", "100k - 150k", "台北市", listOf("Kotlin", "Java", "Android SDK"), listOf("零食櫃", "彈性工時"), "comp1", "Google", "https://logo.clearbit.com/google.com", "全球領先的科技公司，致力於整理全球資訊。"),
            Job("job2", "製程工程師", "優化半導體製造流程。", "80k - 120k", "新竹市", listOf("化學工程", "材料科學"), listOf("員工認股", "分紅"), "comp2", "TSMC", "https://logo.clearbit.com/tsmc.com", "全球最大的積體電路製造服務公司。"),
            Job("job3", "UI/UX 設計師", "打造極致的使用者體驗與介面。", "60k - 90k", "台北市", listOf("Figma", "Adobe XD", "User Research"), listOf("遠端工作", "健康檢查"), "comp3", "Pinkoi", "https://logo.clearbit.com/pinkoi.com", "亞洲領先的設計購物網站，販售設計師商品。")
        )
    }
}
