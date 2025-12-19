package com.example.liferecord.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.liferecord.data.ColorCategory
import com.example.liferecord.data.DayRecord
import java.time.LocalDate
import java.time.YearMonth

/**
 * 年视图 - 按月分组显示，性能优化版本（扁平化结构）
 */
@Composable
fun YearView(
    year: Int,
    records: List<DayRecord>,
    onDayClick: (LocalDate) -> Unit
) {
    // 提前计算所有数据，避免重复计算
    val recordsMap = remember(records) {
        records.associateBy { it.date }
    }

    LazyColumn(
        contentPadding = PaddingValues(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 直接在 LazyColumn 中渲染每个月
        items(12) { monthIndex ->
            val month = monthIndex + 1
            val yearMonth = YearMonth.of(year, month)

            MonthInYearView(
                yearMonth = yearMonth,
                recordsMap = recordsMap,
                onDayClick = onDayClick
            )
        }
    }
}

/**
 * 年视图中的单个月份（优化版，使用 Map 查找）
 */
@Composable
fun MonthInYearView(
    yearMonth: YearMonth,
    recordsMap: Map<String, DayRecord>,
    onDayClick: (LocalDate) -> Unit
) {
    val monthName = remember(yearMonth) {
        listOf(
            "一月", "二月", "三月", "四月", "五月", "六月",
            "七月", "八月", "九月", "十月", "十一月", "十二月"
        )[yearMonth.monthValue - 1]
    }

    val days = remember(yearMonth) {
        (1..yearMonth.lengthOfMonth()).map { yearMonth.atDay(it) }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = monthName,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            // 使用自定义布局，每行7个（一周）
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                days.chunked(7).forEach { weekDays ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        weekDays.forEach { date ->
                            val record = recordsMap[date.toString()]
                            YearDayCell(
                                date = date,
                                record = record,
                                onClick = { onDayClick(date) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        // 填充空白格子
                        repeat(7 - weekDays.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

/**
 * 年视图中的日期格子（优化版）
 */
@Composable
fun YearDayCell(
    date: LocalDate,
    record: DayRecord?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isToday = remember(date) { date == LocalDate.now() }
    val category = record?.colorCategory ?: ColorCategory.NONE
    val backgroundColor = remember(category) {
        Color(android.graphics.Color.parseColor(category.colorHex))
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(2.dp)
            )
            .then(
                if (isToday) {
                    Modifier.border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(2.dp)
                    )
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            fontSize = 7.sp,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
            color = if (category == ColorCategory.NONE) {
                Color.Black.copy(alpha = 0.6f)
            } else {
                Color.White
            }
        )
    }
}
