package com.sallak.app.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.decodeToImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sallak.app.domain.model.route.HomeTabRoute
import com.sallak.app.ui.screens.bottomBarScreens.AlbumsScreen
import com.sallak.app.ui.screens.bottomBarScreens.FilesScreen
import com.sallak.app.ui.screens.bottomBarScreens.HiddenScreen
import com.sallak.app.ui.screens.bottomBarScreens.LibraryScreen
import com.sallak.app.ui.theme.SallakTheme
import com.sallak.app.ui.theme.bottom_sheet_unselected
import com.sallak.app.ui.theme.md_theme_primary
import com.sallak.app.utils.Logger
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import sallak.composeapp.generated.resources.Res
import sallak.composeapp.generated.resources.hidden
import sallak.composeapp.generated.resources.ic_btn_search
import sallak.composeapp.generated.resources.ic_filter
import sallak.composeapp.generated.resources.ic_drawer
import sallak.composeapp.generated.resources.my_albums
import sallak.composeapp.generated.resources.my_files

@Composable
fun HomeScreen(
    onNavigateToSecurityLayers: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onNavigateToAllowedSenders: () -> Unit,
    onNavigateToUploadManager: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
    launchGallery: () -> Unit,
    launchCamera: () -> Unit,
    onOpenAlbumLibrary: () -> Unit,
    onPreviewImage: (String, String, String, String, String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.isLogoutSuccessful) {
        if (state.isLogoutSuccessful) {
            onLogout()
            viewModel.resetLogoutState()
        }
    }

    LaunchedEffect(state.selectedTab) {
        if (state.selectedTab == HomeTab.LIBRARY) {
            viewModel.setSelectedAlbumId("")
        }
    }

    HomeScreenContent(
        state = state,
        modifier = modifier,
        getSectionsList = viewModel::getSectionsList,
        onOpenDrawer = viewModel::onOpenDrawer,
        onCloseDrawer = viewModel::onCloseDrawer,
        onToggleFilterSheet = viewModel::onToggleFilterSheet,
        onTabSelected = viewModel::onTabSelected,
        onAddAlbum = viewModel::createAlbum,
        onAddSection = viewModel::createSection,
        onNavigateToSecurityLayers = {
            viewModel.onCloseDrawer()
            onNavigateToSecurityLayers()
        },
        onNavigateToSubscription = {
            viewModel.onCloseDrawer()
            onNavigateToSubscription()
        },
        onNavigateToAllowedSenders = {
            viewModel.onCloseDrawer()
            onNavigateToAllowedSenders()
        },
        onNavigateToUploadManager = {
            viewModel.onCloseDrawer()
            onNavigateToUploadManager()
        },
        onLogout = { viewModel.onLogout() },
        onBackPressed = {
            viewModel.onTabSelected(HomeTab.LIBRARY)
        },
        onDeleteItem = { id, isAlbum ->
            if (isAlbum) viewModel.deleteAlbum(id)
            else viewModel.deleteSection(id)
        },
        onRenameItem = { id, name, isAlbum ->
            if (isAlbum) viewModel.renameAlbum(id, name)
            else viewModel.renameSection(id, name)
        },
        loadNextPage = viewModel::getLibraryScreenData,
        loadFiles = viewModel::loadFileScreenData,
        setOnLaunchSetting = viewModel::setOnLaunchSetting,
        setImageSourceOptionDialog = {
            scope.launch {
                // Pick multiple files
                val files = FileKit.openFilePicker(
                    type = FileKitType.ImageAndVideo, mode = FileKitMode.Multiple()
                )
                files?.let { files ->
                    viewModel.uploadFile(files = files)
                }
            }
        },
        setPermissionRationalDialog = viewModel::setPermissionRationalDialog,
        launchGallery = launchGallery,
        launchCamera = launchCamera,
        onUploadSelectedImage = viewModel::onLibraryUploadClick,
        clearSelectedImage = viewModel::clearSelectedImage,
        onPreviewImage = onPreviewImage,
        //setShowExitDialog = viewModel::setShowExitDialog,
        onAlbumPress = { albumId ->
            viewModel.setSelectedAlbumId(albumId)
            onOpenAlbumLibrary()
        },
        onDocPicker = { },
        getTrashFiles = viewModel::getTrashFiles,
        clearSelection = viewModel::clearSelection,
        selectAll = viewModel::selectAll,
        deleteSelected = viewModel::deleteSelected,
        restoreSelected = viewModel::restoreSelected,
        onItemClick = viewModel::onItemClick,
        onLongPress = viewModel::onLongPress
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreenContent(
    modifier: Modifier = Modifier,
    state: HomeUiState,
    getSectionsList: () -> Unit,
    onOpenDrawer: () -> Unit,
    onCloseDrawer: () -> Unit,
    onToggleFilterSheet: () -> Unit,
    onTabSelected: (HomeTab) -> Unit,
    onNavigateToSecurityLayers: () -> Unit,
    onNavigateToSubscription: () -> Unit,
    onNavigateToAllowedSenders: () -> Unit,
    onNavigateToUploadManager: () -> Unit,
    onAddSection: (String) -> Unit, //name
    onAlbumPress: (String) -> Unit, //AlbumId
    onAddAlbum: (String, String) -> Unit,
    onDeleteItem: (String, Boolean) -> Unit,  //id, isAlbum
    onRenameItem: (String, String, Boolean) -> Unit, //id, name, isAlbum
    loadNextPage: (Boolean) -> Unit,
    loadFiles: (Boolean) -> Unit,
    onLogout: () -> Unit,
    setOnLaunchSetting: (Boolean) -> Unit = {},
    setImageSourceOptionDialog: (Boolean) -> Unit = {},
    setPermissionRationalDialog: (Boolean) -> Unit = {},
    launchGallery: () -> Unit = {},
    launchCamera: () -> Unit = {},
    onUploadSelectedImage: () -> Unit = {},
    clearSelectedImage: () -> Unit = {},
    onPreviewImage: (String, String, String, String, String) -> Unit,
    onBackPressed: (Boolean) -> Unit = {},
    onDocPicker: () -> Unit = {},
    getTrashFiles: (Boolean) -> Unit = {},
    clearSelection: () -> Unit = {},
    selectAll: () -> Unit = {},
    deleteSelected: () -> Unit = {},
    restoreSelected: () -> Unit = {},
    onItemClick: (String) -> Unit = {},
    onLongPress: (String) -> Unit = {}
    //setShowExitDialog: (Boolean) -> Unit = {}
) {

    val tabNavController = rememberNavController()

    val currentRoute = tabNavController.currentBackStackEntryAsState().value?.destination?.route

    LaunchedEffect(currentRoute) {
        when (currentRoute) {
            "library" -> onTabSelected(HomeTab.LIBRARY)
            "albums" -> onTabSelected(HomeTab.ALBUMS)
            "files" -> onTabSelected(HomeTab.FILES)
            "hidden" -> onTabSelected(HomeTab.HIDDEN)
        }
    }

    val drawerState = rememberDrawerState(
        initialValue = if (state.isDrawerOpen) DrawerValue.Open else DrawerValue.Closed
    )

    // Drive drawer open/close from ViewModel state
    LaunchedEffect(state.isDrawerOpen) {
        if (state.isDrawerOpen) drawerState.open() else drawerState.close()
    }

    // Sync swipe-to-close gesture back to ViewModel
    LaunchedEffect(drawerState.currentValue) {
        if (drawerState.currentValue == DrawerValue.Closed) onCloseDrawer()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        modifier = modifier,
        drawerContent = {
            HomeDrawer(
                state = state,
                onClose = onCloseDrawer,
                onNavigateToSecurityLayers = onNavigateToSecurityLayers,
                onNavigateToSubscription = onNavigateToSubscription,
                onNavigateToAllowedSenders = onNavigateToAllowedSenders,
                onNavigateToUploadManager = onNavigateToUploadManager,
                onLogout = onLogout,
            )
        }) {
        Scaffold(topBar = {
            HomeTopBar(
                state = state,
                onOpenDrawer = onOpenDrawer,
                onToggleFilter = onToggleFilterSheet,
            )
        }, bottomBar = {
            HomeBottomBar(
                selectedTab = state.selectedTab,
                onTabSelected = { tab ->

                    val route = when (tab) {
                        HomeTab.LIBRARY -> HomeTabRoute.Library.route
                        HomeTab.ALBUMS -> HomeTabRoute.Albums.route
                        HomeTab.FILES -> HomeTabRoute.Files.route
                        HomeTab.HIDDEN -> HomeTabRoute.Hidden.route
                    }

                    tabNavController.navigate(route) {
                        popUpTo(tabNavController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier.navigationBarsPadding(),
                setImageSourceOptionDialog = setImageSourceOptionDialog
            )
        }) { paddingValues ->
            Box(
                modifier = Modifier.fillMaxSize().padding(paddingValues)
            ) {
                NavHost(
                    navController = tabNavController,
                    startDestination = HomeTabRoute.Library.route,
                    modifier = Modifier.fillMaxSize()
                ) {

                    composable(HomeTabRoute.Library.route) {
                        LibraryScreen(
                            state = state,
                            loadNextPage = loadNextPage,
                            setOnLaunchSetting = setOnLaunchSetting,
                            setImageSourceOptionDialog = setImageSourceOptionDialog,
                            setPermissionRationalDialog = setPermissionRationalDialog,
                            launchGallery = launchGallery,
                            launchCamera = launchCamera,
                            onUploadSelectedImage = onUploadSelectedImage,
                            clearSelectedImage = clearSelectedImage,
                            onPreviewImage = onPreviewImage
                        )
                    }

                    composable(HomeTabRoute.Albums.route) {
                        AlbumsScreen(
                            state = state,
                            getSectionsList = { getSectionsList() },
                            onAddSection = { name -> onAddSection(name) },
                            onAlbumPress = { albumId -> onAlbumPress(albumId) },
                            onAddAlbum = { name, id -> onAddAlbum(name, id) },
                            onDeleteItem = { id, isAlbum -> onDeleteItem(id, isAlbum) },
                            onRenameItem = { id, name, isAlbum -> onRenameItem(id, name, isAlbum) })
                    }

                    composable(HomeTabRoute.Files.route) {
                        FilesScreen(
                            state = state, onDocPicker = { onDocPicker() }, loadFiles = loadFiles
                        )
                    }

                    composable(HomeTabRoute.Hidden.route) {
                        HiddenScreen(
                            state = state,
                            getTrashFiles = getTrashFiles,
                            clearSelection = clearSelection,
                            selectAll = selectAll,
                            deleteSelected = deleteSelected,
                            restoreSelected = restoreSelected,
                            onItemClick = onItemClick,
                            onLongPress = onLongPress
                        )
                    }
                }

                if (state.error != null) {
                    Logger.d("ERROR_LOG", "ERROR_DEBUG:: ${state.error}")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(
    state: HomeUiState,
    onOpenDrawer: () -> Unit,
    onToggleFilter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        title = {
            val titleRes = when (state.selectedTab) {
                HomeTab.ALBUMS -> Res.string.my_albums
                HomeTab.FILES -> Res.string.my_files
                HomeTab.HIDDEN -> Res.string.hidden
                else -> Res.string.my_files
            }

            if (state.selectedTab !in listOf(HomeTab.LIBRARY, HomeTab.HIDDEN)) {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(titleRes),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        },
        navigationIcon = {
            IconButton(
                onClick = onOpenDrawer,
            ) {
                Image(
                    painter = painterResource(Res.drawable.ic_drawer),
                    contentDescription = "Open menu",
                    modifier = Modifier.background(
                        color = MaterialTheme.colorScheme.primary, shape = CircleShape
                    ).padding(8.dp)
                )
            }
        },
        actions = {
            IconButton(onClick = onToggleFilter) {
                Image(
                    painter = painterResource(Res.drawable.ic_filter),
                    contentDescription = "Filter",
                )
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun HomeBottomBar(
    selectedTab: HomeTab,
    onTabSelected: (HomeTab) -> Unit,
    modifier: Modifier = Modifier,
    setImageSourceOptionDialog: (Boolean) -> Unit
) {

    val selectedColor = md_theme_primary
    val unSelectedColor = bottom_sheet_unselected

    Row(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp).height(IntrinsicSize.Min)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {

        Row(
            modifier = modifier.border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.extraLarge
            ).padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HomeTab.entries.forEach { tab ->

                val isSelected = tab == selectedTab
                val color = if (isSelected) selectedColor else unSelectedColor

                Column(
                    modifier = Modifier.fillMaxHeight().clickable { onTabSelected(tab) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Image(
                        painter = painterResource(tab.icon),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(color)
                    )

                    Text(
                        text = stringResource(tab.label),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontSize = 10.sp, color = color
                        )
                    )
                }
            }
        }

        if (selectedTab == HomeTab.LIBRARY || selectedTab == HomeTab.FILES) {
            Image(
                modifier = Modifier.size(42.dp).clickable {
                    setImageSourceOptionDialog(true)
                }, painter = painterResource(Res.drawable.ic_btn_search), contentDescription = ""
            )
        }
    }
}

// ─── Previews ────────────────────────────────────────────────────────────────

@Preview
@Composable
fun HomeScreenPreview() {
    SallakTheme {
        Surface {
            HomeScreenContent(
                state = HomeUiState(
                    userName = "Hashim Naji",
                    userPhone = "+968 98833471",
                    usedStorageGb = 134.56f,
                    totalStorageGb = 2048f,
                    planName = "Medium Plan",
                ),
                getSectionsList = {},
                onOpenDrawer = {},
                onCloseDrawer = {},
                onToggleFilterSheet = {},
                onTabSelected = {},
                onNavigateToSecurityLayers = {},
                onNavigateToSubscription = {},
                onNavigateToAllowedSenders = {},
                onNavigateToUploadManager = { },
                onAddSection = {},
                onAddAlbum = { _, _ -> },
                onDeleteItem = { _, _ -> },
                onRenameItem = { _, _, _ -> },
                loadNextPage = {},
                loadFiles = {},
                onLogout = {},
                onAlbumPress = {},
                onPreviewImage = { _, _, _, _, _ -> })
        }
    }
}

@Preview
@Composable
fun HomeScreenDrawerOpenPreview() {
    SallakTheme {
        Surface {
            HomeScreenContent(
                state = HomeUiState(
                    userName = "Hashim Naji",
                    userPhone = "+968 98833471",
                    usedStorageGb = 134.56f,
                    totalStorageGb = 2048f,
                    planName = "Medium Plan",
                    isDrawerOpen = true,
                ),
                getSectionsList = {},
                onOpenDrawer = {},
                onCloseDrawer = {},
                onToggleFilterSheet = {},
                onTabSelected = {},
                onNavigateToSecurityLayers = {},
                onNavigateToSubscription = {},
                onNavigateToAllowedSenders = {},
                onNavigateToUploadManager = {},
                onAddSection = {},
                onAddAlbum = { _, _ -> },
                onDeleteItem = { _, _ -> },
                onRenameItem = { _, _, _ -> },
                loadNextPage = {},
                loadFiles = {},
                onLogout = {},
                onAlbumPress = {},
                onPreviewImage = { _, _, _, _, _ -> })
        }
    }
}