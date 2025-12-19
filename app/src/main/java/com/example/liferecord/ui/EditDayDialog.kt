package com.example.liferecord.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.liferecord.data.ColorCategory
import com.example.liferecord.data.DayRecord
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * 编辑日期对话框
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditDayDialog(
    date: LocalDate,
    record: DayRecord,
    onDismiss: () -> Unit,
    onSave: (ColorCategory, String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(record.colorCategory) }
    var note by remember { mutableStateOf(record.note) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)  // 使用屏幕高度的90%
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                // 标题
                Text(
                    text = date.format(DateTimeFormatter.ofPattern("yyyy年MM月dd日")),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // 颜色选择
                Text(
                    text = "心情/状态",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                ColorCategorySelector(
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 笔记输入
                Text(
                    text = "笔记",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),  // 占据剩余空间
                    placeholder = { Text("记录今天发生的事...") },
                    maxLines = Int.MAX_VALUE  // 支持无限行
                )

                Spacer(modifier = Modifier.height(24.dp))

                // 按钮
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("取消")
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = { onSave(selectedCategory, note) }
                    ) {
                        Text("保存")
                    }
                }
            }
        }
    }
}

/**
 * 颜色分类选择器
 */
@Composable
fun ColorCategorySelector(
    selectedCategory: ColorCategory,
    onCategorySelected: (ColorCategory) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        val categories = listOf(
            ColorCategory.GOOD,
            ColorCategory.NORMAL,
            ColorCategory.DOWN
        )

        categories.forEach { category ->
            ColorCategoryItem(
                category = category,
                isSelected = selectedCategory == category,
                onClick = { onCategorySelected(category) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

/**
 * 颜色分类项
 */
@Composable
fun ColorCategoryItem(
    category: ColorCategory,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = Color(android.graphics.Color.parseColor(category.colorHex))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = if (isSelected) backgroundColor.copy(alpha = 0.2f) else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 颜色块
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(
                    color = backgroundColor,
                    shape = RoundedCornerShape(6.dp)
                )
        )

        Spacer(modifier = Modifier.width(12.dp))

        // 文字
        Text(
            text = category.displayName,
            fontSize = 16.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )

        Spacer(modifier = Modifier.weight(1f))

        // 选中标记
        if (isSelected) {
            RadioButton(
                selected = true,
                onClick = null
            )
        }
    }
}
