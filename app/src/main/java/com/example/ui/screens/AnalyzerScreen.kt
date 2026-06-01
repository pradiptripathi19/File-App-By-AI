package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.FileViewModel

@Composable
fun AnalyzerScreen(
    viewModel: FileViewModel,
    modifier: Modifier = Modifier
) {
    val stats by viewModel.storageStats.collectAsState()
    val rawFiles by viewModel.directoryFiles.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 96.dp)
    ) {
        item {
            Spacer(Modifier.height(16.dp))
            Text(
                "Storage Disk Analysis",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
        }

        // Expanded Storage breakdown details
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text("Total space allocated", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    Text(stats.totalSpace.toGBString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    
                    Spacer(Modifier.height(16.dp))
                    
                    Text("Partitions & Folders details", style = MaterialTheme.typography.bodySmall, color = Color.Gray, modifier = Modifier.padding(bottom = 12.dp))
                    
                    val items = listOf(
                        Triple("Images folder", stats.imagesSize, ImageColor),
                        Triple("VLOGs & Videos", stats.videosSize, VideoColor),
                        Triple("Songs & Call Recording", stats.audioSize, MusicColor),
                        Triple("PDFs & Doc spreadsheets", stats.documentsSize, DocumentColor),
                        Triple("App Installation APKs", stats.apksSize, ApkColor),
                        Triple("Zipped Archives", stats.archivesSize, ArchiveColor),
                        Triple("Android Operating System", stats.systemSize, Color.Gray)
                    )

                    items.forEach { (name, size, color) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(color))
                                Spacer(Modifier.width(10.dp))
                                Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            }
                            Text(size.toCompactString(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Duplicate Sweeper Card
        item {
            Spacer(Modifier.height(24.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Duplicate Finder", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "Found ${stats.duplicatesCount} secondary mirror copies", 
                                style = MaterialTheme.typography.bodySmall, 
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.Filled.FileCopy, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }

                    Spacer(Modifier.height(16.dp))

                    if (stats.duplicatesCount > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Recoverable size: ${stats.duplicatesSize.toCompactString()}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Button(
                                onClick = { viewModel.onDeleteDuplicates() },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Icon(
                                    Icons.Filled.AutoFixHigh,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = Color.Black
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Sweep Copies", style = MaterialTheme.typography.labelSmall, color = Color.Black)
                            }
                        }
                    } else {
                        Text(
                            "🧹 Perfect! No redundant double copies located in index right now.",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = ApkColor
                        )
                    }
                }
            }
        }

        // Large backups finder
        item {
            Spacer(Modifier.height(24.dp))
            Text(
                "Heavy Files (> 100MB)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        "We spotted ${stats.largeFilesCount} single files exceeding 100MB limit. Consider compressing them inside secure ZIP packages to slash size by up to 35%!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }

        // Hardcoded heavy mock representations
        val heavyFiles = listOf(
            Triple("VLOG_Summer_Weekend_Trip.mp4", 950000000L, "/Internal Storage/Movies"),
            Triple("ubuntu-24.04-desktop-amd64.iso", 4100000000L, "/Internal Storage/Downloads"),
            Triple("Backup_Photos_May2026.zip", 850000000L, "/Internal Storage/Archives")
        )

        items(heavyFiles) { (name, size, p) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(TrashColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Movie, contentDescription = null, tint = TrashColor, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(p, style = MaterialTheme.typography.bodySmall, color = Color.Gray, maxLines = 1)
                }
                Text(size.toCompactString(), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = TrashColor)
            }
        }
    }
}
