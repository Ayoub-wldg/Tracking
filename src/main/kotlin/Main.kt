import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*
import ui.CsvImportScreen
import ui.FinancialDashboard

// ─────────────────────────────────────────────
//  Navigation state
// ─────────────────────────────────────────────
enum class Screen { IMPORT, DASHBOARD }

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Financial Analyzer – Sentiment Dashboard",
        state = rememberWindowState(width = 1280.dp, height = 800.dp)
    ) {
        AppTheme {
            var screen by remember { mutableStateOf(Screen.IMPORT) }

            when (screen) {
                Screen.IMPORT    -> CsvImportScreen(onImportDone = { screen = Screen.DASHBOARD })
                Screen.DASHBOARD -> FinancialDashboard()
            }
        }
    }
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary      = Color(0xFF1E88E5),
            secondary    = Color(0xFF43A047),
            background   = Color(0xFF0D1B22),
            surface      = Color(0xFF152028),
            onBackground = Color(0xFFECEFF1),
            onSurface    = Color(0xFFECEFF1),
            error        = Color(0xFFE53935),
        ),
        content = content
    )
}