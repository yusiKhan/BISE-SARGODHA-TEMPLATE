package com.example.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun LegalAboutScreen(
    section: String, // "privacy", "terms", "about"
    modifier: Modifier = Modifier
) {
    val (heading, body) = when (section) {
        "privacy" -> "Privacy Policy" to
            "BISE Sargodha Connect respects student and parent privacy:\n\n" +
            "1. Minimal Data Collection: Public board services (results lookup, online forms, verification guides, notices, and downloads) require no account.\n" +
            "2. Optional Cloud Sync: If you choose to sign in with Google, only your display name, email, optional mobile number, language preference, saved notice bookmarks, and saved application reference numbers are stored in your private Cloud Firestore profile.\n" +
            "3. No Board Credentials Stored: This app never asks for or stores BISE Sargodha institutional passwords, exam portal passwords, or bank/payment card credentials.\n" +
            "4. Secure Transport: All connections to bisesargodha.edu.pk, results.bisesargodha.edu.pk, and forms.bisesargodha.edu.pk use HTTPS."
        "terms" -> "Terms & Conditions" to
            "1. Official Authority: Official examination results, date sheets, fee challans, verification letters, and application statuses are governed solely by the Board of Intermediate and Secondary Education (BISE), Sargodha.\n" +
            "2. Portal Integration: Transactional forms and result queries connect directly to BISE Sargodha's official HTTPS portals.\n" +
            "3. Accuracy: Always verify final marks, deadlines, and fee schedules against official board circulars."
        else -> "About BISE Sargodha Connect" to
            "Version 1.0\n\n" +
            "BISE Sargodha Connect brings the official services, announcements, examination results portal, e-services directory, verification workflows, downloads library, and support contacts of the Board of Intermediate & Secondary Education, Sargodha into a fast, accessible native Android experience.\n\n" +
            "Jurisdiction: Sargodha, Khushab, Mianwali, and Bhakkar Districts, Punjab, Pakistan."
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 840.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
