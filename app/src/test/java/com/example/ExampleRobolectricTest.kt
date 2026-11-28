package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.database.BiseDatabase
import com.example.database.CachedNoticeEntity
import com.example.database.LocalSavedApplicationEntity
import com.example.repository.BiseCatalogData
import com.example.utils.PortalLauncher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name, firestore database id, and admob ids are configured`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("BISE Sargodha Connect", context.getString(R.string.app_name))
        assertTrue(context.getString(R.string.firestore_database_id).isNotBlank())
        assertEquals(
            "ca-app-pub-1551769103103459/7723891315",
            context.getString(R.string.admob_rewarded_ad_unit_id)
        )
        assertTrue(context.getString(R.string.admob_app_id).isNotBlank())
    }

    @Test
    fun `service catalog covers all 11 categories and educational links`() {
        assertEquals(11, BiseCatalogData.serviceCategories.size)
        assertEquals(listOf("A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K"),
            BiseCatalogData.serviceCategories.map { it.code })
        assertTrue(BiseCatalogData.serviceCategories.all { it.services.isNotEmpty() })
        assertEquals(11, BiseCatalogData.educationalLinks.size)
        assertEquals(10, BiseCatalogData.faqs.size)
    }

    @Test
    fun `portal launcher enforces https and rejects javascript urls`() {
        assertEquals(
            "https://www.bisesargodha.edu.pk/",
            PortalLauncher.enforceHttpsUrl("http://www.bisesargodha.edu.pk/")
        )
        assertNotNull(PortalLauncher.enforceHttpsUrl("https://results.bisesargodha.edu.pk/"))
        assertNull(PortalLauncher.enforceHttpsUrl("javascript:alert(1)"))
        assertNull(PortalLauncher.enforceHttpsUrl(""))
    }

    @Test
    fun `room database caches notices, bookmarks, and saved applications`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, BiseDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val notice = CachedNoticeEntity(
                id = "n1",
                title = "SSC Date Sheet",
                categoryName = "DATE_SHEETS",
                publishedDate = "2026-04-01",
                year = "2026",
                summary = "Official schedule",
                portalUrl = BiseCatalogData.OFFICIAL_WEBSITE,
                pdfUrl = null,
                isNewItem = true,
                isLiveSynced = false,
                isBookmarked = false
            )
            db.noticeDao().upsertNotices(listOf(notice))
            db.noticeDao().setBookmarked("n1", true)

            val bookmarked = db.noticeDao().observeBookmarkedNotices().first()
            assertEquals(1, bookmarked.size)
            assertEquals("n1", bookmarked.first().id)

            db.savedApplicationDao().upsertApplication(
                LocalSavedApplicationEntity(
                    applicationNumber = "APP-2026-8812",
                    serviceType = "Document Verification",
                    candidateName = "Usman Ali",
                    notes = "IBCC"
                )
            )
            val savedApps = db.savedApplicationDao().observeSavedApplications().first()
            assertEquals(1, savedApps.size)
            assertEquals("APP-2026-8812", savedApps.first().applicationNumber)
        } finally {
            db.close()
        }
    }
}
