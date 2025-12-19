package com.example.liferecord.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.liferecord.data.ExportFormat
import com.example.liferecord.data.UserProfile
import com.example.liferecord.viewmodel.ExportState
import com.example.liferecord.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * 设置页面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel = viewModel(),
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val userProfile by viewModel.userProfile.collectAsState()
    val exportState by viewModel.exportState.collectAsState()
    val importState by viewModel.importState.collectAsState()

    var birthDateText by remember { mutableStateOf("") }
    var expectedLifespanText by remember { mutableStateOf("") }
    var showExportDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }

    // 图片选择器
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            // 获取持久化权限
            context.contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            viewModel.updateMonthViewBackground(it.toString())
        }
    }

    // 文件选择器（用于导入）
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            coroutineScope.launch {
                viewModel.importRecords(it)
                showImportDialog = true
            }
        }
    }

    LaunchedEffect(userProfile) {
        userProfile?.let { profile ->
            birthDateText = profile.birthDate
            expectedLifespanText = profile.expectedLifespan.toString()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "个人信息",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // 出生日期
            OutlinedTextField(
                value = birthDateText,
                onValueChange = { birthDateText = it },
                label = { Text("出生日期") },
                placeholder = { Text("格式: 2000-01-01") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 预期寿命
            OutlinedTextField(
                value = expectedLifespanText,
                onValueChange = { expectedLifespanText = it },
                label = { Text("预期寿命（岁）") },
                placeholder = { Text("例如: 80") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // 统计信息
            userProfile?.let { profile ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "统计信息",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        val birthDate = profile.getBirthLocalDate()
                        val today = LocalDate.now()
                        val daysLived = java.time.temporal.ChronoUnit.DAYS.between(birthDate, today).toInt()
                        val totalDays = profile.getTotalDays()
                        val daysRemaining = totalDays - daysLived

                        StatRow("已经过去", "$daysLived 天")
                        StatRow("预计剩余", "$daysRemaining 天")
                        StatRow("预计总计", "$totalDays 天")
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // 保存按钮
            Button(
                onClick = {
                    try {
                        val birthDate = LocalDate.parse(birthDateText)
                        val lifespan = expectedLifespanText.toIntOrNull() ?: 80
                        viewModel.updateUserProfile(birthDate, lifespan)
                        onBackClick()
                    } catch (e: Exception) {
                        // 可以添加错误提示
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("保存设置")
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 月视图背景图设置
            Text(
                text = "月视图外观",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // 背景图预览和操作
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "背景图",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    userProfile?.monthViewBackgroundImageUri?.let { uri ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                        ) {
                            Image(
                                painter = rememberAsyncImagePainter(Uri.parse(uri)),
                                contentDescription = "背景图预览",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { imagePickerLauncher.launch("image/*") },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("更换图片")
                            }
                            OutlinedButton(
                                onClick = { viewModel.updateMonthViewBackground(null) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("删除")
                            }
                        }
                    } ?: run {
                        OutlinedButton(
                            onClick = { imagePickerLauncher.launch("image/*") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("选择背景图")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // 数据管理
            Text(
                text = "数据管理",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // 导入数据按钮
            OutlinedButton(
                onClick = { filePickerLauncher.launch("*/*") },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("导入记录")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 导出数据按钮
            OutlinedButton(
                onClick = { showExportDialog = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("导出记录")
            }
        }
    }

    // 导出对话框
    if (showExportDialog) {
        ExportDialog(
            onDismiss = {
                showExportDialog = false
                viewModel.resetExportState()
            },
            onExport = { format ->
                coroutineScope.launch {
                    val file = viewModel.exportRecords(format)
                    file?.let {
                        val shareIntent = viewModel.createShareIntent(it)
                        context.startActivity(Intent.createChooser(shareIntent, "导出记录"))
                    }
                }
            },
            exportState = exportState
        )
    }

    // 导入对话框
    if (showImportDialog) {
        ImportDialog(
            onDismiss = {
                showImportDialog = false
                viewModel.resetImportState()
            },
            importState = importState
        )
    }
}

/**
 * 导出对话框
 */
@Composable
fun ExportDialog(
    onDismiss: () -> Unit,
    onExport: (ExportFormat) -> Unit,
    exportState: ExportState
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("导出记录") },
        text = {
            Column {
                when (exportState) {
                    is ExportState.Idle -> {
                        Text("选择导出格式：")
                    }
                    is ExportState.Loading -> {
                        Column(
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("正在导出...")
                        }
                    }
                    is ExportState.Success -> {
                        Text("成功导出 ${exportState.recordCount} 条记录！")
                    }
                    is ExportState.Error -> {
                        Text("导出失败：${exportState.message}")
                    }
                }
            }
        },
        confirmButton = {
            when (exportState) {
                is ExportState.Idle -> {
                    Row {
                        TextButton(onClick = { onExport(ExportFormat.CSV) }) {
                            Text("CSV 格式")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = { onExport(ExportFormat.JSON) }) {
                            Text("JSON 格式")
                        }
                    }
                }
                is ExportState.Success, is ExportState.Error -> {
                    TextButton(onClick = onDismiss) {
                        Text("确定")
                    }
                }
                else -> {}
            }
        },
        dismissButton = {
            if (exportState is ExportState.Idle) {
                TextButton(onClick = onDismiss) {
                    Text("取消")
                }
            }
        }
    )
}

/**
 * 导入对话框
 */
@Composable
fun ImportDialog(
    onDismiss: () -> Unit,
    importState: com.example.liferecord.viewmodel.ImportState
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("导入记录") },
        text = {
            Column {
                when (importState) {
                    is com.example.liferecord.viewmodel.ImportState.Idle -> {
                        Text("请选择要导入的文件")
                    }
                    is com.example.liferecord.viewmodel.ImportState.Loading -> {
                        Column(
                            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("正在导入...")
                        }
                    }
                    is com.example.liferecord.viewmodel.ImportState.Success -> {
                        Text("成功导入 ${importState.recordCount} 条记录！")
                    }
                    is com.example.liferecord.viewmodel.ImportState.Error -> {
                        Text("导入失败：${importState.message}")
                    }
                }
            }
        },
        confirmButton = {
            when (importState) {
                is com.example.liferecord.viewmodel.ImportState.Success,
                is com.example.liferecord.viewmodel.ImportState.Error -> {
                    TextButton(onClick = onDismiss) {
                        Text("确定")
                    }
                }
                else -> {}
            }
        },
        dismissButton = {
            if (importState is com.example.liferecord.viewmodel.ImportState.Idle) {
                TextButton(onClick = onDismiss) {
                    Text("取消")
                }
            }
        }
    )
}

/**
 * 统计行
 */
@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
