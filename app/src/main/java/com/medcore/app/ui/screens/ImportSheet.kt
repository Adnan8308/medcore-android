package com.medcore.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.medcore.app.ui.theme.MedCoreColors
import com.medcore.app.ui.theme.MedCoreShapes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportSheet(
    onDismiss: () -> Unit,
    onPickLocalFile: () -> Unit,
    onSimulateWhatsAppShare: () -> Unit,
    onSimulateTelegramDuplicate: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MedCoreColors.Surface,
        shape = RoundedCornerShape(topStart = MedCoreShapes.SheetRadius, topEnd = MedCoreShapes.SheetRadius)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Import to Inbox",
                style = MaterialTheme.typography.headlineSmall,
                color = MedCoreColors.TextPrimary
            )
            Text(
                text = "Files are checked for duplicates (SHA-256), scanned with offline ML Kit OCR, and auto-suggested to a subject folder.",
                style = MaterialTheme.typography.bodySmall,
                color = MedCoreColors.TextSecondary
            )

            ImportOptionRow(
                icon = Icons.Rounded.FolderOpen,
                title = "Choose PDF, slide, photo or voice note",
                subtitle = "Opens Android file picker offline",
                tint = MedCoreColors.AccentBlue,
                onClick = {
                    onPickLocalFile()
                    onDismiss()
                }
            )

            ImportOptionRow(
                icon = Icons.Rounded.Share,
                title = "Add sample WhatsApp handout",
                subtitle = "Tests auto-sorting into Microbiology / Pathology",
                tint = MedCoreColors.SuccessEmerald,
                onClick = {
                    onSimulateWhatsAppShare()
                    onDismiss()
                }
            )

            ImportOptionRow(
                icon = Icons.Rounded.ContentCopy,
                title = "Test duplicate detection",
                subtitle = "Imports a repeated copy to trigger the warning banner",
                tint = MedCoreColors.WarningAmber,
                onClick = {
                    onSimulateTelegramDuplicate()
                    onDismiss()
                }
            )

            // Patient privacy notice
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MedCoreColors.SurfaceElevated)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Policy,
                    contentDescription = null,
                    tint = MedCoreColors.TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Keep identifiable patient or case photos out unless you have permission and can protect them.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MedCoreColors.TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

@Composable
private fun ImportOptionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MedCoreColors.SurfaceElevated,
        border = BorderStroke(1.dp, MedCoreColors.Border)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MedCoreColors.TextPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MedCoreColors.TextSecondary
                )
            }
        }
    }
}
