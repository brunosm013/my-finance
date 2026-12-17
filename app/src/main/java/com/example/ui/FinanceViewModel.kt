package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.VividBalanceDatabase
import com.example.data.model.AppSettingsEntity
import com.example.data.model.TagEntity
import com.example.data.model.TransactionEntity
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale

enum class AppTab(val title: String) {
  INICIO("Início"),
  MOVIMENTACOES("Movimentações"),
  PLANEJAMENTO("Planejamento"),
  CONFIGURACOES("Configurações")
}

data class DailyStepItem(
  val day: Int,
  val dayString: String,
  val title: String,
  val amount: Double,
  val isPositive: Boolean,
  val category: String,
  val balanceAfter: Double
)

data class MonthProjection(
  val monthKey: String, // "2026-10"
  val monthDisplayName: String, // "Outubro 2026"
  val isCurrentMonth: Boolean,
  val badgeText: String?,
  val badgeIsWarning: Boolean,
  val totalInflow: Double,
  val totalCosts: Double,
  val totalReserveAllocation: Double,
  val monthSurplus: Double,
  val availableBalanceEnd: Double,
  val totalReserveEnd: Double,
  val dailySteps: List<DailyStepItem> = emptyList()
)

data class IncomeDistribution(
  val totalIncome: Double,
  val costAmount: Double,
  val costPercent: Float,
  val reserveAmount: Double,
  val reservePercent: Float,
  val surplusAmount: Double,
  val surplusPercent: Float
)

data class HorizonMetrics(
  val totalEstimatedAccumulated: Double,
  val percentGrowth: Double,
  val totalToReceive: Double,
  val totalCommitments: Double,
  val totalForReserve: Double,
  val finalReserveProjected: Double,
  val averageMonthlySurplus: Double,
  val projectedWealthAtEnd: Double,
  val peakAmount: Double = 0.0,
  val peakMonthLabel: String = ""
)

data class FinanceUiState(
  val currentTab: AppTab = AppTab.INICIO,
  val selectedMonthKey: String = FinanceViewModel.getCurrentMonthKey(),
  val selectedMonthDisplayName: String = FinanceViewModel.formatMonthKey(FinanceViewModel.getCurrentMonthKey()),
  val availableBalance: Double = 0.00,
  val savedReserveBalance: Double = 0.00,
  val monthInflow: Double = 0.00,
  val monthCosts: Double = 0.00,
  val monthSurplus: Double = 0.00,
  val monthReserveAllocated: Double = 0.00,
  val accumulatedThroughSelectedMonth: Double = 0.00,
  val incomeDistribution: IncomeDistribution = IncomeDistribution(
    totalIncome = 0.00,
    costAmount = 0.00,
    costPercent = 0.0f,
    reserveAmount = 0.00,
    reservePercent = 0.0f,
    surplusAmount = 0.00,
    surplusPercent = 0.0f
  ),
  val upcomingTransactions: List<TransactionEntity> = emptyList(),
  val monthTransactions: List<TransactionEntity> = emptyList(),
  val filteredTransactions: List<TransactionEntity> = emptyList(),
  val activeTypeFilter: String = "Todos",
  val searchQuery: String = "",
  val activeHorizonMonths: Int = 12,
  val horizonMetrics: HorizonMetrics = HorizonMetrics(
    totalEstimatedAccumulated = 0.00,
    percentGrowth = 0.0,
    totalToReceive = 0.00,
    totalCommitments = 0.00,
    totalForReserve = 0.00,
    finalReserveProjected = 0.00,
    averageMonthlySurplus = 0.00,
    projectedWealthAtEnd = 0.00
  ),
  val monthProjections: List<MonthProjection> = emptyList(),
  val planningProjections: List<MonthProjection> = emptyList(),
  val settings: AppSettingsEntity = AppSettingsEntity(),
  val tags: List<TagEntity> = emptyList(),
  val isDarkMode: Boolean = false,
  val showNewTransactionModal: Boolean = false,
  val editingTransaction: TransactionEntity? = null
)

