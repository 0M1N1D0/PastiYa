package com.innovarx.pastiya.feature_settings.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppSettingsDao {

    @Query("SELECT * FROM app_settings WHERE id = ${AppSettingsEntity.SINGLETON_ID}")
    fun observe(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = ${AppSettingsEntity.SINGLETON_ID}")
    suspend fun get(): AppSettingsEntity?

    @Update
    suspend fun update(settings: AppSettingsEntity)

    @Query("INSERT OR IGNORE INTO app_settings (id, updated_at) VALUES (${AppSettingsEntity.SINGLETON_ID}, :now)")
    suspend fun ensureRowExists(now: Long)
}
