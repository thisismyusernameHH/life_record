package com.example.liferecord.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * 颜色分类枚举
 */
enum class ColorCategory(val displayName: String, val colorHex: String) {
    GOOD("不错", "#FFB3BA"),        // 浅红色
    NORMAL("普通", "#BAE1FF"),      // 淡蓝色
    DOWN("低落", "#4A4A4A"),        // 深灰色/黑色
    NONE("未记录", "#E0E0E0")       // 浅灰色
}

/**
 * 每日记录实体
 */
@Entity(tableName = "day_records")
data class DayRecord(
    @PrimaryKey
    val date: String,  // 格式: "yyyy-MM-dd"
    val colorCategory: ColorCategory = ColorCategory.NONE,
    val note: String = ""
) {
    fun toLocalDate(): LocalDate = LocalDate.parse(date)

    companion object {
        fun fromLocalDate(date: LocalDate, category: ColorCategory = ColorCategory.NONE, note: String = ""): DayRecord {
            return DayRecord(date.toString(), category, note)
        }
    }
}
