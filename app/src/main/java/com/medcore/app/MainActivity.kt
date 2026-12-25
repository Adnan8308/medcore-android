package com.medcore.app

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.medcore.app.ui.theme.MedCoreTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MedCoreViewModel by viewModels {
        val app = application as MedCoreApplication
        MedCoreViewModel.Factory(app.repository)
    }

    private val openDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val fileName = queryDisplayName(uri) ?: "Imported_Document"
            val mimeType = contentResolver.getType(uri) ?: "application/pdf"
            viewModel.importSharedUri(uri, fileName, mimeType, sourceApp = "Files")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingShareIntent(intent)

        setContent {
            MedCoreTheme {
                MedCoreApp(
                    viewModel = viewModel,
                    onPickLocalFile = {
                        openDocumentLauncher.launch(
                            arrayOf(
                                "application/pdf",
                                "application/vnd.ms-powerpoint",
                                "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                                "image/*",
                                "audio/*"
                            )
                        )
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingShareIntent(intent)
    }

    private fun handleIncomingShareIntent(intent: Intent?) {
        if (intent == null) return
        val sourceApp = referrer?.host ?: intent.`package` ?: "Share"
        when (intent.action) {
            Intent.ACTION_SEND -> {
                val uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                } ?: return
                val mime = intent.type ?: contentResolver.getType(uri) ?: "application/pdf"
                val name = queryDisplayName(uri) ?: "Shared_File"
                viewModel.importSharedUri(uri, name, mime, sourceApp = friendlySource(sourceApp))
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                val uris = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM)
                } ?: return
                uris.forEach { uri ->
                    val mime = intent.type ?: contentResolver.getType(uri) ?: "application/pdf"
                    val name = queryDisplayName(uri) ?: "Shared_File"
                    viewModel.importSharedUri(uri, name, mime, sourceApp = friendlySource(sourceApp))
                }
            }
        }
    }

    private fun friendlySource(raw: String): String = when {
        raw.contains("whatsapp", ignoreCase = true) -> "WhatsApp"
        raw.contains("telegram", ignoreCase = true) -> "Telegram"
        else -> "Shared"
    }

    private fun queryDisplayName(uri: Uri): String? {
        return contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }
}
