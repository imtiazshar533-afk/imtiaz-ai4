package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ShopEntryDao {
    @Query("SELECT * FROM shop_entries ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ShopEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: ShopEntry)

    @Query("DELETE FROM shop_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface AutonomousTaskDao {
    @Query("SELECT * FROM autonomous_tasks ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<AutonomousTask>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: AutonomousTask)

    @Update
    suspend fun update(task: AutonomousTask)

    @Query("DELETE FROM autonomous_tasks WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ChatMessageDao {
    @Query("SELECT * FROM chat_messages WHERE featureId = :featureId ORDER BY timestamp ASC")
    fun observeForFeature(featureId: String): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages WHERE featureId = :featureId")
    suspend fun clearForFeature(featureId: String)
}

@Dao
interface UdharEntryDao {
    @Query("SELECT * FROM udhar_entries ORDER BY isSettled ASC, timestamp DESC")
    fun observeAll(): Flow<List<UdharEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: UdharEntry)

    @Update
    suspend fun update(entry: UdharEntry)

    @Query("DELETE FROM udhar_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface AstraMemoryDao {
    @Query("SELECT * FROM astra_memories ORDER BY isPinned DESC, updatedAt DESC")
    fun observeAll(): Flow<List<AstraMemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(memory: AstraMemoryEntity)

    @Update
    suspend fun update(memory: AstraMemoryEntity)

    @Query("DELETE FROM astra_memories WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface AppProfileDao {
    @Query("SELECT * FROM app_profile WHERE id = 1")
    fun observeProfile(): Flow<AppProfileEntity?>

    @Query("SELECT * FROM app_profile WHERE id = 1")
    suspend fun getProfileOnce(): AppProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: AppProfileEntity)
}
