package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.FileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplorerScreen(
    viewModel: FileViewModel,
    modifier: Modifier = Modifier
) {
    val currentPath by viewModel.browserPath.collectAsState()
    val filesList by viewModel.directoryFiles.collectAsState()
    val selectedPaths by viewModel.selectedPaths.collectAsState()
    val clipboard by viewModel.clipboard.collectAsState()
    val appSettings by viewModel.appSettings.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    // Dialog state targets
    var showCreateDir by remember { mutableStateOf(false) }
    var showCreateFile by remember { mutableStateOf(false) }
    var showCompressZip by remember { mutableStateOf(false) }
    var showTagPicker by remember { mutableStateOf<String?>(null) }
    var showRenameSingle by remember { mutableStateOf<StorageItem?>(null) }
    var showBatchRename by remember { mutableStateOf(false) }
    var activeViewerItem by remember { mutableStateOf<StorageItem?>(null) }

    // Advanced search filter states
    var filtersExpanded by remember { mutableStateOf(false) }
    val fImages by viewModel.filterImages.collectAsState()
    val fVideos by viewModel.filterVideos.collectAsState()
    val fAudio by viewModel.filterAudio.collectAsState()
    val fDocs by viewModel.filterDocuments.collectAsState()
    val fApks by viewModel.filterApks.collectAsState()
    val fArchives by viewModel.filterArchives.collectAsState()

    val isSelectionMode = selectedPaths.isNotEmpty()

    Column(modifier = modifier.fillMaxSize()) {
        
        // Cumulative Search Bar with Advanced filter toggles
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Search, contentDescription = "Search Icon", tint = Color.Gray)
                    Spacer(Modifier.width(8.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { viewModel.onSearchQueryChanged(it) },
                        placeholder = { Text("Search files & folders...", fontSize = 14.sp) },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("search_bar")
                    )
                    IconButton(onClick = { filtersExpanded = !filtersExpanded }) {
                        Icon(
                            if (filtersExpanded) Icons.Filled.FilterListOff else Icons.Filled.FilterList,
                            contentDescription = "Expand Search Filters"
                        )
                    }
                }

                // Expandable Search Filter Chips
                AnimatedVisibility(visible = filtersExpanded) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = fImages,
                            onClick = { viewModel.filterImages.value = !fImages; viewModel.onSearchQueryChanged(searchQuery) },
                            label = { Text("Images", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = fVideos,
                            onClick = { viewModel.filterVideos.value = !fVideos; viewModel.onSearchQueryChanged(searchQuery) },
                            label = { Text("Videos", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = fAudio,
                            onClick = { viewModel.filterAudio.value = !fAudio; viewModel.onSearchQueryChanged(searchQuery) },
                            label = { Text("Audio", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = fDocs,
                            onClick = { viewModel.filterDocuments.value = !fDocs; viewModel.onSearchQueryChanged(searchQuery) },
                            label = { Text("Docs", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = fApks,
                            onClick = { viewModel.filterApks.value = !fApks; viewModel.onSearchQueryChanged(searchQuery) },
                            label = { Text("APKs", fontSize = 11.sp) }
                        )
                    }
                }
            }
        }

        // Active Breadcrumb header
        BreadcrumbsHeader(
            path = currentPath,
            onPathSegmentClick = { targetSegment -> viewModel.onNavigateTo(ExplorerRoute.Browser(targetSegment)) }
        )

        // Utility control panel row (Toggle View, Sorting selections, Check All)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val layoutType = try { LayoutType.valueOf(appSettings.layoutType) } catch (e: Exception) { LayoutType.LIST }
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { viewModel.onToggleSelectAll(filesList) }
                ) {
                    Icon(
                        if (selectedPaths.size == filesList.size && filesList.isNotEmpty()) Icons.Filled.LibraryAddCheck else Icons.Filled.SelectAll,
                        contentDescription = "Select All"
                    )
                }
                Text(
                    text = if (isSelectionMode) "${selectedPaths.size} selected" else "${filesList.size} items",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelectionMode) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Layout selector: List vs Grid
                IconButton(onClick = {
                    viewModel.onSetLayout(if (layoutType == LayoutType.LIST) LayoutType.GRID else LayoutType.LIST)
                }) {
                    Icon(
                        if (layoutType == LayoutType.LIST) Icons.Filled.GridView else Icons.Filled.List,
                        contentDescription = "Switch Layout"
                    )
                }
                
                // Active Sort details description
                TextButton(
                    onClick = {
                        val currentSort = try { SortType.valueOf(appSettings.sortType) } catch (e: Exception) { SortType.NAME }
                        val currentOrder = try { SortOrder.valueOf(appSettings.sortOrder) } catch (e: Exception) { SortOrder.ASCENDING }
                        val nextSort = when (currentSort) {
                            SortType.NAME -> SortType.SIZE
                            SortType.SIZE -> SortType.DATE
                            SortType.DATE -> SortType.TYPE
                            SortType.TYPE -> SortType.NAME
                        }
                        viewModel.onSetSort(nextSort, currentOrder)
                    }
                ) {
                    Icon(Icons.Filled.SortByAlpha, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(appSettings.sortType, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Main browser content listing
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
        ) {
            if (filesList.isEmpty()) {
                // Friendly Clean Empty State View
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Filled.FolderOff,
                        contentDescription = "Empty Folder",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "No items in this folder",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                val layoutType = try { LayoutType.valueOf(appSettings.layoutType) } catch (e: Exception) { LayoutType.LIST }
                
                if (layoutType == LayoutType.GRID) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        items(filesList) { item ->
                            val isSel = selectedPaths.contains(item.path)
                            FileGridItem(
                                item = item,
                                isSelected = isSel,
                                isSelectionMode = isSelectionMode,
                                onClick = {
                                    if (isSelectionMode) {
                                        viewModel.onToggleSelectItem(item.path)
                                    } else {
                                        if (item.isDirectory) {
                                            viewModel.navigateToSubfolder(item.path)
                                        } else {
                                            activeViewerItem = item
                                        }
                                    }
                                },
                                onLongClick = { viewModel.onToggleSelectItem(item.path) }
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        items(filesList) { item ->
                            val isSel = selectedPaths.contains(item.path)
                            FileListItem(
                                item = item,
                                isSelected = isSel,
                                isSelectionMode = isSelectionMode,
                                onClick = {
                                    if (isSelectionMode) {
                                        viewModel.onToggleSelectItem(item.path)
                                    } else {
                                        if (item.isDirectory) {
                                            viewModel.navigateToSubfolder(item.path)
                                        } else {
                                            activeViewerItem = item
                                        }
                                    }
                                },
                                onLongClick = { viewModel.onToggleSelectItem(item.path) },
                                onFavoriteClick = { viewModel.onToggleFavorite(item.path) },
                                onMoreClick = { showRenameSingle = item }
                            )
                        }
                    }
                }
            }

            // Floating action buttons (Folder Creator / File Creator)
            if (!isSelectionMode) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 24.dp, end = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SmallFloatingActionButton(
                        onClick = { showCreateFile = true },
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.testTag("create_file_fab")
                    ) {
                        Icon(Icons.Filled.NoteAdd, contentDescription = "Add Text Note")
                    }

                    FloatingActionButton(
                        onClick = { showCreateDir = true },
                        containerColor = MaterialTheme.primaryColor(),
                        modifier = Modifier.testTag("create_folder_fab")
                    ) {
                        Icon(Icons.Filled.CreateNewFolder, contentDescription = "Create New Directory", tint = Color.Black)
                    }
                }
            }
        }

        // Active Bottom commands bar (Multi-selection actions)
        AnimatedVisibility(
            visible = isSelectionMode || clipboard != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 8.dp,
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(vertical = 12.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSelectionMode) {
                        IconButton(onClick = { viewModel.onAddToClipboard(isCut = false) }) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy")
                        }
                        IconButton(onClick = { viewModel.onAddToClipboard(isCut = true) }) {
                            Icon(Icons.Filled.ContentCut, contentDescription = "Cut/Move")
                        }
                        IconButton(onClick = { showCompressZip = true }) {
                            Icon(Icons.Filled.FolderZip, contentDescription = "Zip Archives")
                        }
                        IconButton(onClick = { showBatchRename = true }) {
                            Icon(Icons.Filled.DriveFileRenameOutline, contentDescription = "Batch Rename")
                        }
                        IconButton(onClick = { viewModel.onEncryptSelectedToVault() }) {
                            Icon(Icons.Filled.EnhancedEncryption, contentDescription = "Encrypt to Vault")
                        }
                        IconButton(onClick = { showTagPicker = selectedPaths.first() }) {
                            Icon(Icons.Filled.LocalOffer, contentDescription = "Color Tags")
                        }
                        IconButton(
                            onClick = { viewModel.onDeleteSelected(isShred = true) },
                            colors = IconButtonDefaults.iconButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Filled.DeleteForever, contentDescription = "Shred File")
                        }
                    } else if (clipboard != null) {
                        // Paste state handles clipboard entries
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val itemsCount = clipboard?.first?.size ?: 0
                            val isMove = clipboard?.second ?: false
                            Text(
                                "Clipboard: $itemsCount items ready to " + if (isMove) "Move" else "Copy",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = 12.dp)
                            )
                            Row {
                                Button(
                                    onClick = { viewModel.onPasteClipboard() },
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.padding(end = 8.dp)
                                ) {
                                    Icon(Icons.Filled.Assignment, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Paste Here", style = MaterialTheme.typography.labelSmall)
                                }
                                TextButton(onClick = { viewModel.onClearClipboard() }) {
                                    Text("Cancel", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- Interactive Dialogue Renders ---

    if (showCreateDir) {
        CreateFolderDialog(
            onDismiss = { showCreateDir = false },
            onCreate = { viewModel.onCreateFolder(it) }
        )
    }

    if (showCreateFile) {
        CreateFileDialog(
            onDismiss = { showCreateFile = false },
            onCreate = { viewModel.onCreateFile(it, "File generated inside File Manager sandbox.") }
        )
    }

    if (showCompressZip) {
        CompressZipDialog(
            onDismiss = { showCompressZip = false },
            onCompress = { archName, secure -> viewModel.onCompressSelected(archName, secure) }
        )
    }

    showTagPicker?.let { p ->
        TagPickerDialog(
            onDismiss = { showTagPicker = null },
            onSelectTag = { hex, lbl -> viewModel.onSetTag(p, hex, lbl); viewModel.clearSelections() }
        )
    }

    showRenameSingle?.let { item ->
        RenameItemDialog(
            initialName = item.name,
            onDismiss = { showRenameSingle = null },
            onRename = { viewModel.onRename(item.path, it) }
        )
    }

    if (showBatchRename) {
        BatchRenameDialog(
            onDismiss = { showBatchRename = false },
            onRename = { prefix, suffix, counter -> viewModel.onBatchRename(prefix, suffix, counter) }
        )
    }

    activeViewerItem?.let { item ->
        MediaViewerDialog(item = item, onDismiss = { activeViewerItem = null })
    }
}

// Extensions for theming helpers
@Composable
fun MaterialTheme.primaryColor() = this.colorScheme.primary
