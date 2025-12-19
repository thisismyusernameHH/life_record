package com.example.liferecord.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.liferecord.data.ColorCategory
import com.example.liferecord.data.DayRecord
import com.example.liferecord.data.UserProfile
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * 人生视图 - 以天为单位显示（性能优化版，3年分页）
 * 从首次使用app开始到今天
 */
@Composable
fun LifetimeView(
    userProfile: UserProfile?,
    records: List<DayRecord>,
    onDayClick: (LocalDate) -> Unit
) {
    val today = LocalDate.now()

    // 计算起始日期：从最早的记录日期开始，如果没有记录则从今天开始
    val startDate = remember(records) {
        if (records.isEmpty()) {
            today
        } else {
            records.map { LocalDate.parse(it.date) }.minOrNull() ?: today
        }
    }

    // 结束日期就是今天
    val endDate = today

    // 计算总年份
    val allYears = remember(startDate, endDate) {
        (startDate.year..endDate.year).toList()
    }

    // 分页状态，每页显示3年
    var currentPage by remember { mutableStateOf(0) }
    val yearsPerPage = 3
    val totalPages = remember(allYears.size) {
        (allYears.size + yearsPerPage - 1) / yearsPerPage
    }

    // 当前页的年份
    val currentPageYears = remember(currentPage, allYears) {
        val startIndex = currentPage * yearsPerPage
        val endIndex = minOf(startIndex + yearsPerPage, allYears.size)
        allYears.subList(startIndex, endIndex)
    }

    // 创建记录的Map以提高查找性能
    val recordsMap = remember(records) {
        records.associateBy { it.date }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // 分页导航
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { if (currentPage > 0) currentPage-- },
                enabled = currentPage > 0
            ) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "上一页")
            }

            Text(
                text = "${currentPageYears.first()} - ${currentPageYears.last()}年 (${currentPage + 1}/${totalPages}页)",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            IconButton(
                onClick = { if (currentPage < totalPages - 1) currentPage++ },
                enabled = currentPage < totalPages - 1
            ) {
                Icon(Icons.Default.ChevronRight, contentDescription = "下一页")
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // 统计信息
            item(key = "stats") {
                LifetimeStatsSimple(
                    startDate = startDate,
                    endDate = endDate
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 每年一行，使用 items 进行懒加载
            items(
                items = currentPageYears,
                key = { it }
            ) { year ->
                YearRowByDay(
                    year = year,
                    startDate = startDate,
                    endDate = endDate,
                    today = today,
                    recordsMap = recordsMap,
                    onDayClick = onDayClick
                )
            }
        }
    }
}

/**
 * 简化的统计信息（基于使用天数）
 */
@Composable
fun LifetimeStatsSimple(
    startDate: LocalDate,
    endDate: LocalDate
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            val totalDays = ChronoUnit.DAYS.between(startDate, endDate).toInt() + 1

            Text(
                text = "使用统计",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatItem("开始日期", startDate.toString())
                StatItem("使用天数", "$totalDays 天")
            }
        }
    }
}

/**
 * 人生统计信息
 */
@Composable
fun LifetimeStats(
    birthDate: LocalDate,
    expectedDeathDate: LocalDate,
    today: LocalDate
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            val daysLived = ChronoUnit.DAYS.between(birthDate, today).toInt()
            val totalDays = ChronoUnit.DAYS.between(birthDate, expectedDeathDate).toInt()
            val daysRemaining = totalDays - daysLived
            val percentage = (daysLived.toFloat() / totalDays * 100).toInt()

            Text(
                text = "人生进度：$percentage%",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = daysLived.toFloat() / totalDays,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp),
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatItem("已过", "$daysLived 天")
                StatItem("剩余", "$daysRemaining 天")
                StatItem("总计", "$totalDays 天")
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/**
 * 一年的行（以天为单位，分成多行显示）- 优化版
 */
@Composable
fun YearRowByDay(
    year: Int,
    startDate: LocalDate,
    endDate: LocalDate,
    today: LocalDate,
    recordsMap: Map<String, DayRecord>,
    onDayClick: (LocalDate) -> Unit
) {
    val yearStartDate = remember(year, startDate) {
        maxOf(LocalDate.of(year, 1, 1), startDate)
    }
    val yearEndDate = remember(year, endDate) {
        minOf(LocalDate.of(year, 12, 31), endDate)
    }

    val isCurrentYear = year == today.year

    // 计算这一年的所有天
    val days = remember(yearStartDate, yearEndDate) {
        val daysList = mutableListOf<LocalDate>()
        var currentDate = yearStartDate
        while (!currentDate.isAfter(yearEndDate)) {
            daysList.add(currentDate)
            currentDate = currentDate.plusDays(1)
        }
        daysList
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        // 年份标签
        Text(
            text = "${year}年",
            fontSize = 11.sp,
            fontWeight = if (isCurrentYear) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
            color = if (isCurrentYear) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        )

        // 将天分成多行显示，每行30天
        days.chunked(30).forEach { rowDays ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                rowDays.forEach { date ->
                    DayCell(
                        date = date,
                        record = recordsMap[date.toString()],
                        onClick = { onDayClick(date) },
                        isToday = date == today
                    )
                }
            }
        }
    }
}

