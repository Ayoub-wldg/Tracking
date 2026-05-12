package model

import androidx.compose.ui.graphics.Color

data class Transaction(
    val id          : Int,
    val date        : String,
    val description : String,
    val amount      : Double,
    val category    : String,
    val sentiment   : Sentiment   // rule-based, not AI
)

enum class Sentiment(
    val label   : String,
    val emoji   : String,
    val color   : Color,
    val bgColor : Color
) {
    POSITIVE("Positive", "✅", Color(0xFF43A047), Color(0xFF1B2D1E)),
    NEUTRAL ("Neutral",  "⚪", Color(0xFF616161), Color(0xFF1E2426)),
    NEGATIVE("Negative", "🔴", Color(0xFFE53935), Color(0xFF2D1B1B))
}

data class MonthlyBar(
    val month   : String,
    val income  : Double,
    val expense : Double,
    val savings : Double = income - expense
)

data class WeeklySummary(
    val week          : String,
    val positiveCount : Int,
    val neutralCount  : Int,
    val negativeCount : Int,
    val totalIncome   : Double = 0.0,
    val totalExpense  : Double = 0.0
) {
    val total: Int get() = positiveCount + neutralCount + negativeCount
}