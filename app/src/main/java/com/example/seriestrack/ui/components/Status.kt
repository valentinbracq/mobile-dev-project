package com.example.seriestrack.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.example.seriestrack.ui.util.statusLabelRes

// Statut traduit, ou texte brut de l'API s'il n'est pas connu
@Composable
fun statusLabel(status: String?): String? {
    if (status.isNullOrBlank()) return null
    return statusLabelRes(status)?.let { stringResource(it) } ?: status
}

@Composable
fun statusColor(status: String?): Color =
    if (status.equals("Running", ignoreCase = true)) {
        MaterialTheme.colorScheme.tertiary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
