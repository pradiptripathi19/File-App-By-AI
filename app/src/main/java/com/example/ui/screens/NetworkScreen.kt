package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.FileViewModel

@Composable
fun NetworkScreen(
    viewModel: FileViewModel,
    modifier: Modifier = Modifier
) {
    val ftpActive by viewModel.ftpActive.collectAsState()
    val port by viewModel.ftpPort.collectAsState()
    val user by viewModel.ftpUser.collectAsState()
    val pass by viewModel.ftpPass.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Wireless & Remote Access", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Connect, sync, and transfer files remotely", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Icon(Icons.Filled.SettingsEthernet, contentDescription = null, tint = NetworkColor, modifier = Modifier.size(32.dp))
        }

        Spacer(Modifier.height(24.dp))

        // Large Wireless FTP Server controller
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (ftpActive) TealAccent.copy(alpha = 0.08f) 
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ),
            border = BorderStroke(
                width = 1.dp,
                color = if (ftpActive) TealAccent.copy(alpha = 0.4f) else Color.Transparent
            )
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (ftpActive) TealAccent.copy(alpha = 0.2f) else NetworkColor.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (ftpActive) Icons.Filled.WifiTethering else Icons.Filled.WifiOff,
                                contentDescription = null,
                                tint = if (ftpActive) TealAccent else NetworkColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("FTP Server Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                if (ftpActive) "Server Running Online" else "Server offline",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (ftpActive) TealAccent else Color.Gray
                            )
                        }
                    }

                    Switch(
                        checked = ftpActive,
                        onCheckedChange = { viewModel.onToggleFtpServer() }
                    )
                }

                Spacer(Modifier.height(18.dp))

                AnimatedVisibility(visible = ftpActive) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text("Connection Details", style = MaterialTheme.typography.labelSmall, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        
                        // Main URL pointer
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Link, contentDescription = null, tint = TealAccent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    "ftp://192.168.1.189:$port",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = TealAccent
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        // Credentials details
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Username", fontSize = 10.sp, color = Color.Gray)
                                    Text(user, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            Card(
                                modifier = Modifier.weight(1f),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Password", fontSize = 10.sp, color = Color.Gray)
                                    Text(pass, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        Text(
                            "💡 Tip: Enter the ftp:// address in your PC’s file explorer (Windows Explorer, Finder, or FileZilla) while connected to the same Wi-Fi network to browse mobile storage without wires!",
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            lineHeight = 16.sp
                        )
                    }
                }

                if (!ftpActive) {
                    Text(
                        "Transmit files seamlessly from mobile to laptop over wireless LAN. Fast transfer speed up to 100 Mbps with no internet bandwidth usage.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Remote LAN and SMB Access catalog
        Text(
            "Remote SMB & Cloud Services",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        val remoteServices = listOf(
            Triple("Local NAS Discovery", "Connect to home servers and routers", Icons.Filled.Dns),
            Triple("Windows Shared Folders (SMB)", "Mount PC directories locally", Icons.Filled.Lan),
            Triple("SFTP / SSH Server", "Encrypted terminal storage links", Icons.Filled.VpnKey),
            Triple("WebDAV / FTP Storage", "Hook open remote standard points", Icons.Filled.CloudCircle)
        )

        remoteServices.forEach { (name, desc, icon) ->
            Surface(
                onClick = { /* simulated configuration Dialogs */ },
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(NetworkColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = NetworkColor, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}
