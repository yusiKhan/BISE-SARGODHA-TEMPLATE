package com.example.models

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val email: String = "",
    val mobileNumber: String? = null,
    val preferredLanguage: String = "en",
    val notifyResults: Boolean = true,
    val notifyAdmissions: Boolean = true,
    val notifyDateSheets: Boolean = true,
    val notifyRollSlips: Boolean = true,
    val notifyPressReleases: Boolean = true,
    val notifyTenders: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedNoticeCloud(
    @DocumentId val id: String = "",
    val userId: String = "",
    val noticeId: String = "",
    val title: String = "",
    val category: String = "",
    val publishedDate: String = "",
    val pdfUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedApplicationCloud(
    @DocumentId val id: String = "",
    val userId: String = "",
    val applicationNumber: String = "",
    val serviceType: String = "",
    val candidateName: String? = null,
    val notes: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
