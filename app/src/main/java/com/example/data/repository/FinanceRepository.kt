package com.example.data.repository

import com.example.data.local.SettingsDao
import com.example.data.local.TagDao
import com.example.data.local.TransactionDao
import com.example.data.local.VividBalanceDatabase
import com.example.data.model.AppSettingsEntity
import com.example.data.model.TagEntity
import com.example.data.model.TransactionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class FinanceRepository(
  private val transactionDao: TransactionDao,
  private val settingsDao: SettingsDao,
  private val tagDao: TagDao,
  private val database: VividBalanceDatabase
) {
  val transactions: Flow<List<TransactionEntity>> = transactionDao.getAllTransactions()
  val settings: Flow<AppSettingsEntity?> = settingsDao.getSettings()
  val tags: Flow<List<TagEntity>> = tagDao.getAllTags()

  suspend fun addTransaction(transaction: TransactionEntity) {
    transactionDao.insertTransaction(transaction)
  }

  suspend fun updateTransaction(transaction: TransactionEntity) {
    transactionDao.updateTransaction(transaction)
  }

  suspend fun deleteTransaction(transaction: TransactionEntity) {
    transactionDao.deleteTransaction(transaction)
  }

  suspend fun deleteSeries(seriesId: String, fromTimestamp: Long) {
    transactionDao.deleteSeriesFromTimestamp(seriesId, fromTimestamp)
  }

  suspend fun updateSeries(
    seriesId: String,
    fromTimestamp: Long,
    newAmount: Double,
    newTitle: String,
    newCategory: String,
    newTags: String
  ) {
    transactionDao.updateSeriesFromTimestamp(seriesId, fromTimestamp, newAmount, newTitle, newCategory, newTags)
  }

  suspend fun saveSettings(settings: AppSettingsEntity) {
    settingsDao.insertOrUpdate(settings)
  }

  suspend fun addTag(tag: TagEntity) {
    tagDao.insertTag(tag)
  }

  suspend fun deleteTag(tag: TagEntity) {
    tagDao.deleteTag(tag)
  }

  suspend fun ensureInitialDataLoaded() {
    val existing = settings.first()
    if (existing == null) {
      VividBalanceDatabase.populateInitialData(database)
    }
  }
}
