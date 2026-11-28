package com.example.models

import androidx.compose.ui.graphics.vector.ImageVector

enum class NoticeCategory(val label: String) {
    ALL("All"),
    RESULTS("Results"),
    ADMISSIONS("Admission Schedules"),
    DATE_SHEETS("Date Sheets"),
    ROLL_SLIPS("Roll Number Slips"),
    EXAM_NOTIFICATIONS("Examination Notifications"),
    PRESS_RELEASES("Press Releases"),
    TENDERS("Tenders"),
    GENERAL("General Notices")
}

data class BoardNotice(
    val id: String,
    val title: String,
    val category: NoticeCategory,
    val publishedDate: String,
    val year: String,
    val summary: String,
    val portalUrl: String,
    val pdfUrl: String? = null,
    val isNewItem: Boolean = false,
    val isLiveSynced: Boolean = false
)

data class PressReleaseItem(
    val id: String,
    val title: String,
    val publishedDate: String,
    val category: String,
    val summary: String,
    val fullBody: String,
    val sourceUrl: String,
    val mediaType: String = "Press Release"
)

data class ServiceCategoryGroup(
    val id: String,
    val code: String,
    val title: String,
    val subtitle: String,
    val services: List<BoardServiceItem>
)

data class BoardServiceItem(
    val id: String,
    val categoryCode: String,
    val title: String,
    val shortDescription: String,
    val purpose: String,
    val eligibility: String,
    val requiredDocuments: List<String>,
    val portalUrl: String,
    val supportsSscHsscToggle: Boolean = false,
    val feeGuidance: String = "Check official fee schedule on forms.bisesargodha.edu.pk before bank challan generation.",
    val instructions: List<String> = emptyList()
)

enum class VerificationType(
    val title: String,
    val badge: String,
    val purpose: String,
    val restrictions: String,
    val requiredDocuments: List<String>,
    val portalUrl: String
) {
    ABROAD_IBCC(
        title = "Abroad / IBCC Verification",
        badge = "Foreign & IBCC Attestation",
        purpose = "Official BISE Sargodha verification required prior to Inter Board Committee of Chairmen (IBCC) attestation, foreign university admission, visa processing, or overseas employment.",
        restrictions = "Valid strictly for IBCC and foreign embassy/institutional submission. Separate sealed verification or online e-verification rules apply per IBCC guidelines.",
        requiredDocuments = listOf(
            "Original Result Card / Sanad (Certificate)",
            "Student CNIC / B-Form copy",
            "Passport copy (if applying for abroad)",
            "Official online verification form & paid bank challan"
        ),
        portalUrl = "https://forms.bisesargodha.edu.pk/"
    ),
    PERSONAL_PAKISTAN(
        title = "Personal / Within Pakistan Verification",
        badge = "Domestic Verification",
        purpose = "Verification of SSC or HSSC academic credentials for domestic admissions, scholarships, or personal record confirmation within Pakistan.",
        restrictions = "Not valid for IBCC abroad attestation unless specifically applied under the Abroad / IBCC verification category.",
        requiredDocuments = listOf(
            "Copy of Result Card / Detailed Marks Certificate / Sanad",
            "Applicant CNIC / B-Form copy",
            "Online verification challan generated from official BISE portal"
        ),
        portalUrl = "https://forms.bisesargodha.edu.pk/"
    ),
    DEPARTMENTAL_STUDENTS(
        title = "Departmental / Students Verification",
        badge = "Employer & Institutional",
        purpose = "Official verification requested by government departments, autonomous bodies, universities, or employers to authenticate a candidate's SSC/HSSC record.",
        restrictions = "Issued directly against formal departmental reference or official student portal verification record. Verification confirmation comes solely from BISE Sargodha.",
        requiredDocuments = listOf(
            "Official departmental forwarding letter (for departments)",
            "Attested copy of Certificate / Result Card",
            "Candidate Roll Number, Session & Year details",
            "Prescribed departmental verification fee challan"
        ),
        portalUrl = "https://forms.bisesargodha.edu.pk/"
    )
}

enum class ExamLevel(val label: String, val shortLabel: String) {
    SSC_1("SSC Part-I (9th Class)", "9th"),
    SSC_2("SSC Part-II (10th Class)", "10th"),
    HSSC_1("HSSC Part-I (11th Class)", "11th"),
    HSSC_2("HSSC Part-II (12th Class)", "12th")
}

enum class ExamSession(val label: String) {
    ANNUAL("Annual Examination"),
    SECOND_ANNUAL("Second Annual Examination")
}

enum class DownloadCategory(val label: String) {
    ALL("All"),
    DATE_SHEETS("Date Sheets"),
    EXAM_SCHEDULES("Examination Schedules"),
    ADMISSION_FORMS("Admission Forms"),
    REGISTRATION_FORMS("Registration Forms"),
    ROLL_SLIP_INSTRUCTIONS("Roll Slip Instructions"),
    RESULT_GAZETTES("Result Gazettes"),
    NOTIFICATIONS("Notifications"),
    EXAM_RULES("Examination Rules"),
    OFFICIAL_FORMS("Official Forms"),
    OTHER("Other Documents")
}

data class DownloadCatalogItem(
    val id: String,
    val title: String,
    val category: DownloadCategory,
    val description: String,
    val url: String,
    val isDirectPdf: Boolean = false,
    val updatedLabel: String = "Official Portal"
)

data class EducationalLinkItem(
    val id: String,
    val name: String,
    val shortCode: String,
    val category: String,
    val description: String,
    val url: String
)

data class FaqItem(
    val id: String,
    val category: String,
    val question: String,
    val answer: String,
    val portalUrl: String? = null
)

data class SocialLinkItem(
    val id: String,
    val label: String,
    val url: String,
    val isEmail: Boolean = false
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
