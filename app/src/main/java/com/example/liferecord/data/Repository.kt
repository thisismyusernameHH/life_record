package com.example.liferecord.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * 数据仓库
 */
class Repository(
    val dayRecordDao: DayRecordDao,
    val userProfileDao: UserProfileDao
) {
    // 用户配置
    val userProfile: Flow<UserProfile?> = userProfileDao.getProfile()

    suspend fun getUserProfileOnce(): UserProfile? = userProfileDao.getProfileOnce()

    suspend fun saveUserProfile(profile: UserProfile) {
        userProfileDao.insertProfile(profile)
    }

    // 日记录
    suspend fun getRecord(date: LocalDate): DayRecord? {
        return dayRecordDao.getRecord(date.toString())
    }

    fun getRecordsInMonth(year: Int, month: Int): Flow<List<DayRecord>> {
        val startDate = LocalDate.of(year, month, 1)
        val endDate = startDate.plusMonths(1).minusDays(1)
        return dayRecordDao.getRecordsInRange(startDate.toString(), endDate.toString())
    }

    fun getAllRecords(): Flow<List<DayRecord>> {
        return dayRecordDao.getAllRecords()
    }

    suspend fun getAllRecordsOnce(): List<DayRecord> {
        return dayRecordDao.getAllRecordsOnce()
    }

    suspend fun saveRecord(record: DayRecord) {
        dayRecordDao.insertRecord(record)
    }

    suspend fun deleteRecord(date: LocalDate) {
        dayRecordDao.deleteRecord(date.toString())
    }
}
