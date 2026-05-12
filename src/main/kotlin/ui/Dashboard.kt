package ui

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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import data.SampleData
import data.AppDataStore
import model.Sentiment


// ─────────────────────────────────────────────
//  LIGHT THEME COLOR PALETTE
// ─────────────────────────────────────────────
val BgDeep      = Color(0xFFF4F6F9)   // page background — soft cool gray
val BgCard      = Color(0xFFFFFFFF)   // card surface — pure white
val BgCard2     = Color(0xFFF0F4F8)   // secondary surface — light blue-gray
val TextPri     = Color(0xFF1A2332)   // primary text — deep navy
val TextSec     = Color(0xFF6B7C93)   // secondary text — muted slate

val AccentBlue   = Color(0xFF2563EB)  // primary accent — vivid blue
val AccentGreen  = Color(0xFF16A34A)  // income / positive
val AccentRed    = Color(0xFFDC2626)  // expense / negative
val AccentOrange = Color(0xFFEA580C)  // warnings / neutral transactions
val AccentPurple = Color(0xFF7C3AED)  // extra accent

val BorderLight  = Color(0xFFE2E8F0)  // subtle card borders


enum class DashTab(val label: String, val icon: ImageVector) {
    Overview("Overview",  Icons.Default.Dashboard),
    Charts("Charts",      Icons.Default.BarChart),
}

@Composable
fun TopNav(selected: DashTab, onSelect: (DashTab) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(BgCard)
            .border(BorderStroke(0.5.dp, BorderLight)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.width(20.dp))

        // Brand icon
        Box(
            Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AccentBlue),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.AccountBalance,
                null,
                tint     = Color.White,
                modifier = Modifier.size(15.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            "FinanceIQ",
            style      = MaterialTheme.typography.labelLarge,
            color      = TextPri,
            fontWeight = FontWeight.Medium
        )

        Spacer(Modifier.width(32.dp))

        // Nav tabs
        DashTab.values().forEach { tab ->
            val isSelected = tab == selected
            val fg = if (isSelected) AccentBlue else TextSec
            val bg = if (isSelected) AccentBlue.copy(alpha = 0.07f) else Color.Transparent

            Row(
                Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(bg)
                    .clickable { onSelect(tab) }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(tab.icon, tab.label, tint = fg, modifier = Modifier.size(15.dp))
                Text(
                    tab.label,
                    style      = MaterialTheme.typography.labelMedium,
                    color      = fg,
                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                )
            }
            Spacer(Modifier.width(4.dp))
        }

        Spacer(Modifier.weight(1f))

        // Period pill
        Box(
            Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(BgDeep)
                .border(BorderStroke(0.5.dp, BorderLight), RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp, vertical = 5.dp)
        ) {
            Text("May 2025", style = MaterialTheme.typography.labelSmall, color = TextSec)
        }
        Spacer(Modifier.width(12.dp))

        // Avatar
        Box(
            Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(50.dp))
                .background(AccentBlue.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Text("DZ", style = MaterialTheme.typography.labelSmall,
                color = AccentBlue, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.width(20.dp))
    }
}


