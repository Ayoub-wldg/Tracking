package data

import model.MonthlyBar
import model.Transaction
import model.WeeklySummary

object AppDataStore {

    var transactions      : List<Transaction>   = defaultTransactions(); private set
    var weeklyData        : List<WeeklySummary> = defaultWeekly();       private set
    var monthlyBars       : List<MonthlyBar>    = defaultMonthly();      private set
    var categoryBreakdown : Map<String, Double> = defaultCategories();   private set

    var isLoading    : Boolean      = false;        private set
    var loadError    : String?      = null;         private set
    var importErrors : List<String> = emptyList();  private set

    private val listeners = mutableListOf<() -> Unit>()
    fun addListener(l: () -> Unit) { listeners += l }
    private fun notifyListeners() = listeners.forEach { it() }

    /**
     * Call from a coroutine / background thread.
     * @param csvPath   full path to transactions CSV file
     * @param onProgress (processed, total) for progress bar UI
     */
    fun loadFromCsv(
        csvPath    : String,
        onProgress : (Int, Int) -> Unit = { _, _ -> }
        // modelDir removed — no AI
    ) {
        isLoading = true
        loadError = null
        notifyListeners()

        try {
            val result = CsvImporter.import(csvPath, onProgress)

            if (result.transactions.isNotEmpty()) {
                transactions      = result.transactions
                weeklyData        = result.weeklyData
                monthlyBars       = result.monthlyBars
                categoryBreakdown = result.categoryBreakdown
            }
            importErrors = result.errors
        } catch (e: Exception) {
            loadError = "Import failed: ${e.message}"
        } finally {
            isLoading = false
            notifyListeners()
        }
    }

    // ── Default fallback data (shown before CSV is loaded) ────────────────

    private fun defaultTransactions(): List<Transaction> {
        val raw = listOf(
            Triple("Monthly Salary Credit",       +3_500.00, "Income"),
            Triple("Netflix Subscription Fee",       -15.99, "Entertainment"),
            Triple("Electricity Bill Payment",      -120.50, "Utilities"),
            Triple("Dividend Payment Received",     +250.00, "Investment"),
            Triple("Grocery Store Purchase",         -87.30, "Food"),
            Triple("Late Payment Penalty",           -35.00, "Fee"),
            Triple("Freelance Project Income",      +800.00, "Income"),
            Triple("Internet Service Bill",          -59.99, "Utilities"),
            Triple("Stock Dividend Income",         +180.00, "Investment"),
            Triple("Overdraft Fee Charged",          -45.00, "Fee"),
            Triple("Rent Payment Transfer",         -950.00, "Housing"),
            Triple("Fuel Station Payment",           -65.00, "Transport"),
            Triple("Bonus Income Received",         +500.00, "Income"),
            Triple("Phone Bill Payment",             -40.00, "Utilities"),
            Triple("Interest Earned on Savings",     +22.50, "Investment"),
            Triple("Restaurant Dining",              -95.00, "Food"),
            Triple("Gym Membership Fee",             -30.00, "Health"),
            Triple("Refund from Online Store",       +45.00, "Shopping"),
            Triple("Transfer to Savings Account",   -300.00, "Savings"),
            Triple("Debt Repayment Instalment",     -200.00, "Debt"),
        )
        val dates = (1..20).map { "${it.toString().padStart(2, '0')} Apr" }

        return raw.mapIndexed { i, (desc, amount, cat) ->
            Transaction(
                id          = i + 1,
                date        = dates[i],
                description = desc,
                amount      = amount,
                category    = cat,
                sentiment   = SentimentEngine.classify(desc, amount, cat)
                // no confidence field
            )
        }
    }

    private fun defaultWeekly() = listOf(
        WeeklySummary("Week 1", 3, 2, 1, 4550.0,  290.49),
        WeeklySummary("Week 2", 2, 3, 3, 202.5,   390.0),
        WeeklySummary("Week 3", 1, 2, 3, 45.0,    625.0),
        WeeklySummary("Week 4", 2, 1, 2, 0.0,     200.0),
    )

    private fun defaultMonthly() = listOf(
        MonthlyBar("Nov", 4_200.0, 2_800.0),
        MonthlyBar("Dec", 5_100.0, 3_600.0),
        MonthlyBar("Jan", 3_800.0, 2_950.0),
        MonthlyBar("Feb", 4_500.0, 3_100.0),
        MonthlyBar("Mar", 4_750.0, 3_400.0),
        MonthlyBar("Apr", 5_050.0, 2_570.49),
    )

    private fun defaultCategories() = mapOf(
        "Housing"       to 950.0,
        "Utilities"     to 220.49,
        "Food"          to 182.30,
        "Transport"     to 65.0,
        "Entertainment" to 15.99,
        "Health"        to 30.0,
        "Debt"          to 200.0,
        "Savings"       to 300.0,
    )
}