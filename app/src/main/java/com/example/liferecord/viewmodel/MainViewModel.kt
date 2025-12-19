package com.example.liferecord.viewmodel

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.liferecord.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import java.time.YearMonth

/**
 * 主 ViewModel
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = Repository(
        database.dayRecordDao(),
        database.userProfileDao()
    )
    private val exportService = ExportService(application)

    // 视图模式
    private val _viewMode = MutableStateFlow(ViewMode.MONTH)
    val viewMode: StateFlow<ViewMode> = _viewMode.asStateFlow()

    // 当前显示的年月
    private val _currentYearMonth = MutableStateFlow(YearMonth.now())
    val currentYearMonth: StateFlow<YearMonth> = _currentYearMonth.asStateFlow()

    // 当前显示的年份
    private val _currentYear = MutableStateFlow(LocalDate.now().year)
    val currentYear: StateFlow<Int> = _currentYear.asStateFlow()

    // 用户配置
    val userProfile: StateFlow<UserProfile?> = repository.userProfile
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // 当前月份的记录
    val monthRecords: StateFlow<List<DayRecord>> = currentYearMonth
        .flatMapLatest { yearMonth ->
            repository.getRecordsInMonth(yearMonth.year, yearMonth.monthValue)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // 当前年份的记录
    val yearRecords: StateFlow<List<DayRecord>> = currentYear
        .flatMapLatest { year ->
            val startDate = LocalDate.of(year, 1, 1)
            val endDate = LocalDate.of(year, 12, 31)
            repository.dayRecordDao.getRecordsInRange(startDate.toString(), endDate.toString())
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // 所有记录（人生视图）
    val allRecords: StateFlow<List<DayRecord>> = repository.getAllRecords()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // 编辑对话框状态
    private val _editingDate = MutableStateFlow<LocalDate?>(null)
    val editingDate: StateFlow<LocalDate?> = _editingDate.asStateFlow()

    private val _editingRecord = MutableStateFlow<DayRecord?>(null)
    val editingRecord: StateFlow<DayRecord?> = _editingRecord.asStateFlow()

    init {
        // 初始化用户配置
        viewModelScope.launch {
            if (repository.getUserProfileOnce() == null) {
                repository.saveUserProfile(UserProfile.default())
            }

            // 自动填充历史空白日期
            autoFillHistoryBlanks()
        }
    }

    // 切换视图模式
    fun switchViewMode(mode: ViewMode) {
        _viewMode.value = mode
    }

    // 切换到上一月
    fun previousMonth() {
        _currentYearMonth.value = _currentYearMonth.value.minusMonths(1)
    }

    // 切换到下一月
    fun nextMonth() {
        _currentYearMonth.value = _currentYearMonth.value.plusMonths(1)
    }

    // 切换到上一年
    fun previousYear() {
        when (_viewMode.value) {
            ViewMode.YEAR -> _currentYear.value -= 1
            ViewMode.MONTH -> _currentYearMonth.value = _currentYearMonth.value.minusYears(1)
            else -> {}
        }
    }

    // 切换到下一年
    fun nextYear() {
        when (_viewMode.value) {
            ViewMode.YEAR -> _currentYear.value += 1
            ViewMode.MONTH -> _currentYearMonth.value = _currentYearMonth.value.plusYears(1)
            else -> {}
        }
    }

    // 跳转到今天所在月份
    fun goToToday() {
        _currentYearMonth.value = YearMonth.now()
        _currentYear.value = LocalDate.now().year
    }

    // 打开编辑对话框
    fun openEditDialog(date: LocalDate) {
        _editingDate.value = date
        viewModelScope.launch {
            val record = repository.getRecord(date) ?: DayRecord.fromLocalDate(date)
            _editingRecord.value = record
        }
    }

    // 关闭编辑对话框
    fun closeEditDialog() {
        _editingDate.value = null
        _editingRecord.value = null
    }

    // 保存记录
    fun saveRecord(date: LocalDate, category: ColorCategory, note: String) {
        viewModelScope.launch {
            val record = DayRecord.fromLocalDate(date, category, note)
            repository.saveRecord(record)
            closeEditDialog()
        }
    }

    // 快速标记颜色（不打开对话框）
    fun quickMarkColor(date: LocalDate, category: ColorCategory) {
        viewModelScope.launch {
            val existingRecord = repository.getRecord(date)
            val record = if (existingRecord != null) {
                existingRecord.copy(colorCategory = category)
            } else {
                DayRecord.fromLocalDate(date, category, "")
            }
            repository.saveRecord(record)
        }
    }

    // 更新用户配置
    fun updateUserProfile(birthDate: LocalDate, expectedLifespan: Int) {
        viewModelScope.launch {
            val currentProfile = repository.getUserProfileOnce()
            val profile = UserProfile(
                birthDate = birthDate.toString(),
                expectedLifespan = expectedLifespan,
                monthViewBackgroundImageUri = currentProfile?.monthViewBackgroundImageUri
            )
            repository.saveUserProfile(profile)
        }
    }

    // 更新月视图背景图
    fun updateMonthViewBackground(imageUri: String?) {
        viewModelScope.launch {
            val currentProfile = repository.getUserProfileOnce()
            if (currentProfile != null) {
                val updatedProfile = currentProfile.copy(monthViewBackgroundImageUri = imageUri)
                repository.saveUserProfile(updatedProfile)
            }
        }
    }

    // 获取月份中的所有日期
    fun getDaysInMonth(yearMonth: YearMonth): List<LocalDate> {
        val firstDay = yearMonth.atDay(1)
        val lastDay = yearMonth.atEndOfMonth()
        return (1..lastDay.dayOfMonth).map { yearMonth.atDay(it) }
    }

    // 根据日期获取记录
    fun getRecordForDate(date: LocalDate, records: List<DayRecord>): DayRecord? {
        return records.find { it.date == date.toString() }
    }

    // 导出状态
    private val _exportState = MutableStateFlow<ExportState>(ExportState.Idle)
    val exportState: StateFlow<ExportState> = _exportState.asStateFlow()

    // 导入状态
    private val _importState = MutableStateFlow<ImportState>(ImportState.Idle)
    val importState: StateFlow<ImportState> = _importState.asStateFlow()

    /**
     * 导出所有有记录的数据
     */
    suspend fun exportRecords(format: ExportFormat): File? {
        return try {
            _exportState.value = ExportState.Loading

            // 获取所有有记录的数据（过滤掉空记录）
            val allRecords = repository.getAllRecordsOnce()
                .filter { it.colorCategory != ColorCategory.NONE || it.note.isNotEmpty() }

            if (allRecords.isEmpty()) {
                _exportState.value = ExportState.Error("没有可导出的记录")
                return null
            }

            val file = exportService.exportRecords(allRecords, format)
            _exportState.value = ExportState.Success(allRecords.size)
            file
        } catch (e: Exception) {
            _exportState.value = ExportState.Error(e.message ?: "导出失败")
            null
        }
    }

    /**
     * 导入记录
     */
    suspend fun importRecords(uri: android.net.Uri): Int {
        return try {
            _importState.value = ImportState.Loading

            val records = exportService.importRecords(uri)

            if (records.isEmpty()) {
                _importState.value = ImportState.Error("文件中没有可导入的记录")
                return 0
            }

            // 保存所有导入的记录
            var importedCount = 0
            records.forEach { record ->
                try {
                    repository.saveRecord(record)
                    importedCount++
                } catch (e: Exception) {
                    // 跳过无法保存的记录
                }
            }

            _importState.value = ImportState.Success(importedCount)
            importedCount
        } catch (e: Exception) {
            _importState.value = ImportState.Error(e.message ?: "导入失败")
            0
        }
    }

    /**
     * 创建分享 Intent
     */
    fun createShareIntent(file: File): Intent {
        return exportService.createShareIntent(file)
    }

    /**
     * 重置导出状态
     */
    fun resetExportState() {
        _exportState.value = ExportState.Idle
    }

    /**
     * 重置导入状态
     */
    fun resetImportState() {
        _importState.value = ImportState.Idle
    }

    /**
     * 自动填充历史空白日期
     * 从最后一次有记录的日期到昨天之间，填充所有未记录的日期为"普通"
     * 如果是首次使用（没有任何记录），不做任何处理
     * 边界情况处理：如果某一天记录了内容但没有标注心情，自动置为普通
     */
    private suspend fun autoFillHistoryBlanks(): Int {
        // 获取所有已有的记录
        val existingRecords = repository.getAllRecordsOnce()

        // 如果没有任何记录（首次使用），不需要填充
        if (existingRecords.isEmpty()) {
            return 0
        }

        var updatedCount = 0

        // 第一步：处理已有记录中有note但colorCategory为NONE的情况
        existingRecords.forEach { record ->
            if (record.note.isNotEmpty() && record.colorCategory == ColorCategory.NONE) {
                val updatedRecord = record.copy(colorCategory = ColorCategory.NORMAL)
                repository.saveRecord(updatedRecord)
                updatedCount++
            }
        }

        // 找到最后一次记录的日期（最新的记录）
        val lastRecordDate = existingRecords
            .map { LocalDate.parse(it.date) }
            .maxOrNull() ?: return updatedCount

        val yesterday = LocalDate.now().minusDays(1)

        // 如果最后记录日期就是昨天或更晚，不需要填充
        if (!lastRecordDate.isBefore(yesterday)) {
            return updatedCount
        }

        val existingDates = existingRecords.map { it.date }.toSet()

        // 第二步：生成所有需要填充的日期（从最后记录日期的下一天到昨天）
        var currentDate = lastRecordDate.plusDays(1)
        val recordsToAdd = mutableListOf<DayRecord>()

        while (!currentDate.isAfter(yesterday)) {
            if (!existingDates.contains(currentDate.toString())) {
                // 创建自动记录
                recordsToAdd.add(
                    DayRecord.fromLocalDate(
                        date = currentDate,
                        category = ColorCategory.NORMAL,
                        note = "自动记录，似乎无事发生...."
                    )
                )
            }
            currentDate = currentDate.plusDays(1)
        }

        // 批量保存记录
        recordsToAdd.forEach { record ->
            repository.saveRecord(record)
        }

        return updatedCount + recordsToAdd.size
    }
}

/**
 * 导出状态
 */
sealed class ExportState {
    object Idle : ExportState()
    object Loading : ExportState()
    data class Success(val recordCount: Int) : ExportState()
    data class Error(val message: String) : ExportState()
}

/**
 * 导入状态
 */
sealed class ImportState {
    object Idle : ImportState()
    object Loading : ImportState()
    data class Success(val recordCount: Int) : ImportState()
    data class Error(val message: String) : ImportState()
}