@Composable
fun FinancialDashboard() {
    var selectedTab by remember { mutableStateOf(DashTab.Overview) }

    val txns              = AppDataStore.transactions
    val weeklyData        = AppDataStore.weeklyData
    val monthlyBars       = AppDataStore.monthlyBars
    val categoryBreakdown = AppDataStore.categoryBreakdown

    val positiveCount = txns.count { it.sentiment == Sentiment.POSITIVE }
    val negativeCount = txns.count { it.sentiment == Sentiment.NEGATIVE }
    val totalIncome   = txns.filter { it.amount > 0 }.sumOf { it.amount }
    val totalExpense  = txns.filter { it.amount < 0 }.sumOf { -it.amount }
    val healthScore   = if (txns.isNotEmpty()) positiveCount.toFloat() / txns.size else 0f

    // ✅ Column root — nav on top, scrollable content below
    Column(Modifier.fillMaxSize().background(BgDeep)) {

        TopNav(selectedTab) { selectedTab = it }

        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()          // ✅ fillMaxWidth, NOT fillMaxHeight
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            when (selectedTab) {
                DashTab.Overview -> OverviewTab(
                    healthScore, totalIncome, totalExpense,
                    positiveCount, negativeCount, txns.size,
                    weeklyData   = weeklyData,
                    monthlyBars  = monthlyBars,
                    categoryData = categoryBreakdown
                )
                DashTab.Charts -> ChartsTab(
                    monthlyBars  = monthlyBars,
                    categoryData = categoryBreakdown,
                    weeklyData   = weeklyData
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
//  OverviewTab
// ─────────────────────────────────────────────
@Composable
fun OverviewTab(
    healthScore   : Float,
    totalIncome   : Double,
    totalExpense  : Double,
    positiveCount : Int,
    negativeCount : Int,
    total         : Int,
    weeklyData    : List<model.WeeklySummary>,
    monthlyBars   : List<model.MonthlyBar>,
    categoryData  : Map<String, Double>
) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        StatCard(
            "Total Income",
            "+${"%.2f".format(totalIncome)} DZD",
            AccentGreen,
            Icons.Default.TrendingUp,
            Modifier.weight(1f)
        )
        StatCard(
            "Total Expense",
            "-${"%.2f".format(totalExpense)} DZD",
            AccentRed,
            Icons.Default.TrendingDown,
            Modifier.weight(1f)
        )
        StatCard(
            "Net Balance",
            run { val net = totalIncome - totalExpense; "${if (net >= 0) "+" else ""}${"%.2f".format(net)} DZD" },
            AccentBlue,
            Icons.Default.AccountBalance,
            Modifier.weight(1f)
        )
        StatCard(
            "Transactions",
            "$total txns",
            AccentOrange,
            Icons.Default.List,
            Modifier.weight(1f)
        )
    }

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        DashCard("Spending Health", Modifier.weight(1f)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                HealthGauge(healthScore, Modifier.size(160.dp))
                Spacer(Modifier.height(8.dp))
                val msg = when {
                    healthScore >= 0.6f -> "💰 Financial health looks great!"
                    healthScore >= 0.4f -> "📊 Balanced spending this month."
                    else                -> "⚠️ Many negative transactions detected."
                }
                Text(msg, style = MaterialTheme.typography.bodySmall, color = TextSec)
            }
        }

    }

    DashCard("Income vs Expense Trend", Modifier.fillMaxWidth()) {
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendDot("Income",           AccentGreen)
                LegendDot("Expense (dashed)", AccentRed)
            }
            Spacer(Modifier.height(8.dp))
            LineChart(monthlyBars, Modifier.fillMaxWidth().height(180.dp))
        }
    }

    DashCard("Expense Categories", Modifier.fillMaxWidth()) {
        DonutChart(categoryData, Modifier.fillMaxWidth().height(200.dp))
    }
}

// ─────────────────────────────────────────────
//  ChartsTab
// ─────────────────────────────────────────────
@Composable
fun ChartsTab(
    monthlyBars  : List<model.MonthlyBar>,
    categoryData : Map<String, Double>,
    weeklyData   : List<model.WeeklySummary>
) {
    DashCard("Monthly Income vs Expense Bar Chart", Modifier.fillMaxWidth()) {
        BarChart(monthlyBars, Modifier.fillMaxWidth().height(280.dp))
    }
    DashCard("Income vs Expense Trend Line", Modifier.fillMaxWidth()) {
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendDot("Income",  AccentGreen)
                LegendDot("Expense", AccentRed)
            }
            Spacer(Modifier.height(8.dp))
            LineChart(monthlyBars, Modifier.fillMaxWidth().height(220.dp))
        }
    }
    DashCard("Expense Breakdown Donut", Modifier.fillMaxWidth()) {
        DonutChart(categoryData, Modifier.fillMaxWidth().height(220.dp))
    }

}





@Composable
fun DashCard(
    title    : String,
    modifier : Modifier = Modifier,
    content  : @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(BgCard)
            .border(BorderStroke(0.5.dp, BorderLight), RoundedCornerShape(12.dp))
            .padding(20.dp)
    ) {
        Text(
            title,
            style      = MaterialTheme.typography.labelLarge,
            color      = TextPri,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(14.dp))
        content()
    }
}

@Composable
fun StatCard(
    title    : String,
    value    : String,
    color    : Color,
    icon     : ImageVector,
    modifier : Modifier = Modifier
) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .background(BgCard)
            .border(BorderStroke(0.5.dp, BorderLight), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Row(
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(color.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = color, modifier = Modifier.size(14.dp))
            }
            Text(title,
                style = MaterialTheme.typography.labelSmall,
                color = TextSec)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            value,
            style      = MaterialTheme.typography.titleMedium,
            color      = color,
            fontWeight = FontWeight.Medium    // 500 instead of Bold
        )
    }
}

@Composable
fun RowScope.SentimentBadge(label: String, count: Int, color: Color) {
    Column(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.06f))   // softer fill
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "$count",
            style      = MaterialTheme.typography.headlineSmall,
            color      = color,
            fontWeight = FontWeight.Medium
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSec                          // unified muted label
        )
    }
}