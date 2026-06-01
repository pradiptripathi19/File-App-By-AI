package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.FileViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: FileViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appSettings by viewModel.appSettings.collectAsState()
            val selectedTheme = try { ThemeStyle.valueOf(appSettings.theme) } catch (e: Exception) { ThemeStyle.DARK }

            MyApplicationTheme(themeStyle = selectedTheme) {
                MainLayout(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainLayout(viewModel: FileViewModel) {
    val activeRoute by viewModel.activeRoute.collectAsState()
    val appSettings by viewModel.appSettings.collectAsState()
    val clipboard by viewModel.clipboard.collectAsState()

    // Control Side Drawer
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(280.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        // Header info
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = Color.Black)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("File Manager", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Premium Utility v1.2", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                        // Drawer Options
                        NavigationDrawerItem(
                            label = { Text("Storage Analyzer") },
                            selected = activeRoute is ExplorerRoute.Analyzer,
                            onClick = {
                                viewModel.onNavigateTo(ExplorerRoute.Analyzer)
                                scope.launch { drawerState.close() }
                            },
                            icon = { Icon(Icons.Filled.Analytics, contentDescription = null) },
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        NavigationDrawerItem(
                            label = { Text("FTP Remote Server") },
                            selected = activeRoute is ExplorerRoute.Network,
                            onClick = {
                                viewModel.onNavigateTo(ExplorerRoute.Network)
                                scope.launch { drawerState.close() }
                            },
                            icon = { Icon(Icons.Filled.SettingsEthernet, contentDescription = null) },
                            shape = RoundedCornerShape(12.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        NavigationDrawerItem(
                            label = { Text("Settings & Preferences") },
                            selected = activeRoute is ExplorerRoute.Settings,
                            onClick = {
                                viewModel.onNavigateTo(ExplorerRoute.Settings)
                                scope.launch { drawerState.close() }
                            },
                            icon = { Icon(Icons.Filled.Settings, contentDescription = null) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    // Footer terms description
                    Column {
                        Text("Privacy Focused & Offline-first", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.SemiBold)
                        Text("Data is stored securely using local keychains.", fontSize = 10.sp, color = Color.Gray)
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                // Custom Sleek App Bar matching the refined HTML design layout
                Column(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding()
                        .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Beautiful light blue theme highlighted box for the folder logo
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FolderOpen,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            
                            val headerStr = when (activeRoute) {
                                is ExplorerRoute.Dashboard -> "File"
                                is ExplorerRoute.Browser -> "Browser"
                                is ExplorerRoute.Analyzer -> "Analyzer"
                                is ExplorerRoute.Cleaner -> "Cleaner"
                                is ExplorerRoute.Vault -> "Vault"
                                is ExplorerRoute.Network -> "FTP Server"
                                is ExplorerRoute.AiAssistant -> "FileAI"
                                is ExplorerRoute.Settings -> "Preferences"
                                is ExplorerRoute.Search -> "Search"
                            }
                            
                            Text(
                                text = headerStr,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        // Right action items with a subtle active touch response
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    scope.launch {
                                        if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Menu,
                                    contentDescription = "Open Drawer",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            if (activeRoute is ExplorerRoute.Browser) {
                                IconButton(onClick = { viewModel.onToggleHiddenFiles() }) {
                                    Icon(
                                        imageVector = if (appSettings.showHiddenFiles) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                        contentDescription = "Toggle Hidden Folders",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                IconButton(onClick = { viewModel.onNavigateTo(ExplorerRoute.Settings) }) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = "Go Settings",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            bottomBar = {
                // Sleek Custom Navigation Bar styled from the design specifications
                NavigationBar(
                    containerColor = Color(0xFF1E1F23),
                    modifier = Modifier
                        .testTag("bottom_nav_bar")
                        .drawBehind {
                            drawLine(
                                color = Color(0xFF3E4759).copy(alpha = 0.2f),
                                start = androidx.compose.ui.geometry.Offset(0f, 0f),
                                end = androidx.compose.ui.geometry.Offset(size.width, 0f),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                ) {
                    val tabs = listOf(
                        NavigationBarTabItem("Home", ExplorerRoute.Dashboard, Icons.Filled.Home, "nav_dashboard"),
                        NavigationBarTabItem("Files", ExplorerRoute.Browser("/Internal Storage"), Icons.Filled.Folder, "nav_browser"),
                        NavigationBarTabItem("Clean", ExplorerRoute.Cleaner, Icons.Filled.CleaningServices, "nav_cleaner"),
                        NavigationBarTabItem("Vault", ExplorerRoute.Vault, Icons.Filled.EnhancedEncryption, "nav_vault"),
                        NavigationBarTabItem("FileAI", ExplorerRoute.AiAssistant, Icons.Filled.Psychology, "nav_assistant")
                    )

                    tabs.forEach { tab ->
                        val isSel = when (tab.route) {
                            is ExplorerRoute.Dashboard -> activeRoute is ExplorerRoute.Dashboard
                            is ExplorerRoute.Browser -> activeRoute is ExplorerRoute.Browser
                            is ExplorerRoute.Cleaner -> activeRoute is ExplorerRoute.Cleaner
                            is ExplorerRoute.Vault -> activeRoute is ExplorerRoute.Vault
                            is ExplorerRoute.AiAssistant -> activeRoute is ExplorerRoute.AiAssistant
                            else -> false
                        }

                        NavigationBarItem(
                            selected = isSel,
                            onClick = { viewModel.onNavigateTo(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.name) },
                            label = { 
                                Text(
                                    text = tab.name, 
                                    fontSize = 11.sp, 
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                                ) 
                            },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color(0xFFD3E3FD),
                                selectedTextColor = Color(0xFFE3E3E3),
                                indicatorColor = Color(0xFF3E4759),
                                unselectedIconColor = Color(0xFF909094),
                                unselectedTextColor = Color(0xFF909094)
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }
        ) { innerPadding ->
            // View navigation frame
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                AnimatedContent(
                    targetState = activeRoute,
                    transitionSpec = {
                        slideInHorizontally(initialOffsetX = { 300 }) + fadeIn() togetherWith
                        slideOutHorizontally(targetOffsetX = { -300 }) + fadeOut()
                    }
                ) { route ->
                    when (route) {
                        is ExplorerRoute.Dashboard -> DashboardScreen(
                            viewModel = viewModel,
                            onNavigateTo = { viewModel.onNavigateTo(it) }
                        )
                        is ExplorerRoute.Browser -> ExplorerScreen(
                            viewModel = viewModel
                        )
                        is ExplorerRoute.Analyzer -> AnalyzerScreen(
                            viewModel = viewModel
                        )
                        is ExplorerRoute.Cleaner -> CleanerScreen(
                            viewModel = viewModel
                        )
                        is ExplorerRoute.Vault -> VaultScreen(
                            viewModel = viewModel
                        )
                        is ExplorerRoute.Network -> NetworkScreen(
                            viewModel = viewModel
                        )
                        is ExplorerRoute.AiAssistant -> AiAssistantScreen(
                            viewModel = viewModel
                        )
                        is ExplorerRoute.Settings -> SettingsScreen(
                            viewModel = viewModel
                        )
                        is ExplorerRoute.Search -> ExplorerScreen(
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }
}

data class NavigationBarTabItem(
    val name: String,
    val route: ExplorerRoute,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val testTag: String
)
