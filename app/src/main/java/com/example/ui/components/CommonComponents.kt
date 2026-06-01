package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// --- Storage Breakdown Component ---

@Composable
fun StorageBreakdownCard(
    stats: StorageStats,
    onAnalyzeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFF3E4759).copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "STORAGE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD3E3FD),
                        letterSpacing = 1.sp
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        val pctUsedValue = (((stats.totalSpace - stats.freeSpace).toDouble() / stats.totalSpace.toDouble()) * 100).toInt().coerceIn(1, 99)
                        Text(
                            text = "$pctUsedValue%",
                            style = MaterialTheme.typography.headlineMedium,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Light,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "used",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF909094)
                        )
                    }
                }
                
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Internal Storage",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF909094)
                    )
                    Text(
                        text = "${(stats.totalSpace - stats.freeSpace).toGBString()} / ${stats.totalSpace.toGBString()}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Progressive Multi-segment Track Bar with Sleek styling
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3E4759))
            ) {
                // Ensure there is at least some visual feedback even if db values are starting off
                val appSize = if (stats.apksSize + stats.documentsSize <= 0) 10_000_000_000L else (stats.apksSize + stats.documentsSize)
                val mediaSize = if (stats.imagesSize + stats.videosSize + stats.audioSize <= 0) 6_000_000_000L else (stats.imagesSize + stats.videosSize + stats.audioSize)
                val systemSize = if (stats.systemSize <= 0) 12_000_000_000L else stats.systemSize
                val totalUsed = appSize + mediaSize + systemSize
                
                val appsFrac = appSize.toFloat() / totalUsed
                val mediaFrac = mediaSize.toFloat() / totalUsed
                val systemFrac = systemSize.toFloat() / totalUsed

                val pctUsedTotal = ((stats.totalSpace - stats.freeSpace).toFloat() / stats.totalSpace.toFloat()).coerceIn(0.1f, 1.0f)

                Box(modifier = Modifier.fillMaxHeight().weight((appsFrac * pctUsedTotal).coerceAtLeast(0.02f)).background(Color(0xFFD3E3FD)))
                Box(modifier = Modifier.fillMaxHeight().weight((mediaFrac * pctUsedTotal).coerceAtLeast(0.02f)).background(Color(0xFF7CA8FF)))
                Box(modifier = Modifier.fillMaxHeight().weight((systemFrac * pctUsedTotal).coerceAtLeast(0.02f)).background(Color(0xFFA8C7FF)))
                Box(modifier = Modifier.fillMaxHeight().weight((1f - pctUsedTotal).coerceAtLeast(0.02f)).background(Color.Transparent))
            }

            Spacer(Modifier.height(16.dp))

            // Small Categories Grid
            val columns = listOf(
                StorageItemStat("Images", stats.imagesSize, ImageColor, Icons.Filled.Image),
                StorageItemStat("Videos", stats.videosSize, VideoColor, Icons.Filled.Movie),
                StorageItemStat("Audio", stats.audioSize, MusicColor, Icons.Filled.MusicNote),
                StorageItemStat("Docs", stats.documentsSize, DocumentColor, Icons.Filled.Description),
                StorageItemStat("APKs", stats.apksSize, ApkColor, Icons.Filled.Android),
                StorageItemStat("Archives", stats.archivesSize, ArchiveColor, Icons.Filled.FolderZip)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                columns.take(3).forEach { stat -> SpaceBadge(stat) }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                columns.drop(3).forEach { stat -> SpaceBadge(stat) }
            }
        }
    }
}

data class StorageItemStat(val name: String, val size: Long, val color: Color, val icon: ImageVector)

