package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.FileViewModel

@Composable
fun VaultScreen(
    viewModel: FileViewModel,
    modifier: Modifier = Modifier
) {
    val vaultEntries by viewModel.vaultEntries.collectAsState()
    val vaultUnlocked by viewModel.vaultUnlocked.collectAsState()
    val appSettings by viewModel.appSettings.collectAsState()

    var pinText by remember { mutableStateOf("") }
    var hasError by remember { mutableStateOf(false) }

    val hasPinRegistered = appSettings.lockCode.isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (!vaultUnlocked) {
            // Locked screen presentation
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(VaultColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Security, contentDescription = "Locked Vault", tint = VaultColor, modifier = Modifier.size(48.dp))
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    text = if (hasPinRegistered) "Secure Vault Locked" else "Create Security PIN",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (hasPinRegistered) "Enter your PIN to explore secure local items" 
                           else "Establish a local password protective lock. Keys are never transmitted online.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp)
                )

                Spacer(Modifier.height(24.dp))

                // Passcode text inputs
                OutlinedTextField(
                    value = pinText,
                    onValueChange = { 
                        if (it.length <= 4) {
                            pinText = it
                            hasError = false
                        }
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("4-Digit PIN") },
                    singleLine = true,
                    isError = hasError,
                    modifier = Modifier
                        .width(200.dp)
                        .testTag("vault_pin_input")
                )

                if (hasError) {
                    Spacer(Modifier.height(6.dp))
                    Text("Incorrect PIN. Please retry.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (hasPinRegistered) {
                            val success = viewModel.onVerifyVaultPin(pinText)
                            if (!success) {
                                hasError = true
                                pinText = ""
                            }
                        } else {
                            if (pinText.length == 4) {
                                viewModel.onInitializeVaultLock(pinText)
                            } else {
                                hasError = true
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VaultColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .width(200.dp)
                        .height(48.dp)
                        .testTag("vault_unlock_button")
                ) {
                    Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (hasPinRegistered) "Unlock Vault" else "Create PIN")
                }
            }
        } else {
            // Unlocked active decrypted repository browser is presented
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Secure Vault Unlocked", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Filled.VerifiedUser, contentDescription = "AES-256", tint = TealAccent, modifier = Modifier.size(20.dp))
                    }
                    Text("Files are heavily isolated and localized inside database sectors", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
                IconButton(onClick = { viewModel.lockVault() }, modifier = Modifier.testTag("lock_vault_button")) {
                    Icon(Icons.Filled.Lock, contentDescription = "Lock Secure Folder", tint = VaultColor)
                }
            }

            Spacer(Modifier.height(20.dp))

            if (vaultEntries.isEmpty()) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Filled.FolderZip,
                        contentDescription = "Empty Secure Folder",
                        tint = VaultColor.copy(alpha = 0.2f),
                        modifier = Modifier.size(96.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Vault is empty",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Text(
                        "Encrypt photos inside Explorer mode to isolate them here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 48.dp, vertical = 6.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(vaultEntries) { entity ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(VaultColor.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.EnhancedEncryption, contentDescription = null, tint = VaultColor)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(entity.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    Text("From: ${entity.originalPath}", style = MaterialTheme.typography.bodySmall, color = Color.Gray, maxLines = 1)
                                }
                            }
                            
                            Button(
                                onClick = { viewModel.onDecryptItemSingle(entity.path) },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Icon(Icons.Filled.RestorePage, contentDescription = null, modifier = Modifier.size(12.dp), tint = VaultColor)
                                Spacer(Modifier.width(4.dp))
                                Text("Decrypt", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
