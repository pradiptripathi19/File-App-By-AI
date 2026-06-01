package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.FileViewModel

@Composable
fun DashboardScreen(
    viewModel: FileViewModel,
    onNavigateTo: (ExplorerRoute) -> Unit,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.storageStats.collectAsState()
    val favorites by viewModel.favoritePaths.collectAsState()
    val history by viewModel.transferHistory.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dashDp()),
        contentPadding = PaddingValues(bottom = 96.dashDp())
    ) {
        item {
            Spacer(Modifier.height(16.dashDp()))
            // Core Storage Overview Component
            StorageBreakdownCard(
                stats = stats,
                onAnalyzeClick = { onNavigateTo(ExplorerRoute.Analyzer) }
            )
        }

        item {
            Spacer(Modifier.height(20.dashDp()))
            Text(
                "Quick Categories",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dashDp())
            )

            // Dynamic Category Grid
            QuickCategorySection(onCategoryClick = { categoryPath ->
                onNavigateTo(ExplorerRoute.Browser(categoryPath))
            })
        }

        item {
            Spacer(Modifier.height(20.dashDp()))
            // Space Optimization Suggestion Banner
            OptimizationBanner(stats = stats, onCleanupClick = { onNavigateTo(ExplorerRoute.Cleaner) })
        }

        // Favorites / Pinned Shortcuts
        if (favorites.isNotEmpty()) {
            item {
                Spacer(Modifier.height(20.dashDp()))
                Text(
                    "Starred Favorites",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dashDp())
                )
            }
            items(favorites.take(4)) { favPath ->
                val name = favPath.substringAfterLast('/')
                val isDir = !name.contains('.') // simple heuristic

                Surface(
                    onClick = { onNavigateTo(ExplorerRoute.Browser(favPath.substringBeforeLast('/', "/"))) },
                    shape = RoundedCornerShape(12.dashDp()),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dashDp())
                ) {
                    Row(
                        modifier = Modifier.padding(12.dashDp()),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (isDir) Icons.Filled.Folder else Icons.Filled.Star,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(24.dashDp())
                        )
                        Spacer(Modifier.width(12.dashDp()))
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dashDp()))
                    }
                }
            }
        }

        // Recent Operations Log
        if (history.isNotEmpty()) {
            item {
                Spacer(Modifier.height(20.dashDp()))
                Text(
                    "Transfer & Operation History",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dashDp())
                )
            }
            items(history.take(5)) { logItem ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dashDp()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dashDp())
                                .clip(RoundedCornerShape(8.dashDp()))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            val icon = when (logItem.operation) {
                                "COPY" -> Icons.Filled.ContentCopy
                                "MOVE" -> Icons.Filled.DriveFileMove
                                "CREATE_DIR" -> Icons.Filled.CreateNewFolder
                                "CREATE_FILE" -> Icons.Filled.NoteAdd
                                "ZIP", "ZIP_SECURE" -> Icons.Filled.FolderZip
                                "UNZIP" -> Icons.Filled.FolderOpen
                                "SHRED_DELETE" -> Icons.Filled.DeleteForever
                                else -> Icons.Filled.DeleteOutline
                            }
                            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dashDp()))
                        }
                        Spacer(Modifier.width(12.dashDp()))
                        Column {
                            Text(logItem.operation, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            Text(logItem.path.substringAfterLast('/'), style = MaterialTheme.typography.bodySmall, color = Color.Gray, maxLines = 1)
                        }
                    }
                    Text(
                        logItem.timestamp.toDateString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun QuickCategorySection(onCategoryClick: (String) -> Unit) {
    val items = listOf(
        CategoryData("Docs", "/Internal Storage/Documents", DocumentColor, Icons.Filled.Description),
        CategoryData("Downloads", "/Internal Storage/Downloads", ApkColor, Icons.Filled.Download),
        CategoryData("Images", "/Internal Storage/DCIM", ImageColor, Icons.Filled.Image),
        CategoryData("Videos", "/Internal Storage/Movies", VideoColor, Icons.Filled.Movie),
        CategoryData("Audio", "/Internal Storage/Music", MusicColor, Icons.Filled.MusicNote),
        CategoryData("ZIPs", "/Internal Storage/Archives", ArchiveColor, Icons.Filled.FolderZip),
        CategoryData("APKs", "/Internal Storage/APKs", VaultColor, Icons.Filled.Android),
        CategoryData("Backups", "/SD Card", Color(0xFF8E24AA), Icons.Filled.SdCard)
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        val rows = items.chunked(4)
        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                row.forEach { cat ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onCategoryClick(cat.path) }
                    ) {
                        // Styled sleek background box matching HTML categories
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF3E4759).copy(alpha = 0.40f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = null,
                                tint = Color(0xFFD3E3FD), // Gorgeous highlighted primary color
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        
                        Spacer(Modifier.height(8.dp))
                        
                        Text(
                            text = cat.name,
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF909094),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

data class CategoryData(val name: String, val path: String, val color: Color, val icon: ImageVector)

@Composable
fun OptimizationBanner(stats: StorageStats, onCleanupClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dashDp()),
        colors = CardDefaults.cardColors(containerColor = TrashColor.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier.padding(16.dashDp()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dashDp())
                    .clip(CircleShape)
                    .background(TrashColor.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.CleaningServices, contentDescription = null, tint = TrashColor, modifier = Modifier.size(24.dashDp()))
            }
            Spacer(Modifier.width(16.dashDp()))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Junk Cleanup Available",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "${stats.junkSize.toCompactString()} can be cleared safely",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                )
            }
            Button(
                onClick = onCleanupClick,
                colors = ButtonDefaults.buttonColors(containerColor = TrashColor),
                shape = RoundedCornerShape(10.dashDp())
            ) {
                Text("Clean", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

fun Int.dashDp() = this.dp
