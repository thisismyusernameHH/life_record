package com.example.liferecord.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * 导出格式
 */
enum class ExportFormat {
    CSV,
    JSON
}

/**
 * 导出服务
 */
class ExportService(private val context: Context) {

    /**
     * 导出所有记录
     */
    suspend fun exportRecords(
        records: List<DayRecord>,
        format: ExportFormat
    ): File = withContext(Dispatchers.IO) {
        val sortedRecords = records.sortedBy { it.date }

        when (format) {
            ExportFormat.CSV -> exportToCsv(sortedRecords)
            ExportFormat.JSON -> exportToJson(sortedRecords)
        }
    }

    /**
     * 导入记录
     */
    suspend fun importRecords(uri: Uri): List<DayRecord> = withContext(Dispatchers.IO) {
        val fileName = uri.path?.substringAfterLast('/') ?: ""

        when {
            fileName.endsWith(".csv", ignoreCase = true) -> importFromCsv(uri)
            fileName.endsWith(".json", ignoreCase = true) -> importFromJson(uri)
            else -> throw IllegalArgumentException("不支持的文件格式")
        }
    }

    /**
     * 导出为 CSV 格式
     */
    private fun exportToCsv(records: List<DayRecord>): File {
        val fileName = "life_records_${getCurrentDateString()}.csv"
        val file = File(context.cacheDir, fileName)

        file.bufferedWriter().use { writer ->
            // 写入 CSV 头部（添加 BOM 以支持 Excel 正确显示中文）
            writer.write("\uFEFF")
            writer.write("日期,星期,心情/状态,笔记\n")

            // 写入数据
            records.forEach { record ->
                val date = LocalDate.parse(record.date)
                val dayOfWeek = getDayOfWeekChinese(date)
                val category = record.colorCategory.displayName
                val note = escapeCsvField(record.note)

                writer.write("${record.date},$dayOfWeek,$category,\"$note\"\n")
            }
        }

        return file
    }

    /**
     * 从 CSV 导入
     */
    private fun importFromCsv(uri: Uri): List<DayRecord> {
        val records = mutableListOf<DayRecord>()

        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                // 跳过 BOM 和标题行
                var line = reader.readLine()
                if (line?.startsWith("\uFEFF") == true) {
                    line = line.substring(1)
                }
                // 跳过标题行
                if (line?.startsWith("日期") == true) {
                    line = reader.readLine()
                }

                // 读取数据行
                while (line != null) {
                    try {
                        val parts = parseCsvLine(line)
                        if (parts.size >= 3) {
                            val date = parts[0].trim()
                            val categoryName = parts[2].trim()
                            val note = if (parts.size >= 4) parts[3].trim() else ""

                            val category = parseCategoryName(categoryName)
                            records.add(DayRecord(date, category, note))
                        }
                    } catch (e: Exception) {
                        // 跳过无法解析的行
                    }
                    line = reader.readLine()
                }
            }
        }

        return records
    }

    /**
     * 导出为 JSON 格式
     */
    private fun exportToJson(records: List<DayRecord>): File {
        val fileName = "life_records_${getCurrentDateString()}.json"
        val file = File(context.cacheDir, fileName)

        val jsonArray = JSONArray()
        records.forEach { record ->
            val date = LocalDate.parse(record.date)
            val jsonObject = JSONObject().apply {
                put("date", record.date)
                put("dayOfWeek", getDayOfWeekChinese(date))
                put("category", record.colorCategory.displayName)
                put("categoryColor", record.colorCategory.colorHex)
                put("note", record.note)
            }
            jsonArray.put(jsonObject)
        }

        val result = JSONObject().apply {
            put("exportDate", LocalDate.now().toString())
            put("totalRecords", records.size)
            put("records", jsonArray)
        }

        file.bufferedWriter().use { writer ->
            writer.write(result.toString(2)) // 格式化缩进
        }

        return file
    }

    /**
     * 从 JSON 导入
     */
    private fun importFromJson(uri: Uri): List<DayRecord> {
        val records = mutableListOf<DayRecord>()

        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            val jsonString = inputStream.bufferedReader().use { it.readText() }
            val jsonObject = JSONObject(jsonString)
            val jsonArray = jsonObject.getJSONArray("records")

            for (i in 0 until jsonArray.length()) {
                try {
                    val item = jsonArray.getJSONObject(i)
                    val date = item.getString("date")
                    val categoryName = item.getString("category")
                    val note = item.optString("note", "")

                    val category = parseCategoryName(categoryName)
                    records.add(DayRecord(date, category, note))
                } catch (e: Exception) {
                    // 跳过无法解析的记录
                }
            }
        }

        return records
    }

    /**
     * 解析 CSV 行（处理引号内的逗号）
     */
    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false

        for (i in line.indices) {
            val char = line[i]
            when {
                char == '"' && (i + 1 < line.length && line[i + 1] == '"') -> {
                    // 双引号转义
                    current.append('"')
                    // 跳过下一个引号
                }
                char == '"' -> {
                    inQuotes = !inQuotes
                }
                char == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current = StringBuilder()
                }
                else -> {
                    current.append(char)
                }
            }
        }
        result.add(current.toString())

        return result
    }

    /**
     * 解析分类名称
     */
    private fun parseCategoryName(name: String): ColorCategory {
        return when (name.trim()) {
            "不错" -> ColorCategory.GOOD
            "普通" -> ColorCategory.NORMAL
            "低落" -> ColorCategory.DOWN
            else -> ColorCategory.NONE
        }
    }

    /**
     * 创建分享 Intent
     */
    fun createShareIntent(file: File): Intent {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        return Intent(Intent.ACTION_SEND).apply {
            type = when {
                file.name.endsWith(".csv") -> "text/csv"
                file.name.endsWith(".json") -> "application/json"
                else -> "application/octet-stream"
            }
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "人生日历记录")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    /**
     * 获取当前日期字符串（用于文件名）
     */
    private fun getCurrentDateString(): String {
        return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
    }

    /**
     * 获取中文星期
     */
    private fun getDayOfWeekChinese(date: LocalDate): String {
        return when (date.dayOfWeek.value) {
            1 -> "星期一"
            2 -> "星期二"
            3 -> "星期三"
            4 -> "星期四"
            5 -> "星期五"
            6 -> "星期六"
            7 -> "星期日"
            else -> ""
        }
    }

    /**
     * 转义 CSV 字段中的特殊字符
     */
    private fun escapeCsvField(field: String): String {
        return field.replace("\"", "\"\"")
    }
}
