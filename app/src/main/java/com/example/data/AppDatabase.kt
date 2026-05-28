package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

enum class HabitType { CHECKBOX, NUMERIC, VOLUME, DURATION, PAGES }

@Entity(tableName = "habit_categories")
data class HabitCategory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val colorHex: String = "9B59FF" // Default to AccentPurple
)

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val emoji: String,
    val colorHex: String,
    val type: HabitType,
    val targetValue: Float? = null,
    val unit: String? = null,
    val frequency: String,
    val scheduledDays: Int, // Mon-Sun bitmask
    val reminderEnabled: Boolean = false,
    val reminderHour: Int? = null,
    val reminderMinute: Int? = null,
    val xpReward: Int,
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
    val displayOrder: Int = 0,
    val categoryId: Int? = null
)

@Entity(
    tableName = "habit_logs",
    foreignKeys = [ForeignKey(entity = Habit::class, parentColumns = ["id"], childColumns = ["habitId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("habitId")]
)
data class HabitLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val habitId: Int,
    val date: String, // YYYY-MM-DD
    val valueAchieved: Float? = null,
    val isCompleted: Boolean,
    val xpEarned: Int,
    val note: String? = null
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val username: String,
    val avatarUri: String? = null,
    val totalXP: Int = 0,
    val currentLevel: Int = 1,
    val memberSince: Long = System.currentTimeMillis(),
    val streakCount: Int = 0
)

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE isArchived = 0 ORDER BY displayOrder ASC")
    fun getActiveHabits(): Flow<List<Habit>>
    
    @Query("SELECT * FROM habits WHERE id = :id")
    suspend fun getHabitById(id: Int): Habit?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: Habit): Long

    @Update
    suspend fun updateHabit(habit: Habit)

    @Delete
    suspend fun deleteHabit(habit: Habit)
    
    @Query("SELECT * FROM habit_logs WHERE date = :date")
    fun getLogsForDate(date: String): Flow<List<HabitLog>>
    
    @Query("SELECT * FROM habit_logs WHERE habitId = :habitId ORDER BY date DESC")
    fun getLogsForHabit(habitId: Int): Flow<List<HabitLog>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: HabitLog): Long
    
    @Query("SELECT * FROM habit_categories")
    fun getCategories(): Flow<List<HabitCategory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: HabitCategory): Long

    @Delete
    suspend fun deleteCategory(category: HabitCategory)
    
    @Query("SELECT * FROM user_profile LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>
    
    @Query("SELECT * FROM user_profile LIMIT 1")
    suspend fun getUserProfileSync(): UserProfile?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)
    
    @Update
    suspend fun updateUserProfile(profile: UserProfile)
}

@Database(entities = [Habit::class, HabitLog::class, UserProfile::class, HabitCategory::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
}
