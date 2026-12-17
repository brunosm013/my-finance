package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.AppSettingsEntity
import com.example.data.model.TagEntity
import com.example.data.model.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
  @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
  fun getAllTransactions(): Flow<List<TransactionEntity>>

  @Query("SELECT * FROM transactions WHERE monthYear = :monthYear ORDER BY dayOfMonth ASC, timestamp ASC")
  fun getTransactionsByMonth(monthYear: String): Flow<List<TransactionEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTransaction(transaction: TransactionEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(transactions: List<TransactionEntity>)

  @Update
  suspend fun updateTransaction(transaction: TransactionEntity)

  @Delete
  suspend fun deleteTransaction(transaction: TransactionEntity)

  @Query("DELETE FROM transactions WHERE seriesId = :seriesId AND timestamp >= :fromTimestamp")
  suspend fun deleteSeriesFromTimestamp(seriesId: String, fromTimestamp: Long)

  @Query("UPDATE transactions SET amount = :newAmount, title = :newTitle, category = :newCategory, tags = :newTags WHERE seriesId = :seriesId AND timestamp >= :fromTimestamp")
  suspend fun updateSeriesFromTimestamp(seriesId: String, fromTimestamp: Long, newAmount: Double, newTitle: String, newCategory: String, newTags: String)

  @Query("DELETE FROM transactions")
  suspend fun clearAll()
}

@Dao
interface SettingsDao {
  @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
  fun getSettings(): Flow<AppSettingsEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertOrUpdate(settings: AppSettingsEntity)
}

@Dao
interface TagDao {
  @Query("SELECT * FROM tags ORDER BY name ASC")
  fun getAllTags(): Flow<List<TagEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTag(tag: TagEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertAll(tags: List<TagEntity>)

  @Delete
  suspend fun deleteTag(tag: TagEntity)
}
