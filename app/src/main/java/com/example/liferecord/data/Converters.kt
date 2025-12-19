package com.example.liferecord.data

import androidx.room.TypeConverter
import java.time.LocalDate

/**
 * Room 类型转换器
 */
class Converters {
    @TypeConverter
    fun fromColorCategory(value: ColorCategory): String {
        return value.name
    }

    @TypeConverter
    fun toColorCategory(value: String): ColorCategory {
        return try {
            ColorCategory.valueOf(value)
        } catch (e: IllegalArgumentException) {
            ColorCategory.NONE
        }
    }
}
