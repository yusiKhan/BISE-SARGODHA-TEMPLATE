package com.example.repository

import android.content.Context
import com.example.R
import com.example.models.BoardNotice
import com.example.models.SavedApplicationCloud
import com.example.models.SavedNoticeCloud
import com.example.models.UserProfile
import com.example.utils.OperationType
import com.example.utils.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

class FirestoreUserRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing cloud sync.")
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val currentUid = requireUserId()
        check(currentUid == userId) { "Signed-in user mismatch" }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeSavedNotices(userId: String): Flow<List<SavedNoticeCloud>> = flow {
        val currentUid = requireUserId()
        check(currentUid == userId) { "Signed-in user mismatch" }
        val path = "users/$userId/savedNotices"
        emitAll(
            db.collection("users").document(userId).collection("savedNotices")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedNoticeCloud::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeSavedApplications(userId: String): Flow<List<SavedApplicationCloud>> = flow {
        val currentUid = requireUserId()
        check(currentUid == userId) { "Signed-in user mismatch" }
        val path = "users/$userId/savedApplications"
        emitAll(
            db.collection("users").document(userId).collection("savedApplications")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedApplicationCloud::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertProfile(
        fullName: String,
        email: String,
        mobileNumber: String?,
        preferredLanguage: String,
        notifyResults: Boolean,
        notifyAdmissions: Boolean,
        notifyDateSheets: Boolean,
        notifyRollSlips: Boolean,
        notifyPressReleases: Boolean,
        notifyTenders: Boolean
    ): Result<Unit> {
        val uidPreview = auth.currentUser?.uid ?: "unauthenticated"
        val docPath = "users/$uidPreview"
        return try {
            val uid = requireUserId()
            val safeName = fullName.trim().take(100).ifBlank { "BISE User" }
            val safeEmail = email.trim().take(120).ifBlank { "user@example.com" }
            val safeMobile = mobileNumber?.trim()?.take(25)?.ifBlank { null }
            val safeLang = if (preferredLanguage == "ur") "ur" else "en"

            val docRef = db.collection("users").document(uid)
            val existingSnapshot = docRef.get().await()

            if (existingSnapshot.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "fullName" to safeName,
                    "email" to safeEmail,
                    "preferredLanguage" to safeLang,
                    "notifyResults" to notifyResults,
                    "notifyAdmissions" to notifyAdmissions,
                    "notifyDateSheets" to notifyDateSheets,
                    "notifyRollSlips" to notifyRollSlips,
                    "notifyPressReleases" to notifyPressReleases,
                    "notifyTenders" to notifyTenders,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeMobile != null) {
                    updateMap["mobileNumber"] = safeMobile
                }
                docRef.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "fullName" to safeName,
                    "email" to safeEmail,
                    "mobileNumber" to safeMobile,
                    "preferredLanguage" to safeLang,
                    "notifyResults" to notifyResults,
                    "notifyAdmissions" to notifyAdmissions,
                    "notifyDateSheets" to notifyDateSheets,
                    "notifyRollSlips" to notifyRollSlips,
                    "notifyPressReleases" to notifyPressReleases,
                    "notifyTenders" to notifyTenders,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveNoticeToCloud(notice: BoardNotice): Result<Unit> {
        val sanitizedId = sanitizeDocId(notice.id)
        val uidPreview = auth.currentUser?.uid ?: "unauthenticated"
        val docPath = "users/$uidPreview/savedNotices/$sanitizedId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
                .collection("savedNotices").document(sanitizedId)
            val existingSnapshot = docRef.get().await()

            val safeTitle = notice.title.trim().take(240).ifBlank { "Board Notice" }
            val safeCat = notice.category.label.trim().take(60)
            val safeDate = notice.publishedDate.trim().take(40).ifBlank { "2026" }
            val safePdf = (notice.pdfUrl ?: notice.portalUrl).trim().take(500).ifBlank { null }

            if (existingSnapshot.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "noticeId" to sanitizedId,
                    "title" to safeTitle,
                    "category" to safeCat,
                    "publishedDate" to safeDate,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safePdf != null) updateMap["pdfUrl"] = safePdf
                docRef.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "noticeId" to sanitizedId,
                    "title" to safeTitle,
                    "category" to safeCat,
                    "publishedDate" to safeDate,
                    "pdfUrl" to safePdf,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeSavedNoticeFromCloud(noticeId: String): Result<Unit> {
        val sanitizedId = sanitizeDocId(noticeId)
        val uidPreview = auth.currentUser?.uid ?: "unauthenticated"
        val docPath = "users/$uidPreview/savedNotices/$sanitizedId"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid)
                .collection("savedNotices").document(sanitizedId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveApplicationRefToCloud(
        applicationNumber: String,
        serviceType: String,
        candidateName: String?,
        notes: String?
    ): Result<Unit> {
        val sanitizedId = sanitizeDocId(applicationNumber)
        val uidPreview = auth.currentUser?.uid ?: "unauthenticated"
        val docPath = "users/$uidPreview/savedApplications/$sanitizedId"
        return try {
            val uid = requireUserId()
            val safeNumber = applicationNumber.trim().take(60)
            require(safeNumber.isNotBlank()) { "Application number is required" }
            val safeService = serviceType.trim().take(80).ifBlank { "Board Application" }
            val safeCandidate = candidateName?.trim()?.take(100)?.ifBlank { null }
            val safeNotes = notes?.trim()?.take(300)?.ifBlank { null }

            val docRef = db.collection("users").document(uid)
                .collection("savedApplications").document(sanitizedId)
            val existingSnapshot = docRef.get().await()

            if (existingSnapshot.exists()) {
                val updateMap = mutableMapOf<String, Any>(
                    "applicationNumber" to safeNumber,
                    "serviceType" to safeService,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeCandidate != null) updateMap["candidateName"] = safeCandidate
                if (safeNotes != null) updateMap["notes"] = safeNotes
                docRef.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "applicationNumber" to safeNumber,
                    "serviceType" to safeService,
                    "candidateName" to safeCandidate,
                    "notes" to safeNotes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun removeSavedApplicationFromCloud(applicationNumber: String): Result<Unit> {
        val sanitizedId = sanitizeDocId(applicationNumber)
        val uidPreview = auth.currentUser?.uid ?: "unauthenticated"
        val docPath = "users/$uidPreview/savedApplications/$sanitizedId"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid)
                .collection("savedApplications").document(sanitizedId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(100)
        return cleaned.ifBlank { "doc_${raw.hashCode().toUInt()}" }
    }
}
