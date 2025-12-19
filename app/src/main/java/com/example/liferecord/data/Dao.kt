package com.example.liferecord.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * 每日记录 DAO
 */
@Dao
interface DayRecordDao {
    @Query("SELECT * FROM day_records WHERE date = :date LIMIT 1")
    suspend fun getRecord(date: String): DayRecord?

    @Query("SELECT * FROM day_records WHERE date >= :startDate AND date <= :endDate ORDER BY date")
    fun getRecordsInRange(startDate: String, endDate: String): Flow<List<DayRecord>>

    @Query("SELECT * FROM day_records ORDER BY date")
    fun getAllRecords(): Flow<List<DayRecord>>

    @Query("SELECT * FROM day_records ORDER BY date")
    suspend fun getAllRecordsOnce(): List<DayRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: DayRecord)

    @Update
    suspend fun updateRecord(record: DayRecord)

    @Query("DELETE FROM day_records WHERE date = :date")
    suspend fun deleteRecord(date: String)
}

/**
 * 用户配置 DAO
 */
@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfile)

    @Update
    suspend fun updateProfile(profile: UserProfile)
}
