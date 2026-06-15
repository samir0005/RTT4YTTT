package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CRMDao {
    // UserProfiles
    @Query("SELECT * FROM user_profiles")
    fun getAllUserProfilesFlow(): Flow<List<UserProfile>>

    @Query("SELECT * FROM user_profiles")
    suspend fun getAllUserProfiles(): List<UserProfile>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile): Long

    @Query("SELECT * FROM user_profiles WHERE id = :id")
    suspend fun getUserProfileById(id: Long): UserProfile?

    // Leads
    @Query("SELECT * FROM leads ORDER BY createdDate DESC")
    fun getAllLeadsFlow(): Flow<List<Lead>>

    @Query("SELECT * FROM leads ORDER BY createdDate DESC")
    suspend fun getAllLeads(): List<Lead>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLead(lead: Lead): Long

    @Query("SELECT * FROM leads WHERE id = :id")
    suspend fun getLeadById(id: Long): Lead?

    @Query("DELETE FROM leads WHERE id = :id")
    suspend fun deleteLeadById(id: Long)

    @Update
    suspend fun updateLead(lead: Lead)

    // Properties
    @Query("SELECT * FROM properties")
    fun getAllPropertiesFlow(): Flow<List<Property>>

    @Query("SELECT * FROM properties")
    suspend fun getAllProperties(): List<Property>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProperty(property: Property): Long

    @Query("SELECT * FROM properties WHERE id = :id")
    suspend fun getPropertyById(id: Long): Property?

    @Update
    suspend fun updateProperty(property: Property)

    @Query("DELETE FROM properties WHERE id = :id")
    suspend fun deletePropertyById(id: Long)

    // CallLogs
    @Query("SELECT * FROM call_logs ORDER BY startedAt DESC")
    fun getAllCallLogsFlow(): Flow<List<CallLog>>

    @Query("SELECT * FROM call_logs ORDER BY startedAt DESC")
    suspend fun getAllCallLogs(): List<CallLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCallLog(log: CallLog): Long

    // FollowUps
    @Query("SELECT * FROM follow_ups ORDER BY scheduledTime ASC")
    fun getAllFollowUpsFlow(): Flow<List<FollowUp>>

    @Query("SELECT * FROM follow_ups ORDER BY scheduledTime ASC")
    suspend fun getAllFollowUps(): List<FollowUp>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollowUp(followUp: FollowUp): Long

    @Update
    suspend fun updateFollowUp(followUp: FollowUp)

    // Attendances
    @Query("SELECT * FROM attendance ORDER BY checkInTime DESC")
    fun getAllAttendancesFlow(): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance ORDER BY checkInTime DESC")
    suspend fun getAllAttendances(): List<Attendance>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: Attendance): Long

    @Update
    suspend fun updateAttendance(attendance: Attendance)

    @Query("SELECT * FROM attendance WHERE userId = :userId ORDER BY checkInTime DESC LIMIT 1")
    suspend fun getLastAttendanceForUser(userId: Long): Attendance?

    // SocialPosts
    @Query("SELECT * FROM social_posts ORDER BY contentCalendarDate DESC")
    fun getAllSocialPostsFlow(): Flow<List<SocialPost>>

    @Query("SELECT * FROM social_posts ORDER BY contentCalendarDate DESC")
    suspend fun getAllSocialPosts(): List<SocialPost>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSocialPost(post: SocialPost): Long

    @Update
    suspend fun updateSocialPost(post: SocialPost)

    // ActivityLogs
    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    fun getAllActivityLogsFlow(): Flow<List<ActivityLog>>

    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC")
    suspend fun getAllActivityLogs(): List<ActivityLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivityLog(log: ActivityLog): Long
}

@Database(
    entities = [
        UserProfile::class,
        Lead::class,
        Property::class,
        CallLog::class,
        FollowUp::class,
        Attendance::class,
        SocialPost::class,
        ActivityLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun crmDao(): CRMDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "estateflow_crm_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
