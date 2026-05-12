package data

import model.Sentiment

object SentimentEngine {

    fun classify(description: String, amount: Double, category: String): Sentiment {
        // Rule 1 — income categories are always positive
        if (amount > 0 && category in listOf("Income", "Investment")) return Sentiment.POSITIVE

        // Rule 2 — refunds and cashbacks are positive
        val text = description.lowercase()
        if (amount > 0 && (text.contains("refund") || text.contains("cashback"))) return Sentiment.POSITIVE

        // Rule 3 — penalty / fee / debt are always negative
        if (category in listOf("Fee", "Debt")) return Sentiment.NEGATIVE
        if (text.contains("penalty") || text.contains("overdraft")) return Sentiment.NEGATIVE

        // Rule 4 — necessary fixed costs are neutral
        if (category in listOf("Housing", "Utilities", "Insurance", "Savings")) return Sentiment.NEUTRAL

        // Rule 5 — all other expenses are neutral
        return Sentiment.NEUTRAL
    }
}