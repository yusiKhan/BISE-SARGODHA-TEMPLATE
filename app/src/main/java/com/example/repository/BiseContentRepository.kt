package com.example.repository

import android.content.Context
import com.example.database.BiseDatabase
import com.example.database.CachedNoticeEntity
import com.example.database.DownloadRecordEntity
import com.example.database.LocalSavedApplicationEntity
import com.example.models.BoardNotice
import com.example.models.NoticeCategory
import com.example.network.BiseLivePortalClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

class BiseContentRepository(context: Context) {
    private val db = BiseDatabase.getInstance(context)
    private val noticeDao = db.noticeDao()
    private val downloadDao = db.downloadHistoryDao()
    private val savedAppDao = db.savedApplicationDao()
    private val portalClient = BiseLivePortalClient(context.applicationContext)

    val noticesFlow: Flow<List<BoardNotice>> = noticeDao.observeAllNotices().map { entities ->
        if (entities.isEmpty()) {
            BiseCatalogData.baselineNotices
        } else {
            entities.map { it.toDomain() }
        }
    }

    val bookmarkedIdsFlow: Flow<Set<String>> = noticeDao.observeBookmarkedNotices().map { list ->
        list.map { it.id }.toSet()
    }

    val downloadHistoryFlow: Flow<List<DownloadRecordEntity>> = downloadDao.observeDownloads()

    val savedApplicationsFlow: Flow<List<LocalSavedApplicationEntity>> =
        savedAppDao.observeSavedApplications()

    suspend fun ensureSeeded() {
        val bookmarked = noticeDao.getBookmarkedIds().toSet()
        val entities = BiseCatalogData.baselineNotices.map { notice ->
            notice.toEntity(isBookmarked = notice.id in bookmarked)
        }
        noticeDao.upsertNotices(entities)
    }

    suspend fun refreshFromOfficialPortal(): Result<Int> {
        val bookmarked = noticeDao.getBookmarkedIds().toSet()
        val baselineEntities = BiseCatalogData.baselineNotices.map {
            it.toEntity(isBookmarked = it.id in bookmarked)
        }
        noticeDao.upsertNotices(baselineEntities)

        val liveResult = portalClient.fetchPublicBoardLinks()
        return liveResult.map { liveNotices ->
            if (liveNotices.isNotEmpty()) {
                val liveEntities = liveNotices.map {
                    it.toEntity(isBookmarked = it.id in bookmarked)
                }
                noticeDao.upsertNotices(liveEntities)
            }
            liveNotices.size
        }
    }

    suspend fun toggleBookmark(notice: BoardNotice, currentlyBookmarked: Boolean) {
        noticeDao.upsertNotices(listOf(notice.toEntity(isBookmarked = !currentlyBookmarked)))
    }

    suspend fun setBookmarkState(notice: BoardNotice, bookmarked: Boolean) {
        noticeDao.upsertNotices(listOf(notice.toEntity(isBookmarked = bookmarked)))
    }

    suspend fun downloadAndRecordDocument(
        title: String,
        categoryLabel: String,
        url: String
    ): Result<File> {
        val result = portalClient.downloadDocument(url, title)
        result.onSuccess { file ->
            downloadDao.insertDownload(
                DownloadRecordEntity(
                    title = title,
                    categoryLabel = categoryLabel,
                    sourceUrl = url,
                    localUri = file.absolutePath,
                    fileName = file.name
                )
            )
        }
        return result
    }

    suspend fun deleteDownloadRecord(id: Long) {
        downloadDao.deleteById(id)
    }

    suspend fun saveLocalApplication(
        applicationNumber: String,
        serviceType: String,
        candidateName: String,
        notes: String
    ) {
        savedAppDao.upsertApplication(
            LocalSavedApplicationEntity(
                applicationNumber = applicationNumber.trim(),
                serviceType = serviceType.trim(),
                candidateName = candidateName.trim(),
                notes = notes.trim()
            )
        )
    }

    suspend fun deleteLocalApplication(applicationNumber: String) {
        savedAppDao.deleteByNumber(applicationNumber)
    }

    private fun CachedNoticeEntity.toDomain(): BoardNotice {
        val cat = NoticeCategory.entries.firstOrNull { it.name == categoryName }
            ?: NoticeCategory.GENERAL
        return BoardNotice(
            id = id,
            title = title,
            category = cat,
            publishedDate = publishedDate,
            year = year,
            summary = summary,
            portalUrl = portalUrl,
            pdfUrl = pdfUrl,
            isNewItem = isNewItem,
            isLiveSynced = isLiveSynced
        )
    }

    private fun BoardNotice.toEntity(isBookmarked: Boolean): CachedNoticeEntity {
        return CachedNoticeEntity(
            id = id,
            title = title,
            categoryName = category.name,
            publishedDate = publishedDate,
            year = year,
            summary = summary,
            portalUrl = portalUrl,
            pdfUrl = pdfUrl,
            isNewItem = isNewItem,
            isLiveSynced = isLiveSynced,
            isBookmarked = isBookmarked
        )
    }
}
