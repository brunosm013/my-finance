package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.AppSettingsEntity
import com.example.data.model.TagEntity
import com.example.data.model.TransactionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
  entities = [TransactionEntity::class, AppSettingsEntity::class, TagEntity::class],
  version = 4,
  exportSchema = false
)
abstract class VividBalanceDatabase : RoomDatabase() {
  abstract fun transactionDao(): TransactionDao
  abstract fun settingsDao(): SettingsDao
  abstract fun tagDao(): TagDao

  companion object {
    val MIGRATION_3_4 = object : androidx.room.migration.Migration(3, 4) {
      override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE transactions ADD COLUMN tags TEXT NOT NULL DEFAULT ''")
      }
    }
    @Volatile
    private var INSTANCE: VividBalanceDatabase? = null

    fun getDatabase(context: Context, scope: CoroutineScope): VividBalanceDatabase {
      return INSTANCE ?: synchronized(this) {
        val instance = Room.databaseBuilder(
          context.applicationContext,
          VividBalanceDatabase::class.java,
          "my_finance_database"
        )
          .addMigrations(MIGRATION_3_4)
          .addCallback(DatabaseCallback(scope))
          .build()
        INSTANCE = instance
        instance
      }
    }

    private class DatabaseCallback(
      private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
      override fun onCreate(db: SupportSQLiteDatabase) {
        super.onCreate(db)
        INSTANCE?.let { database ->
          scope.launch(Dispatchers.IO) {
            populateInitialData(database)
          }
        }
      }
    }

    suspend fun populateInitialData(database: VividBalanceDatabase) {
      // 1. Initial Settings - default to 0.00 without artificial mock values
      val settings = AppSettingsEntity(
        id = 1,
        initialAvailableBalance = 0.00,
        initialReserveBalance = 0.00,
        horizonMonths = 12,
        themeChoice = "system"
      )
      database.settingsDao().insertOrUpdate(settings)

      // 2. Default Tags for user categorization
      val defaultTags = listOf(
        TagEntity("Alimentação", "#BA1A1A"),
        TagEntity("Moradia", "#422AC0"),
        TagEntity("Lazer", "#00505F"),
        TagEntity("Salário", "#006B55"),
        TagEntity("Saúde", "#787586"),
        TagEntity("Trabalho", "#006B55"),
        TagEntity("Reserva", "#06B6D4"),
        TagEntity("Cartão", "#5B48D9")
      )
      database.tagDao().insertAll(defaultTags)

      // No fake transactions created - user enters real data!
    }
  }
}
