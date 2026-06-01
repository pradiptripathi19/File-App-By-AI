package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// --- Room Entities ---

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val path: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "tags")
data class TagEntity(
    @PrimaryKey val path: String,
    val colorHex: String,
    val label: String
)

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val theme: String = "DARK",
    val layoutType: String = "LIST",
    val sortType: String = "NAME",
    val sortOrder: String = "ASCENDING",
    val showHiddenFiles: Boolean = false,
    val lockType: String = "NONE",
    val lockCode: String = "",
    val customFolderColors: String = "" // Json style or CSV
)

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val operation: String, // "COPY", "MOVE", "DELETE", "RENAME", "ZIP", "UNZIP", "SHRED"
    val path: String,
    val destination: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "vault")
data class VaultEntity(
    @PrimaryKey val path: String, // The vault encrypted storage path
    val originalPath: String,
    val name: String,
    val thumbnailBase64: String = ""
)

// --- Room DAOs ---

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites ORDER BY timestamp DESC")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Delete
    suspend fun deleteFavorite(favorite: FavoriteEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE path = :path)")
    suspend fun isFavorite(path: String): Boolean

    @Query("DELETE FROM favorites WHERE path = :path")
    suspend fun deleteFavoriteByPath(path: String)
}

@Dao
interface TagDao {
    @Query("SELECT * FROM tags")
    fun getAllTags(): Flow<List<TagEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTag(tag: TagEntity)

    @Query("DELETE FROM tags WHERE path = :path")
    suspend fun deleteTagByPath(path: String)

    @Query("SELECT * FROM tags WHERE path = :path")
    suspend fun getTagByPath(path: String): TagEntity?
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM settings WHERE id = 1")
    fun getSettingsFlow(): Flow<SettingsEntity?>

    @Query("SELECT * FROM settings WHERE id = 1")
    suspend fun getSettings(): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: SettingsEntity)
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM history ORDER BY timestamp DESC LIMIT 200")
    fun getHistoryFlow(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: HistoryEntity)

    @Query("DELETE FROM history")
    suspend fun clearHistory()
}

@Dao
interface VaultDao {
    @Query("SELECT * FROM vault")
    fun getVaultEntries(): Flow<List<VaultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVault(vault: VaultEntity)

    @Query("DELETE FROM vault WHERE path = :path")
    suspend fun deleteVaultEntry(path: String)

    @Query("SELECT * FROM vault WHERE path = :path")
    suspend fun getVaultEntry(path: String): VaultEntity?
}

// --- App Database ---

@Database(
    entities = [
        FavoriteEntity::class,
        TagEntity::class,
        SettingsEntity::class,
        HistoryEntity::class,
        VaultEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun tagDao(): TagDao
    abstract fun settingsDao(): SettingsDao
    abstract fun historyDao(): HistoryDao
    abstract fun vaultDao(): VaultDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "file_manager_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