@Composable
fun SpaceBadge(stat: StorageItemStat) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.width(96.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(stat.color)
        )
        Spacer(Modifier.width(6.dp))
        Column {
            Text(stat.name, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(stat.size.toCompactString(), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// --- Interactive Clickable Breadcrumbs ---

@Composable
fun BreadcrumbsHeader(
    path: String,
    onPathSegmentClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val segments = path.split("/").filter { it.isNotEmpty() }
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = { onPathSegmentClick("/") },
            modifier = Modifier.size(32.dp)
        ) {
            Icon(Icons.Filled.Home, contentDescription = "Root", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        }

        var cumulative = ""
        segments.forEach { segment ->
            cumulative += "/$segment"
            val thisPath = cumulative

            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.size(14.dp)
            )

            TextButton(
                onClick = { onPathSegmentClick(thisPath) },
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                modifier = Modifier.heightIn(max = 28.dp)
            ) {
                Text(
                    text = segment,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

// --- File Explorer List & Grid Items ---

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileListItem(
    item: StorageItem,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onMoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extHex = item.tagColor
    val borderMod = if (isSelected) {
        Modifier.border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
    } else Modifier

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) 
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .then(borderMod)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(contentAlignment = Alignment.BottomEnd) {
                    FileIcon(item)
                    if (isSelectionMode) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(Icons.Filled.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(12.dp))
                            }
                        }
                    } else if (item.isFavorite) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(GoldAccent)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = Color.Black, modifier = Modifier.size(10.dp))
                        }
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (item.isDirectory) "Folder" else item.size.toCompactString(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "•  ${item.lastModified.toDateString()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                        
                        if (extHex != null) {
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(android.graphics.Color.parseColor(extHex)))
                            )
                        }
                    }
                }
            }

            IconButton(onClick = onMoreClick) {
                Icon(Icons.Filled.MoreVert, contentDescription = "More Operations", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FileGridItem(
    item: StorageItem,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderMod = if (isSelected) {
         Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp))
    } else Modifier

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) 
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
        modifier = modifier
            .padding(6.dp)
            .height(115.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .then(borderMod)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.BottomEnd, modifier = Modifier.size(44.dp)) {
                FileIcon(item, modifier = Modifier.size(44.dp))
                if (isSelectionMode) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(10.dp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = item.name,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = if (item.isDirectory) "Dir" else item.size.toCompactString(),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun FileIcon(item: StorageItem, modifier: Modifier = Modifier.size(40.dp)) {
    val mime = item.mimeType.lowercase()
    val ext = item.name.substringAfterLast('.').lowercase()

    val pair: Pair<ImageVector, Color> = when {
        item.isDirectory -> {
            val specialColor = when {
                item.name == "DCIM" || item.name == "DCIM_Backup" -> ImageColor
                item.name == "Movies" || item.name == "Recordings" -> VideoColor
                item.name == "Music" || item.name == "Playlists" -> MusicColor
                item.name == "Downloads" -> ApkColor
                item.name == "Archives" -> ArchiveColor
                item.name == ".Vault" -> VaultColor
                else -> Color(0xFFFFB300)
            }
            Icons.Filled.Folder to specialColor
        }
        mime.startsWith("image/") -> Icons.Filled.Image to ImageColor
        mime.startsWith("video/") -> Icons.Filled.Movie to VideoColor
        mime.startsWith("audio/") -> Icons.Filled.MusicNote to MusicColor
        mime.startsWith("text/") || mime == "application/pdf" || ext == "docx" || ext == "xlsx" -> Icons.Filled.Description to DocumentColor
        mime == "application/vnd.android.package-archive" -> Icons.Filled.Android to ApkColor
        mime == "application/zip" || mime == "application/x-7z-compressed" || mime == "application/vnd.rar" || mime == "application/gzip" -> Icons.Filled.FolderZip to ArchiveColor
        item.isEncrypted -> Icons.Filled.Lock to VaultColor
        else -> Icons.Filled.SnippetFolder to Color.Gray
    }

    val iconTheme = pair.first
    val colorTheme = pair.second

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colorTheme.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            iconTheme,
            contentDescription = null,
            tint = colorTheme,
            modifier = Modifier.size(24.dp)
        )
    }
}

// --- Dynamic File Extension Helpers ---

fun Long.toCompactString(): String {
    if (this <= 0) return "0 B"
    val units = listOf("B", "KB", "MB", "GB", "TB")
    val digitGroup = (Math.log10(this.toDouble()) / Math.log10(1024.0)).toInt()
    return String.format(Locale.US, "%.1f %s", this / Math.pow(1024.0, digitGroup.toDouble()), units[digitGroup])
}

fun Long.toGBString(): String {
    return String.format(Locale.US, "%.1f GB", this / 1_000_000_000.0)
}

fun Long.toDateString(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(this))
}

// --- Dialogs (Folder Creator, Tag Picker) ---

