package com.example.data

data class StorageItem(
    val path: String,
    val name: String,
    val isDirectory: Boolean,
    val size: Long,
    val lastModified: Long,
    val mimeType: String,
    val parentPath: String,
    val isFavorite: Boolean = false,
    val tagColor: String? = null,
    val isEncrypted: Boolean = false,
    val appPackage: String? = null, // for APK view
    val appVersion: String? = null // for APK view
)

enum class SortType {
    NAME, DATE, SIZE, TYPE
}

enum class SortOrder {
    ASCENDING, DESCENDING
}

enum class LayoutType {
    LIST, GRID, COMPACT, DETAILED
}

enum class ThemeStyle {
    LIGHT, DARK, AMOLED_BLACK, DYNAMIC_TEAL
}

enum class LockType {
    NONE, PIN, PATTERN, BIOMETRIC
}

sealed class ExplorerRoute {
    object Dashboard : ExplorerRoute()
    data class Browser(val currentPath: String) : ExplorerRoute()
    object Search : ExplorerRoute()
    object Analyzer : ExplorerRoute()
    object Cleaner : ExplorerRoute()
    object Vault : ExplorerRoute()
    object Network : ExplorerRoute()
    object AiAssistant : ExplorerRoute()
    object Settings : ExplorerRoute()
}

data class ChatMessage(
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class StorageStats(
    val totalSpace: Long,
    val freeSpace: Long,
    val usedSpace: Long,
    val imagesSize: Long,
    val videosSize: Long,
    val audioSize: Long,
    val documentsSize: Long,
    val apksSize: Long,
    val archivesSize: Long,
    val systemSize: Long,
    val duplicatesCount: Int,
    val duplicatesSize: Long,
    val junkSize: Long,
    val largeFilesCount: Int
)

data class JunkItem(
    val id: String,
    val name: String,
    val path: String,
    val size: Long,
    val type: String // "cache", "temp", "empty_folder", "residual"
)
