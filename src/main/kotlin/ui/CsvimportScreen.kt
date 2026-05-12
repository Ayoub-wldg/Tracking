package ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import data.AppDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.awt.FileDialog
import java.awt.Frame
import java.io.File

// ─────────────────────────────────────────────
//  CSV IMPORT SCREEN  — Light Theme
// ─────────────────────────────────────────────
@Composable
fun CsvImportScreen(onImportDone: () -> Unit) {

    var csvPath   by remember { mutableStateOf("") }
    var progress  by remember { mutableStateOf(0f) }
    var processed by remember { mutableStateOf(0) }
    var total     by remember { mutableStateOf(0) }
    var running   by remember { mutableStateOf(false) }
    var done      by remember { mutableStateOf(false) }
    var errorMsg  by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    Box(
        Modifier.fillMaxSize().background(BgDeep),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .width(640.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(BgCard)
                .border(BorderStroke(1.dp, BorderLight), RoundedCornerShape(24.dp))
                .padding(36.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // ── Header ───────────────────────────────────────────────────
            Row(
                verticalAlignment      = Alignment.CenterVertically,
                horizontalArrangement  = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(AccentBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.UploadFile,
                        null,
                        tint     = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    Text(
                        "Import CSV Transactions",
                        style      = MaterialTheme.typography.titleMedium,
                        color      = TextPri,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Load transactions from a CSV file",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSec
                    )
                }
            }

            Divider(color = BorderLight)

            // ── STEP 1 – CSV file ────────────────────────────────────────
            StepLabel("1", "Select your CSV file")

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                PathBox(
                    text     = if (csvPath.isEmpty()) "No file selected…" else csvPath,
                    hasValue = csvPath.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                )
                BrowseButton("Browse") {
                    openFileDialog("Select CSV", "*.csv")?.let { csvPath = it }
                }
            }

            // ── CSV format hint ──────────────────────────────────────────
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(AccentBlue.copy(alpha = 0.06f))
                    .border(
                        BorderStroke(1.dp, AccentBlue.copy(alpha = 0.18f)),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Expected CSV columns:",
                        style      = MaterialTheme.typography.labelSmall,
                        color      = AccentBlue,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "id, date, description, amount, category\n" +
                                "1, 01 Apr, Monthly Salary Credit, 3500.00, Income\n" +
                                "2, 02 Apr, Netflix Subscription Fee, -15.99, Entertainment",
                        style      = MaterialTheme.typography.bodySmall,
                        color      = TextSec,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // ── Progress bar ─────────────────────────────────────────────
            AnimatedVisibility(visible = running || done) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            if (done) "✅ Import complete!" else "⏳ Importing transactions…",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (done) AccentGreen else AccentBlue
                        )
                        Text(
                            "$processed / $total",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSec
                        )
                    }
                    LinearProgressIndicator(
                        progress   = { progress },
                        modifier   = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color      = if (done) AccentGreen else AccentBlue,
                        trackColor = BgCard2,
                    )
                }
            }

            // ── Error panel ──────────────────────────────────────────────
            AnimatedVisibility(visible = errorMsg != null) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(AccentRed.copy(alpha = 0.06f))
                        .border(
                            BorderStroke(1.dp, AccentRed.copy(alpha = 0.20f)),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(12.dp)
                ) {
                    Text(
                        errorMsg ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = AccentRed
                    )
                }
            }

            // ── Row-level import warnings ────────────────────────────────
            AnimatedVisibility(visible = done && AppDataStore.importErrors.isNotEmpty()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(AccentOrange.copy(alpha = 0.06f))
                        .border(
                            BorderStroke(1.dp, AccentOrange.copy(alpha = 0.20f)),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        "⚠️ ${AppDataStore.importErrors.size} row(s) skipped:",
                        style      = MaterialTheme.typography.labelSmall,
                        color      = AccentOrange,
                        fontWeight = FontWeight.Bold
                    )
                    AppDataStore.importErrors.take(5).forEach { err ->
                        Text(
                            err,
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentOrange.copy(alpha = 0.80f)
                        )
                    }
                    if (AppDataStore.importErrors.size > 5)
                        Text(
                            "…and ${AppDataStore.importErrors.size - 5} more",
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentOrange.copy(alpha = 0.65f)
                        )
                }
            }

            // ── Action buttons ───────────────────────────────────────────
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        if (csvPath.isEmpty()) {
                            errorMsg = "Please select a CSV file first."
                            return@Button
                        }
                        if (!File(csvPath).exists()) {
                            errorMsg = "CSV file not found:\n$csvPath"
                            return@Button
                        }
                        errorMsg = null
                        running  = true
                        done     = false
                        progress = 0f

                        scope.launch(Dispatchers.IO) {
                            AppDataStore.loadFromCsv(
                                csvPath    = csvPath,
                                onProgress = { p, t ->
                                    processed = p
                                    total     = t
                                    progress  = if (t > 0) p.toFloat() / t else 0f
                                }
                            )
                            running = false
                            done    = true
                            if (AppDataStore.loadError != null) errorMsg = AppDataStore.loadError
                        }
                    },
                    enabled  = !running,
                    modifier = Modifier.weight(1f),
                    colors   = ButtonDefaults.buttonColors(
                        containerColor = AccentBlue,
                        contentColor   = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (running) {
                        CircularProgressIndicator(
                            Modifier.size(16.dp),
                            color       = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Importing…")
                    } else {
                        Icon(
                            Icons.Default.UploadFile,
                            null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Import CSV")
                    }
                }

                AnimatedVisibility(visible = done && AppDataStore.loadError == null) {
                    Button(
                        onClick = onImportDone,
                        colors  = ButtonDefaults.buttonColors(
                            containerColor = AccentGreen,
                            contentColor   = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Dashboard,
                            null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("View Dashboard")
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────
//  Small reusable helpers
// ─────────────────────────────────────────────

@Composable
private fun StepLabel(number: String, text: String) {
    Row(
        verticalAlignment     = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AccentBlue),
            contentAlignment = Alignment.Center
        ) {
            Text(
                number,
                style      = MaterialTheme.typography.labelSmall,
                color      = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
        Text(
            text,
            style      = MaterialTheme.typography.labelMedium,
            color      = TextSec,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun PathBox(text: String, hasValue: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(BgCard2)
            .border(BorderStroke(1.dp, BorderLight), RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Text(
            text,
            color      = if (hasValue) TextPri else TextSec,
            style      = MaterialTheme.typography.bodySmall,
            maxLines   = 1,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
private fun BrowseButton(
    label          : String,
    containerColor : Color = AccentBlue,
    textColor      : Color = Color.White,
    onClick        : () -> Unit
) {
    Button(
        onClick = onClick,
        colors  = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor   = textColor
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Icon(
            Icons.Default.FolderOpen,
            null,
            modifier = Modifier.size(16.dp),
            tint     = textColor
        )
        Spacer(Modifier.width(6.dp))
        Text(label, color = textColor)
    }
}

// ─────────────────────────────────────────────
//  Native file dialog  (JVM / AWT)
// ─────────────────────────────────────────────

private fun openFileDialog(title: String, filter: String): String? {
    val dialog = FileDialog(null as Frame?, title, FileDialog.LOAD)
    dialog.file      = filter
    dialog.isVisible = true
    val dir  = dialog.directory ?: return null
    val file = dialog.file      ?: return null
    return "$dir$file"
}