private data class UiControls(
  val tab: AppTab = AppTab.INICIO,
  val selectedMonthKey: String = FinanceViewModel.getCurrentMonthKey(),
  val activeTypeFilter: String = "Todos",
  val searchQuery: String = "",
  val horizonMonths: Int = 12,
  val showNewTransaction: Boolean = false,
  val editingTransaction: TransactionEntity? = null,
  val manualDarkOverride: Boolean? = null
)

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
  private val repository: FinanceRepository

  init {
    val database = VividBalanceDatabase.getDatabase(application, viewModelScope)
    repository = FinanceRepository(
      database.transactionDao(),
      database.settingsDao(),
      database.tagDao(),
      database
    )
    viewModelScope.launch {
      repository.ensureInitialDataLoaded()
    }
  }

  private val _controls = MutableStateFlow(UiControls())

  val uiState: StateFlow<FinanceUiState> = combine(
    repository.transactions,
    repository.settings,
    repository.tags,
    _controls
  ) { transactions, dbSettings, tagsList, controls ->
    val currentSettings = dbSettings ?: AppSettingsEntity()
    val isDark = controls.manualDarkOverride ?: (currentSettings.themeChoice == "dark")

    val monthDisplayName = FinanceViewModel.formatMonthKey(controls.selectedMonthKey)

    // Current Month real calculations strictly from user data
    val currentMonthItems = transactions.filter { it.monthYear == controls.selectedMonthKey }
    val inflowCurrent = currentMonthItems
      .filter { it.type == "ENTRADA" }
      .sumOf { it.amount }
    val expensesCurrent = currentMonthItems
      .filter { it.type == "DESPESA" || it.type == "CARTAO" }
      .sumOf { it.amount }
    val reserveCurrent = currentMonthItems
      .filter { it.type == "GUARDAR" }
      .sumOf { it.amount }
    val resgatesCurrent = currentMonthItems
      .filter { it.type == "RESGATAR" }
      .sumOf { it.amount }

    val surplusCurrent = inflowCurrent - expensesCurrent - reserveCurrent + resgatesCurrent

    val baseIncome = if (inflowCurrent > 0) inflowCurrent else 1.0
    val costPct = if (inflowCurrent > 0) ((expensesCurrent / baseIncome) * 100).toFloat().coerceIn(0f, 100f) else 0f
    val reservePct = if (inflowCurrent > 0) ((reserveCurrent / baseIncome) * 100).toFloat().coerceIn(0f, 100f) else 0f
    val surplusPct = if (inflowCurrent > 0) ((surplusCurrent.coerceAtLeast(0.0) / baseIncome) * 100).toFloat().coerceIn(0f, 100f) else 0f

    val distribution = IncomeDistribution(
      totalIncome = inflowCurrent,
      costAmount = expensesCurrent,
      costPercent = costPct,
      reserveAmount = reserveCurrent,
      reservePercent = reservePct,
      surplusAmount = surplusCurrent,
      surplusPercent = surplusPct
    )

    // Dynamic upcoming transactions
    val upcoming = currentMonthItems
      .filter { it.status == "PREVISTO" }
      .sortedBy { it.dayOfMonth }

    // Filtered transactions for Movimentações
    val filtered = currentMonthItems.filter { item ->
      val matchesType = when (controls.activeTypeFilter) {
        "Entradas" -> item.type == "ENTRADA"
        "Despesas" -> item.type == "DESPESA"
        "Cartão de Crédito" -> item.type == "CARTAO"
        "Guardar" -> item.type == "GUARDAR"
        "Resgatar" -> item.type == "RESGATAR"
        "Alimentação" -> item.category.equals("Alimentação", ignoreCase = true)
        "Moradia" -> item.category.equals("Moradia", ignoreCase = true)
        "Trabalho" -> item.category.equals("Trabalho", ignoreCase = true)
        else -> true
      }
      val matchesSearch = if (controls.searchQuery.isBlank()) true else {
        item.title.contains(controls.searchQuery, ignoreCase = true) ||
          item.category.contains(controls.searchQuery, ignoreCase = true) ||
          item.tags.contains(controls.searchQuery, ignoreCase = true) ||
          (item.note?.contains(controls.searchQuery, ignoreCase = true) ?: false)
      }
      matchesType && matchesSearch
    }.sortedWith(compareByDescending<TransactionEntity> { it.dayOfMonth }.thenByDescending { it.timestamp })

    // Build Predictive Projections based purely on real transactions and initial balances
    val projections = buildProjections(
      startMonthKey = controls.selectedMonthKey,
      horizonCount = controls.horizonMonths,
      allTransactions = transactions,
      initialAvailable = currentSettings.initialAvailableBalance,
      initialReserve = currentSettings.initialReserveBalance
    )
    val planningProjections = buildProjections(
      startMonthKey = FinanceViewModel.getCurrentMonthKey(),
      horizonCount = controls.horizonMonths,
      allTransactions = transactions,
      initialAvailable = currentSettings.initialAvailableBalance,
      initialReserve = currentSettings.initialReserveBalance
    )

    // Horizon metrics are fixed to the current month plus the configured
    // range. Navigating the Dashboard month must not change this estimate.
    val totalToReceive = planningProjections.sumOf { it.totalInflow }
    val totalCommitments = planningProjections.sumOf { it.totalCosts }
    val totalForReserve = planningProjections.sumOf { it.totalReserveAllocation }
    val totalSurplus = planningProjections.sumOf { it.monthSurplus }
    val finalReserve = planningProjections.lastOrNull()?.totalReserveEnd ?: (currentSettings.initialReserveBalance + totalForReserve)
    val avgSurplus = if (planningProjections.isNotEmpty()) totalSurplus / planningProjections.size else 0.0
    val totalEstimated = totalSurplus + totalForReserve
    val finalWealth = (planningProjections.lastOrNull()?.availableBalanceEnd ?: currentSettings.initialAvailableBalance) + finalReserve

    val peakProj = planningProjections.maxByOrNull { it.availableBalanceEnd + it.totalReserveEnd }
    val peakAmount = if (peakProj != null) (peakProj.availableBalanceEnd + peakProj.totalReserveEnd) else 0.0
    val peakMonthLabel = peakProj?.monthDisplayName?.split(" ")?.firstOrNull()?.take(3)?.replaceFirstChar { it.uppercase() } ?: ""

    val horizonMetrics = HorizonMetrics(
      totalEstimatedAccumulated = totalEstimated,
      percentGrowth = if (currentSettings.initialReserveBalance > 0) ((totalEstimated / currentSettings.initialReserveBalance) * 100) else 0.0,
      totalToReceive = totalToReceive,
      totalCommitments = totalCommitments,
      totalForReserve = totalForReserve,
      finalReserveProjected = finalReserve,
      averageMonthlySurplus = avgSurplus,
      projectedWealthAtEnd = finalWealth,
      peakAmount = peakAmount,
      peakMonthLabel = peakMonthLabel
    )

    // Live available and reserve balances taking transactions into account
    val realizedTransactions = transactions.filter { it.status != "PREVISTO" }
    val totalPastInflow = realizedTransactions.filter { it.type == "ENTRADA" }.sumOf { it.amount }
    val totalPastCosts = realizedTransactions.filter { it.type == "DESPESA" || it.type == "CARTAO" }.sumOf { it.amount }
    val totalPastSaved = realizedTransactions.filter { it.type == "GUARDAR" }.sumOf { it.amount }
    val totalPastRedeemed = realizedTransactions.filter { it.type == "RESGATAR" }.sumOf { it.amount }

    val liveAvailable = currentSettings.initialAvailableBalance + totalPastInflow - totalPastCosts - totalPastSaved + totalPastRedeemed
    val liveReserve = currentSettings.initialReserveBalance + totalPastSaved - totalPastRedeemed

    val accumulatedThroughSelectedMonth = currentSettings.initialAvailableBalance + transactions
      .filter { it.monthYear <= controls.selectedMonthKey }
      .sumOf { item ->
        when (item.type) {
          "ENTRADA", "RESGATAR" -> item.amount
          "DESPESA", "CARTAO", "GUARDAR" -> -item.amount
          else -> 0.0
        }
      }

    FinanceUiState(
      currentTab = controls.tab,
      selectedMonthKey = controls.selectedMonthKey,
      selectedMonthDisplayName = monthDisplayName,
      availableBalance = liveAvailable,
      savedReserveBalance = liveReserve,
      monthInflow = inflowCurrent,
      monthCosts = expensesCurrent,
      monthSurplus = surplusCurrent,
      monthReserveAllocated = reserveCurrent,
      accumulatedThroughSelectedMonth = accumulatedThroughSelectedMonth,
      incomeDistribution = distribution,
      upcomingTransactions = upcoming,
      monthTransactions = currentMonthItems,
      filteredTransactions = filtered,
      activeTypeFilter = controls.activeTypeFilter,
      searchQuery = controls.searchQuery,
      activeHorizonMonths = controls.horizonMonths,
      horizonMetrics = horizonMetrics,
      monthProjections = projections,
      planningProjections = planningProjections,
      settings = currentSettings,
      tags = tagsList,
      isDarkMode = isDark,
      showNewTransactionModal = controls.showNewTransaction,
      editingTransaction = controls.editingTransaction
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = FinanceUiState()
  )

  fun selectTab(tab: AppTab) {
    _controls.value = _controls.value.copy(tab = tab)
  }

  fun toggleTheme() {
    val currentDark = uiState.value.isDarkMode
    _controls.value = _controls.value.copy(manualDarkOverride = !currentDark)
  }

  fun setThemeChoice(choice: String) {
    val isDark = when (choice) {
      "dark" -> true
      "light" -> false
      else -> false
    }
    _controls.value = _controls.value.copy(manualDarkOverride = isDark)
    viewModelScope.launch {
      val cur = uiState.value.settings
      repository.saveSettings(cur.copy(themeChoice = choice))
    }
  }

  fun setHorizon(months: Int) {
    val boundedMonths = months.coerceIn(1, 60)
    _controls.value = _controls.value.copy(horizonMonths = boundedMonths)
    viewModelScope.launch {
      val cur = uiState.value.settings
      repository.saveSettings(cur.copy(horizonMonths = boundedMonths))
    }
  }

  fun nextMonth() {
    val next = shiftMonthKey(_controls.value.selectedMonthKey, 1)
    _controls.value = _controls.value.copy(selectedMonthKey = next)
  }

  fun prevMonth() {
    val prev = shiftMonthKey(_controls.value.selectedMonthKey, -1)
    _controls.value = _controls.value.copy(selectedMonthKey = prev)
  }

  fun setTypeFilter(filter: String) {
    _controls.value = _controls.value.copy(activeTypeFilter = filter)
  }

  fun setSearchQuery(query: String) {
    _controls.value = _controls.value.copy(searchQuery = query)
  }

  fun openNewTransactionModal() {
    _controls.value = _controls.value.copy(showNewTransaction = true)
  }

  fun closeNewTransactionModal() {
    _controls.value = _controls.value.copy(showNewTransaction = false)
  }

  fun openEditModal(transaction: TransactionEntity) {
    _controls.value = _controls.value.copy(editingTransaction = transaction)
  }

  fun closeEditModal() {
    _controls.value = _controls.value.copy(editingTransaction = null)
  }

  fun saveTransaction(
    title: String,
    amount: Double,
    type: String,
    category: String,
    account: String,
    recurrence: String,
    totalInstallments: Int?,
    note: String?,
    effectiveDate: Long,
    tags: String
  ) {
    viewModelScope.launch {
      val cal = Calendar.getInstance().apply { timeInMillis = effectiveDate }
      val currentDay = cal.get(Calendar.DAY_OF_MONTH)
      val monthKey = String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
      val effectiveDateIsCurrentOrPast = effectiveDate <= System.currentTimeMillis()
      val seriesId = if (recurrence != "UNICA") "ser_${System.currentTimeMillis()}" else null

      if (recurrence == "PARCELADO" && (totalInstallments ?: 1) > 1) {
        val count = totalInstallments ?: 1
        for (i in 1..count) {
          val mKey = shiftMonthKey(monthKey, i - 1)
          repository.addTransaction(
            TransactionEntity(
              title = title,
              amount = amount,
              type = type,
              category = category,
              account = account,
              timestamp = System.currentTimeMillis() + (i * 1000L),
              monthYear = mKey,
              dayOfMonth = currentDay,
              recurrence = recurrence,
              seriesId = seriesId,
              installmentIndex = i,
              totalInstallments = count,
              status = if (i == 1 && effectiveDateIsCurrentOrPast) "CONCLUIDO" else "PREVISTO",
              note = note,
              tags = tags
            )
          )
        }
      } else if (recurrence == "MENSAL") {
        // A recurring launch remains active through the full supported
        // projection horizon. The user can stop it later by deleting the
        // series from the chosen month onward.
        for (i in 0 until 60) {
          val mKey = shiftMonthKey(monthKey, i)
          repository.addTransaction(
            TransactionEntity(
              title = title,
              amount = amount,
              type = type,
              category = category,
              account = account,
              timestamp = System.currentTimeMillis() + (i * 1000L),
              monthYear = mKey,
              dayOfMonth = currentDay,
              recurrence = recurrence,
              seriesId = seriesId,
              status = if (i == 0 && effectiveDateIsCurrentOrPast) "CONCLUIDO" else "PREVISTO",
              note = note,
              tags = tags
            )
          )
        }
      } else {
        // Single
        repository.addTransaction(
          TransactionEntity(
            title = title,
            amount = amount,
            type = type,
            category = category,
            account = account,
            timestamp = System.currentTimeMillis(),
            monthYear = monthKey,
            dayOfMonth = currentDay,
            recurrence = recurrence,
            status = if (effectiveDateIsCurrentOrPast) "CONCLUIDO" else "PREVISTO",
            note = note,
            tags = tags
          )
        )
      }
      closeNewTransactionModal()
    }
  }

  fun updateTransactionSingle(transaction: TransactionEntity) {
    viewModelScope.launch {
      repository.updateTransaction(transaction)
      closeEditModal()
    }
  }

  fun updateTransactionSeries(transaction: TransactionEntity) {
    viewModelScope.launch {
      if (!transaction.seriesId.isNullOrEmpty()) {
        repository.updateSeries(
          seriesId = transaction.seriesId,
          fromTimestamp = transaction.timestamp,
          newAmount = transaction.amount,
          newTitle = transaction.title,
          newCategory = transaction.category,
          newTags = transaction.tags
        )
      } else {
        repository.updateTransaction(transaction)
      }
      closeEditModal()
    }
  }

  fun deleteTransactionSingle(transaction: TransactionEntity) {
    viewModelScope.launch {
      repository.deleteTransaction(transaction)
      closeEditModal()
    }
  }

  fun deleteTransactionSeries(transaction: TransactionEntity) {
    viewModelScope.launch {
      if (!transaction.seriesId.isNullOrEmpty()) {
        repository.deleteSeries(transaction.seriesId, transaction.timestamp)
      } else {
        repository.deleteTransaction(transaction)
      }
      closeEditModal()
    }
  }

  fun saveSettings(
    initialAvailable: Double,
    initialReserve: Double,
    horizonMonths: Int,
    themeChoice: String
  ) {
    viewModelScope.launch {
      repository.saveSettings(
        AppSettingsEntity(
          id = 1,
          initialAvailableBalance = initialAvailable,
          initialReserveBalance = initialReserve,
          horizonMonths = horizonMonths,
          themeChoice = themeChoice
        )
      )
    }
  }

  fun addTag(name: String, colorHex: String) {
    viewModelScope.launch {
      repository.addTag(TagEntity(name = name, colorHex = colorHex, isCustom = true))
    }
  }

  fun removeTag(tag: TagEntity) {
    viewModelScope.launch {
      repository.deleteTag(tag)
    }
  }

  companion object {
    fun getCurrentMonthKey(): String {
      val cal = Calendar.getInstance()
      return String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun formatMonthKey(key: String): String {
      return try {
        val parts = key.split("-")
        val year = parts[0]
        val month = parts[1].toInt()
        val monthNames = listOf(
          "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
          "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
        )
        "${monthNames[month - 1]} $year"
      } catch (e: Exception) {
        val now = Calendar.getInstance()
        val monthNames = listOf(
          "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
          "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
        )
        "${monthNames[now.get(Calendar.MONTH)]} ${now.get(Calendar.YEAR)}"
      }
    }

    fun shiftMonthKey(key: String, deltaMonths: Int): String {
      return try {
        val parts = key.split("-")
        var year = parts[0].toInt()
        var month = parts[1].toInt() + deltaMonths
        while (month > 12) {
          month -= 12
          year += 1
        }
        while (month < 1) {
          month += 12
          year -= 1
        }
        String.format(Locale.US, "%04d-%02d", year, month)
      } catch (e: Exception) {
        getCurrentMonthKey()
      }
    }

    internal fun buildProjections(
      startMonthKey: String,
      horizonCount: Int,
      allTransactions: List<TransactionEntity>,
      initialAvailable: Double,
      initialReserve: Double
    ): List<MonthProjection> {
      val projections = mutableListOf<MonthProjection>()
      var runningAvailable = initialAvailable
      var runningReserve = initialReserve

      val currentMonthKey = getCurrentMonthKey()

      // Carry the financial state from all months before the selected month.
      // A projection is a continuous ledger; it must not restart from the
      // initial balance when the user navigates to a later month.
      allTransactions
        .filter { it.monthYear < startMonthKey }
        .forEach { item ->
          when (item.type) {
            "ENTRADA" -> runningAvailable += item.amount
            "DESPESA", "CARTAO" -> runningAvailable -= item.amount
            "GUARDAR" -> {
              runningAvailable -= item.amount
              runningReserve += item.amount
            }
            "RESGATAR" -> {
              runningAvailable += item.amount
              runningReserve -= item.amount
            }
          }
        }

      for (i in 0 until horizonCount) {
        val mKey = shiftMonthKey(startMonthKey, i)
        val mName = formatMonthKey(mKey)
        val isCurrent = (mKey == currentMonthKey)

        val monthItems = allTransactions.filter { it.monthYear == mKey }
        val inflow = monthItems.filter { it.type == "ENTRADA" }.sumOf { it.amount }
        val costs = monthItems.filter { it.type == "DESPESA" || it.type == "CARTAO" }.sumOf { it.amount }
        val reserveAlloc = monthItems.filter { it.type == "GUARDAR" }.sumOf { it.amount }
        val resgates = monthItems.filter { it.type == "RESGATAR" }.sumOf { it.amount }

        val monthSurplus = inflow - costs - reserveAlloc + resgates
        runningAvailable += monthSurplus
        runningReserve += reserveAlloc - resgates

        val badgeText = when {
          isCurrent -> "Mês Atual"
          monthSurplus < 0 -> "Déficit mensal de -R$ ${String.format(Locale.US, "%,.0f", -monthSurplus)}"
          else -> null
        }

        val badgeWarning = monthSurplus < 0

        // Build Daily Steps from real transactions
        val steps = mutableListOf<DailyStepItem>()
        var dayBalance = runningAvailable - monthSurplus
        monthItems.sortedBy { it.dayOfMonth }.forEach { item ->
          val isPos = item.type == "ENTRADA" || item.type == "RESGATAR"
          val delta = if (isPos) item.amount else -item.amount
          dayBalance += delta
          steps.add(
            DailyStepItem(
              day = item.dayOfMonth,
              dayString = String.format(Locale.US, "%02d", item.dayOfMonth),
              title = item.title,
              amount = item.amount,
              isPositive = isPos,
              category = item.category,
              balanceAfter = dayBalance
            )
          )
        }

        projections.add(
          MonthProjection(
            monthKey = mKey,
            monthDisplayName = mName,
            isCurrentMonth = isCurrent,
            badgeText = badgeText,
            badgeIsWarning = badgeWarning,
            totalInflow = inflow,
            totalCosts = costs,
            totalReserveAllocation = reserveAlloc,
            monthSurplus = monthSurplus,
            availableBalanceEnd = runningAvailable,
            totalReserveEnd = runningReserve,
            dailySteps = steps
          )
        )
      }

      return projections
    }
  }
}
