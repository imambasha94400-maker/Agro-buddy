package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.coroutines.flow.Flow

class SmartFarmConverters {
    @TypeConverter
    fun fromStringList(list: List<String>): String = list.joinToString(separator = "|")

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isBlank()) emptyList() else value.split("|").filter { it.isNotBlank() }
}

@Dao
interface SmartFarmDao {
    // Crop Plans
    @Query("SELECT * FROM crop_plans ORDER BY sowingDateEpochMs DESC")
    fun observeCropPlans(): Flow<List<CropPlan>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCropPlan(plan: CropPlan)

    @Query("UPDATE crop_plans SET completedStages = :stages, updatedAtEpochMs = :updatedAt WHERE id = :planId")
    suspend fun updateCropStages(planId: String, stages: List<String>, updatedAt: Long)

    @Query("DELETE FROM crop_plans WHERE id = :planId")
    suspend fun deleteCropPlan(planId: String)

    // Farm Khata
    @Query("SELECT * FROM khata_entries ORDER BY entryDateEpochMs DESC, createdAtEpochMs DESC")
    fun observeKhataEntries(): Flow<List<KhataEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKhataEntry(entry: KhataEntry)

    @Query("DELETE FROM khata_entries WHERE id = :entryId")
    suspend fun deleteKhataEntry(entryId: String)

    // Field Journal
    @Query("SELECT * FROM journal_entries ORDER BY createdAtEpochMs DESC")
    fun observeJournalEntries(): Flow<List<JournalEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntry(entry: JournalEntry)

    @Query("UPDATE journal_entries SET recoveryStatus = :status, updatedAtEpochMs = :updatedAt WHERE id = :entryId")
    suspend fun updateJournalRecoveryStatus(entryId: String, status: String, updatedAt: Long)

    @Query("DELETE FROM journal_entries WHERE id = :entryId")
    suspend fun deleteJournalEntry(entryId: String)

    // Livestock Care
    @Query("SELECT * FROM livestock_records ORDER BY nextVaccineDueEpochMs ASC")
    fun observeLivestock(): Flow<List<LivestockRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLivestock(record: LivestockRecord)

    @Query(
        "UPDATE livestock_records SET lastVaccineName = :vaccineName, nextVaccineDueEpochMs = :nextDueEpochMs, updatedAtEpochMs = :updatedAt WHERE id = :animalId"
    )
    suspend fun updateLivestockVaccination(
        animalId: String,
        vaccineName: String,
        nextDueEpochMs: Long,
        updatedAt: Long
    )

    @Query("DELETE FROM livestock_records WHERE id = :animalId")
    suspend fun deleteLivestock(animalId: String)

    // Community Board
    @Query("SELECT * FROM community_posts WHERE status = 'ACTIVE' ORDER BY createdAtEpochMs DESC")
    fun observeAllActiveCommunityPosts(): Flow<List<CommunityPost>>

    @Query("SELECT * FROM community_posts WHERE status = 'ACTIVE' AND district = :district ORDER BY createdAtEpochMs DESC")
    fun observeDistrictCommunityPosts(district: String): Flow<List<CommunityPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityPost(post: CommunityPost)

    @Query("UPDATE community_posts SET status = 'CLOSED', updatedAtEpochMs = :updatedAt WHERE id = :postId")
    suspend fun closeCommunityPost(postId: String, updatedAt: Long)

    @Query("DELETE FROM community_posts WHERE id = :postId")
    suspend fun deleteCommunityPost(postId: String)

    // Kisan Scheme Release Reminders
    @Query("SELECT * FROM scheme_reminders ORDER BY isCompleted ASC, remindAtEpochMs ASC")
    fun observeSchemeReminders(): Flow<List<SchemeReminder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchemeReminder(reminder: SchemeReminder)

    @Query("UPDATE scheme_reminders SET isCompleted = :completed WHERE id = :reminderId")
    suspend fun updateSchemeReminderCompleted(reminderId: String, completed: Boolean)

    @Query("DELETE FROM scheme_reminders WHERE id = :reminderId")
    suspend fun deleteSchemeReminder(reminderId: String)
}

@Database(
    entities = [
        CropPlan::class,
        KhataEntry::class,
        JournalEntry::class,
        LivestockRecord::class,
        CommunityPost::class,
        SchemeReminder::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(SmartFarmConverters::class)
abstract class SmartFarmDatabase : RoomDatabase() {
    abstract fun smartFarmDao(): SmartFarmDao

    companion object {
        @Volatile
        private var instance: SmartFarmDatabase? = null

        fun getInstance(context: Context): SmartFarmDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SmartFarmDatabase::class.java,
                    "agro_buddy_smart_farm.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also {
                    instance = it
                }
            }
        }
    }
}
