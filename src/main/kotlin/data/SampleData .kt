package data

object SampleData {
    val transactions      get() = AppDataStore.transactions
    val weeklyData        get() = AppDataStore.weeklyData
    val monthlyBars       get() = AppDataStore.monthlyBars
    val categoryBreakdown get() = AppDataStore.categoryBreakdown
}