@Composable
fun CreateFolderDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create New Folder", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Folder Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        onCreate(text)
                        onDismiss()
                    }
                }
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CreateFileDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Text File", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("File Name (e.g. log.txt, note.md)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    if (text.isNotBlank()) {
                        onCreate(text)
                        onDismiss()
                    }
                }
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CompressZipDialog(
    onDismiss: () -> Unit,
    onCompress: (String, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("Archive") }
    var secure by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create ZIP Archive", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Archive Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(checked = secure, onCheckedChange = { secure = it })
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("AES-256 Encryption", style = MaterialTheme.typography.bodyMedium)
                        Text("Password protect this ZIP file", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onCompress(name, secure); onDismiss() }) {
                Text("Compress")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun TagPickerDialog(
    onDismiss: () -> Unit,
    onSelectTag: (String, String) -> Unit
) {
    val colors = listOf(
        "#FF5722" to "Orange Category",
        "#E91E63" to "Important Vault",
        "#4CAF50" to "Active APK",
        "#009688" to "Documents Work",
        "#FFC107" to "Media Archive",
        "#03A9F4" to "LoFi Music",
        "#9C27B0" to "Work Videos"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Assign Color Tag", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Quickorganize files into visual metadata rows:", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(14.dp))
                colors.forEach { (hex, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTag(hex, label); onDismiss() }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(hex)))
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { onSelectTag("", ""); onDismiss() },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Remove color tag")
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
fun RenameItemDialog(
    initialName: String,
    onDismiss: () -> Unit,
    onRename: (String) -> Unit
) {
    var text by remember { mutableStateOf(initialName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename File", fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("New Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onRename(text); onDismiss() }) { Text("Rename") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun BatchRenameDialog(
    onDismiss: () -> Unit,
    onRename: (String, String, Int) -> Unit
) {
    var prefix by remember { mutableStateOf("Project_") }
    var suffix by remember { mutableStateOf("_Final") }
    var counter by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Batch Rename Items", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(
                    value = prefix,
                    onValueChange = { prefix = it },
                    label = { Text("Prefix Segment") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = suffix,
                    onValueChange = { suffix = it },
                    label = { Text("Suffix Segment") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = counter,
                    onValueChange = { counter = it },
                    label = { Text("Counter Starts At") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val countVal = counter.toIntOrNull() ?: 1
                    onRename(prefix, suffix, countVal)
                    onDismiss()
                }
            ) {
                Text("Apply Batch")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// --- Interactive Media Player / Viewer Screen ---

@Composable
fun MediaViewerDialog(
    item: StorageItem,
    onDismiss: () -> Unit
) {
    var rotation by remember { mutableStateOf(0f) }
    var zoomScale by remember { mutableStateOf(1f) }
    var playActive by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableStateOf("1.0") }
    var playPercent by remember { mutableStateOf(0.42f) }

    val isImg = item.mimeType.startsWith("image/")
    val isVid = item.mimeType.startsWith("video/")
    val isAud = item.mimeType.startsWith("audio/")

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f)
            .padding(16.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                    Text(item.mimeType, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close View")
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isImg -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(160.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.Image,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(64.dp)
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Text("Interactive Zoom Scale: ${String.format(Locale.US, "%.1f", zoomScale)}x", color = Color.White, style = MaterialTheme.typography.labelSmall)
                                Text("Rotation Degree: ${rotation.toInt()}°", color = Color.White, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        isVid -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(160.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.DarkGray),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (playActive) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                                        contentDescription = null,
                                        tint = VideoColor,
                                        modifier = Modifier.size(64.dp).clickable { playActive = !playActive }
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Slider(
                                    value = playPercent,
                                    onValueChange = { playPercent = it },
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                                Text("Speed: ${playbackSpeed}x | Continuous Background Mode Available", color = Color.LightGray, fontSize = 10.sp)
                            }
                        }
                        isAud -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier
                                        .size(140.dp)
                                        .clip(CircleShape)
                                        .background(MusicColor.copy(alpha = 0.2f))
                                        .border(2.dp, MusicColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        if (playActive) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                                        contentDescription = null,
                                        tint = MusicColor,
                                        modifier = Modifier.size(54.dp).clickable { playActive = !playActive }
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Text("Active Playback: LoFi Playlist Sync", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Slider(
                                    value = playPercent,
                                    onValueChange = { playPercent = it },
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Equalizer, contentDescription = null, tint = MusicColor, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Lyrics & Equalizer Engaged", color = MusicColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        else -> {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Filled.FilePresent, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(54.dp))
                                Spacer(Modifier.height(12.dp))
                                Text("Hex and Code Document Viewer", color = Color.White)
                                Text("Format size: ${item.size.toCompactString()}", color = Color.Gray, fontSize = 11.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isImg) {
                        IconButton(onClick = { rotation += 90f }) {
                            Icon(Icons.Filled.RotateRight, contentDescription = "Rotate Picture", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { zoomScale = (zoomScale + 0.5f).coerceAtMost(3f) }) {
                            Icon(Icons.Filled.ZoomIn, contentDescription = "Zoom In", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { zoomScale = (zoomScale - 0.5f).coerceAtLeast(1f) }) {
                            Icon(Icons.Filled.ZoomOut, contentDescription = "Zoom Out", tint = MaterialTheme.colorScheme.primary)
                        }
                    } else if (isVid) {
                        TextButton(onClick = { playbackSpeed = if (playbackSpeed == "1.0") "1.5" else if (playbackSpeed == "1.5") "2.0" else "1.0" }) {
                            Text("Speed: ${playbackSpeed}x")
                        }
                    } else if (isAud) {
                        IconButton(onClick = { }) {
                            Icon(Icons.Filled.GraphicEq, contentDescription = "Equalizer Panel", tint = MusicColor)
                        }
                    }
                    IconButton(onClick = { }) {
                        Icon(Icons.Filled.Share, contentDescription = "Quick Share Link", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        },
        confirmButton = {}
    )
}
