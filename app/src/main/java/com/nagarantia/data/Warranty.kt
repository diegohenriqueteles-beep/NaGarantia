package com.nagarantia.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Entity(tableName = "warranties")
data class Warranty(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val photoPath: String?,
    /** Data da compra em epoch day. */
    val purchaseEpochDay: Long,
    val months: Int,
    @ColumnInfo(defaultValue = "0") val days: Int = 0,
) {
    val expiry: LocalDate
        get() = LocalDate.ofEpochDay(purchaseEpochDay).plusMonths(months.toLong()).plusDays(days.toLong())
}

@Dao
interface WarrantyDao {
    @Query("SELECT * FROM warranties")
    fun observeAll(): Flow<List<Warranty>>

    @Query("SELECT * FROM warranties")
    suspend fun getAll(): List<Warranty>

    @Insert
    suspend fun insert(w: Warranty): Long

    @Query("DELETE FROM warranties WHERE id = :id")
    suspend fun delete(id: Long)
}

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE warranties ADD COLUMN days INTEGER NOT NULL DEFAULT 0")
    }
}

@Database(entities = [Warranty::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun warrantyDao(): WarrantyDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext, AppDatabase::class.java, "nagarantia.db"
                ).addMigrations(MIGRATION_1_2).build().also { instance = it }
            }
    }
}
