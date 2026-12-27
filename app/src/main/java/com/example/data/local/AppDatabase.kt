package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Database(
    entities = [
        ShopEntry::class,
        AutonomousTask::class,
        ChatMessageEntity::class,
        UdharEntry::class,
        AstraMemoryEntity::class,
        AppProfileEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun shopEntryDao(): ShopEntryDao
    abstract fun autonomousTaskDao(): AutonomousTaskDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun udharEntryDao(): UdharEntryDao
    abstract fun astraMemoryDao(): AstraMemoryDao
    abstract fun appProfileDao(): AppProfileDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `udhar_entries` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `customerName` TEXT NOT NULL,
                        `phone` TEXT NOT NULL,
                        `amountPkr` REAL NOT NULL,
                        `isSettled` INTEGER NOT NULL,
                        `note` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "ALTER TABLE `app_profile` ADD COLUMN `ownerPin` TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `astra_memories` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `content` TEXT NOT NULL,
                        `tag` TEXT NOT NULL,
                        `isPinned` INTEGER NOT NULL,
                        `updatedAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "imtiaz_shar_ai.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { INSTANCE = it }
            }
        }
    }
}

class LocalDataRepository(private val db: AppDatabase) {
    val shopEntries: Flow<List<ShopEntry>> = db.shopEntryDao().observeAll()
    val tasks: Flow<List<AutonomousTask>> = db.autonomousTaskDao().observeAll()
    val udharEntries: Flow<List<UdharEntry>> = db.udharEntryDao().observeAll()
    val astraMemories: Flow<List<AstraMemoryEntity>> = db.astraMemoryDao().observeAll()
    val profile: Flow<AppProfileEntity?> = db.appProfileDao().observeProfile()

    fun observeMessages(featureId: String): Flow<List<ChatMessageEntity>> =
        db.chatMessageDao().observeForFeature(featureId)

    suspend fun addShopEntry(entry: ShopEntry) = db.shopEntryDao().insert(entry)
    suspend fun deleteShopEntry(id: Long) = db.shopEntryDao().deleteById(id)

    suspend fun addTask(task: AutonomousTask) = db.autonomousTaskDao().insert(task)
    suspend fun updateTask(task: AutonomousTask) = db.autonomousTaskDao().update(task)
    suspend fun deleteTask(id: Long) = db.autonomousTaskDao().deleteById(id)

    suspend fun addUdharEntry(entry: UdharEntry) = db.udharEntryDao().insert(entry)
    suspend fun updateUdharEntry(entry: UdharEntry) = db.udharEntryDao().update(entry)
    suspend fun deleteUdharEntry(id: Long) = db.udharEntryDao().deleteById(id)

    suspend fun addAstraMemory(memory: AstraMemoryEntity) = db.astraMemoryDao().insert(memory)
    suspend fun updateAstraMemory(memory: AstraMemoryEntity) = db.astraMemoryDao().update(memory)
    suspend fun deleteAstraMemory(id: Long) = db.astraMemoryDao().deleteById(id)

    suspend fun addMessage(message: ChatMessageEntity) = db.chatMessageDao().insert(message)
    suspend fun clearMessages(featureId: String) = db.chatMessageDao().clearForFeature(featureId)

    suspend fun ensureDefaultProfile() {
        if (db.appProfileDao().getProfileOnce() == null) {
            db.appProfileDao().upsert(AppProfileEntity())
        }
    }

    suspend fun saveProfile(profile: AppProfileEntity) = db.appProfileDao().upsert(profile)
}
