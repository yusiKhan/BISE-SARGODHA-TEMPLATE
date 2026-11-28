package com.example.network

import android.content.Context
import android.os.Environment
import com.example.models.BoardNotice
import com.example.models.NoticeCategory
import com.example.utils.PortalLauncher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class BiseLivePortalClient(private val context: Context) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun fetchPublicBoardLinks(): Result<List<BoardNotice>> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url("https://www.bisesargodha.edu.pk/")
                .header("User-Agent", "BiseSargodhaConnect-Android/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("Board portal returned HTTP ${response.code}")
                    )
                }
                val html = response.body?.string().orEmpty()
                val parsed = parsePublicLinksFromHtml(html)
                Result.success(parsed)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun downloadDocument(
        url: String,
        suggestedName: String
    ): Result<File> = withContext(Dispatchers.IO) {
        try {
            val safeUrl = PortalLauncher.enforceHttpsUrl(url)
                ?: return@withContext Result.failure(IllegalArgumentException("Only HTTPS URLs are permitted"))

            val request = Request.Builder()
                .url(safeUrl)
                .header("User-Agent", "BiseSargodhaConnect-Android/1.0")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("Download failed with HTTP ${response.code}")
                    )
                }
                val body = response.body
                    ?: return@withContext Result.failure(IllegalStateException("Empty response body"))

                val contentType = response.header("Content-Type").orEmpty().lowercase()
                val isPdf = contentType.contains("pdf") || safeUrl.lowercase().endsWith(".pdf")
                if (!isPdf) {
                    return@withContext Result.failure(
                        IllegalStateException("Portal returned a webpage rather than a direct PDF file. Open it in the Official Portal view.")
                    )
                }

                val targetDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                    ?: File(context.filesDir, "downloads").apply { mkdirs() }
                if (!targetDir.exists()) targetDir.mkdirs()

                val safeFileName = sanitizeFileName(suggestedName) + ".pdf"
                val outFile = File(targetDir, safeFileName)

                body.byteStream().use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output)
                    }
                }
                Result.success(outFile)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parsePublicLinksFromHtml(html: String): List<BoardNotice> {
        if (html.isBlank()) return emptyList()
        val anchorRegex = Regex(
            """<a\s+[^>]*href=["']([^"']+)["'][^>]*>(.*?)</a>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )
        val tagStripRegex = Regex("""<[^>]+>""")
        val whitespaceRegex = Regex("""\s+""")

        val results = mutableListOf<BoardNotice>()
        val seenTitles = mutableSetOf<String>()

        for (match in anchorRegex.findAll(html)) {
            val rawHref = match.groupValues[1].trim()
            val rawText = tagStripRegex.replace(match.groupValues[2], " ")
                .replace("&amp;", "&")
                .replace("&nbsp;", " ")
            val cleanTitle = whitespaceRegex.replace(rawText, " ").trim()

            if (cleanTitle.length < 14 || cleanTitle.length > 180) continue
            val lower = cleanTitle.lowercase()
            val isRelevant = listOf(
                "date sheet", "result", "admission", "schedule", "notification",
                "tender", "press", "roll", "verification", "affiliation", "exam"
            ).any { lower.contains(it) }

            if (!isRelevant) continue
            if (!seenTitles.add(cleanTitle.lowercase())) continue

            val resolvedUrl = resolveBoardUrl(rawHref) ?: continue
            val isPdf = resolvedUrl.lowercase().endsWith(".pdf")
            val category = categorizeTitle(lower)

            results.add(
                BoardNotice(
                    id = "live_${cleanTitle.hashCode().toUInt()}",
                    title = cleanTitle,
                    category = category,
                    publishedDate = "Live Portal",
                    year = "2026",
                    summary = "Published on BISE Sargodha official portal.",
                    portalUrl = resolvedUrl,
                    pdfUrl = if (isPdf) resolvedUrl else null,
                    isNewItem = true,
                    isLiveSynced = true
                )
            )
            if (results.size >= 18) break
        }
        return results
    }

    private fun resolveBoardUrl(href: String): String? {
        if (href.startsWith("#") || href.startsWith("javascript:", ignoreCase = true)) return null
        val full = when {
            href.startsWith("https://", ignoreCase = true) -> href
            href.startsWith("http://", ignoreCase = true) -> "https://" + href.removePrefix("http://")
            href.startsWith("/") -> "https://www.bisesargodha.edu.pk$href"
            else -> "https://www.bisesargodha.edu.pk/$href"
        }
        return PortalLauncher.enforceHttpsUrl(full)
    }

    private fun categorizeTitle(lowerTitle: String): NoticeCategory = when {
        lowerTitle.contains("date sheet") -> NoticeCategory.DATE_SHEETS
        lowerTitle.contains("result") -> NoticeCategory.RESULTS
        lowerTitle.contains("admission") || lowerTitle.contains("schedule") -> NoticeCategory.ADMISSIONS
        lowerTitle.contains("roll") -> NoticeCategory.ROLL_SLIPS
        lowerTitle.contains("tender") -> NoticeCategory.TENDERS
        lowerTitle.contains("press") -> NoticeCategory.PRESS_RELEASES
        lowerTitle.contains("exam") -> NoticeCategory.EXAM_NOTIFICATIONS
        else -> NoticeCategory.GENERAL
    }

    private fun sanitizeFileName(name: String): String {
        val cleaned = name.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            .trim('_')
            .take(56)
        return if (cleaned.isBlank()) "bise_sargodha_document" else cleaned
    }
}
