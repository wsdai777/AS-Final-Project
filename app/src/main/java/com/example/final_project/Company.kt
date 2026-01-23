package com.example.final_project

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Company(
    val id: String = "",
    val name: String = "",
    val logoUrl: String = "",
    val description: String = "",
    val industry: String = "",
    val location: String = ""
) : Parcelable {
    companion object {
        fun getSampleCompanies() = listOf(
            Company("comp1", "Google", "https://logo.clearbit.com/google.com", "全球領先的搜尋引擎與人工智慧公司。", "軟體科技", "台北市"),
            Company("comp2", "TSMC", "https://logo.clearbit.com/tsmc.com", "全球規模最大的半導體製造代工廠。", "半導體", "新竹市"),
            Company("comp3", "Pinkoi", "https://logo.clearbit.com/pinkoi.com", "亞洲領先的設計商品購物網站。", "電子商務", "台北市")
        )
    }
}
