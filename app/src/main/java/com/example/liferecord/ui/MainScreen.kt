package com.example.liferecord.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.liferecord.data.ColorCategory
import com.example.liferecord.data.DayRecord
import com.example.liferecord.data.ViewMode
import com.example.liferecord.viewmodel.MainViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.*

/**
 * 主屏幕
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel(),
    onSettingsClick: () -> Unit
) {
    val viewMode by viewModel.viewMode.collectAsState()
    val currentYearMonth by viewModel.currentYearMonth.collectAsState()
    val currentYear by viewModel.currentYear.collectAsState()
    val monthRecords by viewModel.monthRecords.collectAsState()
    val yearRecords by viewModel.yearRecords.collectAsState()
    val allRecords by viewModel.allRecords.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val editingDate by viewModel.editingDate.collectAsState()
    val editingRecord by viewModel.editingRecord.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when (viewMode) {
                            ViewMode.MONTH -> "${currentYearMonth.year}年 ${currentYearMonth.monthValue}月"
                            ViewMode.YEAR -> "${currentYear}年"
                            ViewMode.LIFETIME -> "人生视图"
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    // 视图切换按钮
                    IconButton(onClick = {
                        viewModel.switchViewMode(
                            when (viewMode) {
                                ViewMode.MONTH -> ViewMode.YEAR
                                ViewMode.YEAR -> ViewMode.LIFETIME
                                ViewMode.LIFETIME -> ViewMode.MONTH
                            }
                        )
                    }) {
                        Icon(
                            when (viewMode) {
                                ViewMode.MONTH -> Icons.Default.CalendarMonth
                                ViewMode.YEAR -> Icons.Default.DateRange
                                ViewMode.LIFETIME -> Icons.Default.CalendarViewDay
                            },
                            contentDescription = "切换视图"
                        )
                    }
                    IconButton(onClick = { viewModel.goToToday() }) {
                        Icon(Icons.Default.Today, contentDescription = "今天")
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, contentDescription = "设置")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // 导航栏（根据视图模式显示不同的导航）
            when (viewMode) {
                ViewMode.MONTH -> {
                    NavigationBar(
                        title = "${currentYearMonth.year}年 ${currentYearMonth.monthValue}月",
                        onPreviousClick = { viewModel.previousMonth() },
                        onNextClick = { viewModel.nextMonth() },
                        showYearButtons = true,
                        onPreviousYearClick = { viewModel.previousYear() },
                        onNextYearClick = { viewModel.nextYear() }
                    )
                }
                ViewMode.YEAR -> {
                    NavigationBar(
                        title = "${currentYear}年",
                        onPreviousClick = { viewModel.previousYear() },
                        onNextClick = { viewModel.nextYear() }
                    )
                }
                ViewMode.LIFETIME -> {
                    // 人生视图不需要导航
                }
            }

            // 根据视图模式显示不同的内容
            when (viewMode) {
                ViewMode.MONTH -> {
                    MonthView(
                        yearMonth = currentYearMonth,
                        records = monthRecords,
                        onDayClick = { date -> viewModel.openEditDialog(date) }
                    )
                }
                ViewMode.YEAR -> {
                    YearView(
                        year = currentYear,
                        records = yearRecords,
                        onDayClick = { date -> viewModel.openEditDialog(date) }
                    )
                }
                ViewMode.LIFETIME -> {
                    LifetimeView(
                        userProfile = userProfile,
                        records = allRecords,
                        onDayClick = { date -> viewModel.openEditDialog(date) }
                    )
                }
            }
        }
    }

    // 编辑对话框
    if (editingDate != null && editingRecord != null) {
        EditDayDialog(
            date = editingDate!!,
            record = editingRecord!!,
            onDismiss = { viewModel.closeEditDialog() },
            onSave = { category, note ->
                viewModel.saveRecord(editingDate!!, category, note)
            }
        )
    }
}

/**
 * 通用导航栏
 */
@Composable
fun NavigationBar(
    title: String,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    showYearButtons: Boolean = false,
    onPreviousYearClick: (() -> Unit)? = null,
    onNextYearClick: (() -> Unit)? = null
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPreviousClick) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "上一个")
            }

            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            IconButton(onClick = onNextClick) {
                Icon(Icons.Default.ChevronRight, contentDescription = "下一个")
            }
        }

        // 年份快速导航按钮
        if (showYearButtons && onPreviousYearClick != null && onNextYearClick != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 48.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onPreviousYearClick) {
                    Text("上一年", fontSize = 12.sp)
                }
                TextButton(onClick = onNextYearClick) {
                    Text("下一年", fontSize = 12.sp)
                }
            }
        }
    }
}

/**
 * 月份导航栏（保留用于兼容）
 */
@Composable
fun MonthNavigationBar(
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onPreviousClick) {
            Icon(Icons.Default.ChevronLeft, contentDescription = "上一月")
        }

        IconButton(onClick = onNextClick) {
            Icon(Icons.Default.ChevronRight, contentDescription = "下一月")
        }
    }
}

/**
 * 月视图
 */
@Composable
fun MonthView(
    yearMonth: YearMonth,
    records: List<DayRecord>,
    onDayClick: (LocalDate) -> Unit,
    viewModel: MainViewModel = viewModel()
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val backgroundImageUri = userProfile?.monthViewBackgroundImageUri

    val days = remember(yearMonth) {
        (1..yearMonth.lengthOfMonth()).map { yearMonth.atDay(it) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 背景图
        backgroundImageUri?.let { uri ->
            androidx.compose.foundation.Image(
                painter = coil.compose.rememberAsyncImagePainter(android.net.Uri.parse(uri)),
                contentDescription = "月视图背景",
                modifier = Modifier.fillMaxSize(),
                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                alpha = 0.3f
            )
        }

        // 日历网格
        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // 星期标题
            items(listOf("一", "二", "三", "四", "五", "六", "日")) { weekday ->
                Text(
                    text = weekday,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 添加空白格子使第一天对齐
            val firstDayOfWeek = yearMonth.atDay(1).dayOfWeek.value
            val blanks = if (firstDayOfWeek == 7) 0 else firstDayOfWeek
            items(blanks) {
                Box(modifier = Modifier.aspectRatio(1f))
            }

            // 日期格子
            items(days) { date ->
                val record = records.find { it.date == date.toString() }
                DayCell(
                    date = date,
                    record = record,
                    onClick = { onDayClick(date) }
                )
            }
        }
    }
}

/**
 * 日期格子
 */
@Composable
fun DayCell(
    date: LocalDate,
    record: DayRecord?,
    onClick: () -> Unit
) {
    val isToday = date == LocalDate.now()
    val category = record?.colorCategory ?: ColorCategory.NONE
    val backgroundColor = Color(android.graphics.Color.parseColor(category.colorHex))

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(8.dp)
            )
            .then(
                if (isToday) {
                    Modifier.border(
                        width = 3.dp,
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(8.dp)
                    )
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                fontSize = 16.sp,
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                color = if (category == ColorCategory.NONE) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    Color.White
                }
            )

            if (record?.note?.isNotEmpty() == true) {
                Text(
                    text = "•",
                    fontSize = 8.sp,
                    color = Color.White
                )
            }
        }
    }
}
