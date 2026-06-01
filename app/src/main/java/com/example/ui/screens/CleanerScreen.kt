package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.FileViewModel

@Composable
fun CleanerScreen(
    viewModel: FileViewModel,
    modifier: Modifier = Modifier
) {
    val junkItems by viewModel.scannedJunk.collectAsState()
    val isCleaning by viewModel.isCleaning.collectAsState()

    val totalJunkSize = junkItems.sumOf { it.size }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dashNullSafeDp()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isCleaning) {
            // Dynamic cleaning progress loader state
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(72.dp),
                    color = TrashColor,
                    strokeWidth = 6.dp
                )
                Spacer(Modifier.height(24.dp))
                Text(
                    "Sweeping storage sectors...",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Overwriting cache dumps and cleaning blank nodes",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 32.dp)
                )
            }
        } else if (junkItems.isEmpty()) {
            // Success Clean Completion layout screen
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = ApkColor,
                    modifier = Modifier.size(96.dp)
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    "Storage Fully Optimized!",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "All cash dumps, logs, and empty directories cleared.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        } else {
            // Scanning & Available list of caches to sweep
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Junk File Optimizer", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Sweep safe-to-clean temp cache and residual files", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                Icon(Icons.Filled.CleaningServices, contentDescription = null, tint = TrashColor, modifier = Modifier.size(32.dp))
            }

            Spacer(Modifier.height(20.dp))

            // Large visual sweep card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = TrashColor.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, TrashColor.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Total space reclaimable", fontSize = 12.sp, color = Color.Gray)
                    Text(
                        totalJunkSize.toCompactString(),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black,
                        color = TrashColor
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { viewModel.onRunJunkClean() },
                        colors = ButtonDefaults.buttonColors(containerColor = TrashColor),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("run_cleanup_button")
                    ) {
                        Icon(Icons.Filled.Bolt, contentDescription = null, tint = Color.Black)
                        Spacer(Modifier.width(8.dp))
                        Text("Instant Safe Clean", fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            // Details Lists
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                items(junkItems) { junk ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                when (junk.type) {
                                    "cache" -> Icons.Filled.CloudQueue
                                    "temp" -> Icons.Filled.Timer
                                    "empty_folder" -> Icons.Filled.FolderOpen
                                    else -> Icons.Filled.HistoryToggleOff
                                },
                                contentDescription = null,
                                tint = Color.LightGray,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(junk.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                Text(junk.path, style = MaterialTheme.typography.bodySmall, color = Color.Gray, maxLines = 1)
                            }
                        }
                        Text(
                            if (junk.size == 0L) "0 B" else junk.size.toCompactString(),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = TrashColor
                        )
                    }
                }
            }
        }
    }
}

fun Int.dashNullSafeDp() = this.dp
