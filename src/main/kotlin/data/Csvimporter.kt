package data

import model.MonthlyBar
import model.Transaction
import model.WeeklySummary

object CsvImporter {

    data class ImportResult(
        val transactions     : List<Transaction>,
        val weeklyData       : List<WeeklySummary>,
        val monthlyBars      : List<MonthlyBar>,
        val categoryBreakdown: Map<String, Double>,
        val errors           : List<String>
        // usedOnnx removed — no AI here
    )

    fun import(
        csvPath    : String,
        onProgress : (Int, Int) -> Unit = { _, _ -> }
    ): ImportResult {

        val errors = mutableListOf<String>()
        val lines  = java.io.File(csvPath).readLines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        if (lines.isEmpty()) return emptyResult("CSV file is empty")

        // Skip header row if present
        val dataLines = if (lines.first().lowercase().startsWith("id")) lines.drop(1) else lines
        val total     = dataLines.size
        val transactions = mutableListOf<Transaction>()

        dataLines.forEachIndexed { idx, line ->
            onProgress(idx + 1, total)
            try {
                val cols = parseCsvLine(line)
                require(cols.size >= 5) { "Expected 5 columns, got ${cols.size}" }

                val id          = cols[0].trim().toInt()
                val date        = cols[1].trim()
                val description = cols[2].trim()
                val amount      = cols[3].trim().toDouble()
                val category    = cols[4].trim()

                // Rule-based classification — no model, no confidence score
                val sentiment = SentimentEngine.classify(description, amount, category)

                transactions += Transaction(
                    id          = id,
                    date        = date,
                    description = description,
                    amount      = amount,
                    category    = category,
                    sentiment   = sentiment
                )
            } catch (e: Exception) {
                errors += "Row ${idx + 2}: ${e.message} → [$line]"
            }
        }

        return ImportResult(
            transactions      = transactions,
            weeklyData        = buildWeeklyData(transactions),
            monthlyBars       = buildMonthlyBars(transactions),
            categoryBreakdown = buildCategoryBreakdown(transactions),
            errors            = errors
        )
    }

    // ── Aggregate builders ────────────────────────────────────────────────

    private fun buildWeeklyData(txns: List<Transaction>): List<WeeklySummary> =
        txns.chunked(7).mapIndexed { i, chunk ->
            WeeklySummary(
                week          = "Week ${i + 1}",
                positiveCount = chunk.count { it.sentiment == model.Sentiment.POSITIVE },
                neutralCount  = chunk.count { it.sentiment == model.Sentiment.NEUTRAL  },
                negativeCount = chunk.count { it.sentiment == model.Sentiment.NEGATIVE },
                totalIncome   = chunk.filter { it.amount > 0 }.sumOf { it.amount },
                totalExpense  = chunk.filter { it.amount < 0 }.sumOf { -it.amount }
            )
        }

    private fun buildMonthlyBars(txns: List<Transaction>): List<MonthlyBar> =
        txns.groupBy { it.date.takeLast(3) }
            .entries.map { (month, rows) ->
                MonthlyBar(
                    month   = month,
                    income  = rows.filter { it.amount > 0 }.sumOf { it.amount },
                    expense = rows.filter { it.amount < 0 }.sumOf { -it.amount }
                )
            }

    private fun buildCategoryBreakdown(txns: List<Transaction>): Map<String, Double> =
        txns.filter { it.amount < 0 }
            .groupBy { it.category }
            .mapValues { (_, rows) -> rows.sumOf { -it.amount } }
            .entries.sortedByDescending { it.value }
            .associate { it.toPair() }

    // ── CSV parser (handles quoted commas) ────────────────────────────────

    private fun parseCsvLine(line: String): List<String> {
        val result   = mutableListOf<String>()
        val current  = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"'              -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> { result += current.toString(); current.clear() }
                else                   -> current.append(ch)
            }
        }
        result += current.toString()
        return result
    }

    private fun emptyResult(msg: String) = ImportResult(
        emptyList(), emptyList(), emptyList(), emptyMap(), listOf(msg)
    )
}