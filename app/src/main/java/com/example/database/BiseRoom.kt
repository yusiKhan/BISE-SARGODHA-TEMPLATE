package com.example.database

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_notices")
data class CachedNoticeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val categoryName: String,
    val publishedDate: String,
    val year: String,
    val summary: String,
    val portalUrl: String,
    val pdfUrl: String?,
    val isNewItem: Boolean,
    val isLiveSynced: Boolean,
    val isBookmarked: Boolean = false,
    val cachedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "download_history")
data class DownloadRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val categoryLabel: String,
    val sourceUrl: String,
    val localUri: String,
    val fileName: String,
    val downloadedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_applications")
data class LocalSavedApplicationEntity(
    @PrimaryKey val applicationNumber: String,
    val serviceType: String,
    val candidateName: String,
    val notes: String,
    val savedAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface BiseNoticeDao {
    @Query("SELECT * FROM cached_notices ORDER BY isNewItem DESC, cachedAtMillis DESC")
    fun observeAllNotices(): Flow<List<CachedNoticeEntity>>

    @Query("SELECT * FROM cached_notices WHERE isBookmarked = 1 ORDER BY cachedAtMillis DESC")
    fun observeBookmarkedNotices(): Flow<List<CachedNoticeEntity>>

    @Query("SELECT id FROM cached_notices WHERE isBookmarked = 1")
    suspend fun getBookmarkedIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotices(items: List<CachedNoticeEntity>)

    @Query("UPDATE cached_notices SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)
}

@Dao
interface DownloadHistoryDao {
    @Query("SELECT * FROM download_history ORDER BY downloadedAtMillis DESC")
    fun observeDownloads(): Flow<List<DownloadRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(record: DownloadRecordEntity)

    @Query("DELETE FROM download_history WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SavedApplicationDao {
    @Query("SELECT * FROM saved_applications ORDER BY savedAtMillis DESC")
    fun observeSavedApplications(): Flow<List<LocalSavedApplicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertApplication(item: LocalSavedApplicationEntity)

    @Query("DELETE FROM saved_applications WHERE applicationNumber = :applicationNumber")
    suspend fun deleteByNumber(applicationNumber: String)
}

@Database(
    entities = [
        CachedNoticeEntity::class,
        DownloadRecordEntity::class,
        LocalSavedApplicationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BiseDatabase : RoomDatabase() {
    abstract fun noticeDao(): BiseNoticeDao
    abstract fun downloadHistoryDao(): DownloadHistoryDao
    abstract fun savedApplicationDao(): SavedApplicationDao

    companion object {
        @Volatile
        private var instance: BiseDatabase? = null

        fun getInstance(context: Context): BiseDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BiseDatabase::class.java,
                    "bise_sargodha_connect.db"
                ).build().also { instance = it }
            }
        }
    }
}
