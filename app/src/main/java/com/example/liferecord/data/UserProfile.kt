package com.example.liferecord.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/**
 * 用户配置实体
 */
@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val id: Int = 1,  // 单用户，固定ID为1
    val birthDate: String,  // 出生日期 "yyyy-MM-dd"
    val expectedLifespan: Int = 80,  // 预期寿命（岁）
    val monthViewBackgroundImageUri: String? = null  // 月视图背景图URI
) {
    fun getBirthLocalDate(): LocalDate = LocalDate.parse(birthDate)

    fun getExpectedDeathDate(): LocalDate {
        return getBirthLocalDate().plusYears(expectedLifespan.toLong())
    }

    fun getTotalDays(): Int {
        return expectedLifespan * 365
    }

    companion object {
        fun default(): UserProfile {
            val birthDate = LocalDate.now().minusYears(25).toString()
            return UserProfile(birthDate = birthDate, expectedLifespan = 80, monthViewBackgroundImageUri = null)
        }
    }
}