/**
 * 一年的行（52周，分成多行显示）- 优化版
 */
@Composable
fun YearRow(
    year: Int,
    birthDate: LocalDate,
    expectedDeathDate: LocalDate,
    today: LocalDate,
    recordsMap: Map<String, DayRecord>,
    onDayClick: (LocalDate) -> Unit
) {
    val startDate = remember(year, birthDate) {
        maxOf(LocalDate.of(year, 1, 1), birthDate)
    }
    val endDate = remember(year, expectedDeathDate) {
        minOf(LocalDate.of(year, 12, 31), expectedDeathDate)
    }

    val isCurrentYear = year == today.year
    val isPast = year < today.year

    // 计算所有周
    val weeks = remember(startDate, endDate) {
        (0 until 52).mapNotNull { week ->
            val weekStartDate = startDate.plusWeeks(week.toLong())
            if (!weekStartDate.isAfter(endDate)) weekStartDate else null
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        // 年份标签
        Text(
            text = "${year}年",
            fontSize = 11.sp,
            fontWeight = if (isCurrentYear) FontWeight.Bold else FontWeight.Normal,
            modifier = Modifier.padding(start = 4.dp, bottom = 2.dp),
            color = when {
                isCurrentYear -> MaterialTheme.colorScheme.primary
                isPast -> MaterialTheme.colorScheme.onSurface
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
        )

        // 将周分成多行显示，每行13周（约一个季度）
        weeks.chunked(13).forEach { rowWeeks ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                rowWeeks.forEach { weekStartDate ->
                    WeekCell(
                        startDate = weekStartDate,
                        endDate = endDate,
                        today = today,
                        recordsMap = recordsMap,
                        onDayClick = onDayClick
                    )
                }
            }
        }
    }
}

/**
 * 天格子（代表一天的小格子）- 优化版
 */
@Composable
fun DayCell(
    date: LocalDate,
    record: DayRecord?,
    onClick: () -> Unit,
    isToday: Boolean
) {
    val category = record?.colorCategory ?: ColorCategory.NONE
    val backgroundColor = remember(category) {
        Color(android.graphics.Color.parseColor(category.colorHex))
    }

    Box(
        modifier = Modifier
            .size(4.dp)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(0.5.dp)
            )
            .then(
                if (isToday) {
                    Modifier.border(
                        width = 0.5.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(0.5.dp)
                    )
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
    )
}

/**
 * 周格子（代表一周的小格子）- 优化版
 */
@Composable
fun WeekCell(
    startDate: LocalDate,
    endDate: LocalDate,
    today: LocalDate,
    recordsMap: Map<String, DayRecord>,
    onDayClick: (LocalDate) -> Unit
) {
    // 计算这一周的日期
    val weekDays = remember(startDate, endDate) {
        (0..6).mapNotNull { offset ->
            val date = startDate.plusDays(offset.toLong())
            if (date.isAfter(endDate)) null else date
        }
    }

    // 找出这周最常见的颜色（使用 Map 提高性能）
    val dominantColor = remember(weekDays, recordsMap) {
        weekDays
            .mapNotNull { date -> recordsMap[date.toString()]?.colorCategory }
            .groupingBy { it }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: ColorCategory.NONE
    }

    val backgroundColor = remember(dominantColor) {
        Color(android.graphics.Color.parseColor(dominantColor.colorHex))
    }

    val hasToday = remember(weekDays, today) {
        weekDays.contains(today)
    }

    Box(
        modifier = Modifier
            .size(6.dp)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(1.dp)
            )
            .then(
                if (hasToday) {
                    Modifier.border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(1.dp)
                    )
                } else {
                    Modifier
                }
            )
            .clickable {
                // 点击时打开这周的第一天
                onDayClick(startDate)
            },
        contentAlignment = Alignment.Center
    ) {
        // 移除白色小点，改用边框高亮
    }
}
