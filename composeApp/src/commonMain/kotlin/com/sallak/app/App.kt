package com.sallak.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.sallak.app.ui.screens.auth.AuthEntryScreen
import com.sallak.app.ui.screens.auth.login.AppViewModel
import com.sallak.app.ui.screens.auth.login.LoginScreen
import com.sallak.app.ui.screens.auth.register.EnterNameScreen
import com.sallak.app.ui.screens.auth.register.EnterPhoneScreen
import com.sallak.app.ui.screens.auth.register.OtpScreen
import com.sallak.app.ui.screens.auth.register.RegisterScreen
import com.sallak.app.ui.screens.auth.register.RegisterViewModel
import com.sallak.app.ui.screens.bottomBarScreens.LibraryScreen
import com.sallak.app.ui.screens.drawer.allowSender.AllowedSenderScreen
import com.sallak.app.ui.screens.drawer.uploadSettings.AutoUploadDownloadScreen
import com.sallak.app.ui.screens.home.HomeScreen
import com.sallak.app.ui.screens.home.HomeViewModel
import com.sallak.app.ui.screens.imagePreview.ImagePreviewScreen
import com.sallak.app.ui.theme.SallakTheme
import com.sallak.app.utils.LocalAppLocale
import com.sallak.app.utils.PermissionCallback
import com.sallak.app.utils.PermissionStatus
import com.sallak.app.utils.PermissionType
import com.sallak.app.utils.createPermissionsManager
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.FileKitMode
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.openFilePicker
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel

@Serializable
object AuthEntryDestination

@Serializable
object LoginDestination

@Serializable
object RegisterGraphDestination

@Serializable
object EnterNameDestination

@Serializable
object EnterPhoneDestination

@Serializable
object OtpDestination

@Serializable
object RegisterDestination

@Serializable
object HomeDestination

@Serializable
object UploadManagerDestination

@Serializable
object AllowSenderDestination

@Serializable
data class ImagePreviewDestination(
    val id: String,
    val name: String,
    val albumId: String,
    val albumName: String,
    val albumDate: String,
)

@Serializable
object LibraryDestination

@Composable
@Preview
fun App() {

    val navController = rememberNavController()
    val appViewModel: AppViewModel = koinViewModel()
    val startDestination = appViewModel.startDestination
    val languageCode by appViewModel.languageCode.collectAsStateWithLifecycle()

    val viewModel: HomeViewModel = koinViewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val permissionsManager = createPermissionsManager(object : PermissionCallback {
        override fun onPermissionStatus(
            permissionType: PermissionType, status: PermissionStatus
        ) {
            when (status) {
                PermissionStatus.GRANTED -> {
                    when (permissionType) {
                        PermissionType.CAMERA -> viewModel.setOnLaunchCamera(true)
                        PermissionType.GALLERY -> viewModel.setOnLaunchGallery(true)
                    }
                }

                else -> {
                    viewModel.setPermissionRationalDialog(true)
                }
            }
        }


    })

//    val cameraManager = rememberCameraManager { sharedImage ->
//        coroutineScope.launch {
//
//            sharedImage?.let { image ->
//
//                val bitmap = withContext(Dispatchers.Default) {
//                    image.toImageBitmap() // only for UI
//                }
//
//                val platformFile = image.toPlatformFile() // ✅ NEW
//
//                viewModel.onImageSelected(
//                    file = platformFile, bitmap = bitmap
//                )
//            }
//        }
//    }

//    val galleryManager = rememberGalleryManager { sharedImage ->
//        coroutineScope.launch {
//
//            sharedImage?.let { image ->
//
//                val bitmap = withContext(Dispatchers.Default) {
//                    image.toImageBitmap()
//                }
//
//                val platformFile = image.toPlatformFile()
//
//                viewModel.onImageSelected(
//                    file = platformFile, bitmap = bitmap
//                )
//            }
//        }
//    }
    val scope = rememberCoroutineScope()

    fun pickAndUploadFiles() {
        scope.launch {
            val files = FileKit.openFilePicker(
                type = FileKitType.ImageAndVideo, mode = FileKitMode.Multiple()
            )

            if (!files.isNullOrEmpty()) {
                viewModel.enqueueUpload(files)
            }
        }
    }

//    if (state.launchGallery) {
////        if (permissionsManager.isPermissionGranted(PermissionType.GALLERY)) {
//////            galleryManager.launch()
////
////        } else {
////            permissionsManager.askPermission(PermissionType.GALLERY)
////        }
//        viewModel.setOnLaunchGallery(false)
//    }
//    if (state.launchCamera) {
//        if (permissionsManager.isPermissionGranted(PermissionType.CAMERA)) {
//            scope.launch {
//                val imageFile = FileKit.openFilePicker(type = FileKitType.ImageAndVideo)
//                imageFile?.let { img ->
//                    viewModel.onImageSelected(
//                        file = img, bitmap = img.toImageBitmap()
//                    )
//                }
//            }
//        } else {
//            permissionsManager.askPermission(PermissionType.CAMERA)
//        }
//        viewModel.setOnLaunchCamera(false)
//    }
    if (state.launchSetting) {
        permissionsManager.launchSettings()
        viewModel.setOnLaunchSetting(false)
    }

    CompositionLocalProvider(LocalAppLocale provides languageCode) {
        SallakTheme {
            Surface {
                if (startDestination == null) {
                    // Splash / loading
                    Box(
                        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                } else {
                    NavHost(navController = navController, startDestination = startDestination) {
                        composable<AuthEntryDestination> {
                            AuthEntryScreen(
                                modifier = Modifier.fillMaxSize(),
                                languageCode = languageCode ?: "en",
                                navigateToLogin = {
                                    navController.navigate(LoginDestination)
                                },
                                navigateToRegister = {
                                    navController.navigate(RegisterGraphDestination)
                                },
                                onSwitchLanguage = {
                                    appViewModel.switchLanguage(it)
                                })
                        }
                        composable<LoginDestination> {
                            LoginScreen(
                                languageCode = languageCode ?: "en", onBackArrowClicked = {
                                navController.popBackStack()
                            }, onLoginSuccess = {
                                navController.navigate(HomeDestination) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }, modifier = Modifier.fillMaxSize()
                            )
                        }
                        navigation<RegisterGraphDestination>(startDestination = EnterNameDestination) {
                            composable<EnterNameDestination> { backStackEntry ->
                                val parentEntry = remember(backStackEntry) {
                                    navController.getBackStackEntry<RegisterGraphDestination>()
                                }
                                val viewModel = koinViewModel<RegisterViewModel>(
                                    viewModelStoreOwner = parentEntry
                                )
                                EnterNameScreen(
                                    viewModel = viewModel,
                                    onBackArrowClicked = { navController.popBackStack() },
                                    onProceedClicked = {
                                        navController.navigate(
                                            EnterPhoneDestination
                                        )
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            composable<EnterPhoneDestination> { backStackEntry ->
                                val parentEntry = remember(backStackEntry) {
                                    navController.getBackStackEntry<RegisterGraphDestination>()
                                }
                                val viewModel = koinViewModel<RegisterViewModel>(
                                    viewModelStoreOwner = parentEntry
                                )
                                EnterPhoneScreen(
                                    viewModel = viewModel,
                                    onBackArrowClicked = { navController.popBackStack() },
                                    onProceedClicked = { navController.navigate(OtpDestination) },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            composable<OtpDestination> { backStackEntry ->
                                val parentEntry = remember(backStackEntry) {
                                    navController.getBackStackEntry<RegisterGraphDestination>()
                                }
                                val viewModel = koinViewModel<RegisterViewModel>(
                                    viewModelStoreOwner = parentEntry
                                )
                                OtpScreen(
                                    viewModel = viewModel,
                                    onBackArrowClicked = { navController.popBackStack() },
                                    onProceedClicked = { navController.navigate(RegisterDestination) },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            composable<RegisterDestination> { backStackEntry ->
                                val parentEntry = remember(backStackEntry) {
                                    navController.getBackStackEntry<RegisterGraphDestination>()
                                }
                                val viewModel = koinViewModel<RegisterViewModel>(
                                    viewModelStoreOwner = parentEntry
                                )
                                RegisterScreen(
                                    viewModel = viewModel,
                                    onBackArrowClicked = { navController.popBackStack() },
                                    onRegisterSuccess = {
                                        navController.navigate(LoginDestination) {
                                            popUpTo(AuthEntryDestination) { inclusive = false }
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        composable<HomeDestination> {
                            HomeScreen(
                                onNavigateToSecurityLayers = {},
                                onNavigateToSubscription = {},
                                onNavigateToAllowedSenders = {
                                    navController.navigate(
                                        AllowSenderDestination
                                    )
                                },
                                onNavigateToUploadManager = {
                                    navController.navigate(
                                        UploadManagerDestination
                                    )
                                },
                                onLogout = {
                                    navController.navigate(AuthEntryDestination) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                launchGallery = { pickAndUploadFiles() },
                                launchCamera = { pickAndUploadFiles() },
                                modifier = Modifier.fillMaxSize(),
                                viewModel = viewModel,
                                onPreviewImage = { id, name, albumId, albumName, albumDate ->
                                    navController.navigate(
                                        ImagePreviewDestination(
                                            id,
                                            name,
                                            albumId,
                                            albumName,
                                            albumDate,
                                        )
                                    )
                                },
                                onOpenAlbumLibrary = {
                                    navController.navigate(
                                        LibraryDestination
                                    )
                                })
                        }
                        composable<UploadManagerDestination> {
                            AutoUploadDownloadScreen(
                                onBack = {
                                    navController.navigate(HomeDestination) {
                                        launchSingleTop = true
                                    }
                                })
                        }
                        composable<ImagePreviewDestination> { backStackEntry ->

                            val args = backStackEntry.toRoute<ImagePreviewDestination>()

                            ImagePreviewScreen(
                                imageId = args.id,
                                imageName = args.name,
                                albumId = args.albumId,
                                albumName = args.albumName,
                                albumDate = args.albumDate,
                                homeViewModel = viewModel,
                                onBack = {
                                    navController.navigate(HomeDestination) {
                                        launchSingleTop = true
                                    }
                                },
                                onNavigateToAllowedSender = {
                                    navController.navigate(
                                        AllowSenderDestination
                                    )
                                })
                        }
                        composable<LibraryDestination> { _ ->
                            LibraryScreen(
                                state = state,
                                loadNextPage = viewModel::getLibraryScreenData,
                                onUploadSelectedImage = viewModel::onLibraryUploadClick,
                                clearSelectedImage = viewModel::clearSelectedImage,
                                setOnLaunchSetting = viewModel::setOnLaunchSetting,
                                setImageSourceOptionDialog = { pickAndUploadFiles() },
                                setPermissionRationalDialog = viewModel::setPermissionRationalDialog,
                                launchGallery = ::pickAndUploadFiles,
                                launchCamera = ::pickAndUploadFiles,
                                onPreviewImage = { id, name, albumId, albumName, albumDate ->
                                    navController.navigate(
                                        ImagePreviewDestination(
                                            id,
                                            name,
                                            albumId,
                                            albumName,
                                            albumDate,
                                        )
                                    )
                                },
                                onBackPressed = { navController.popBackStack() })
                        }
                        composable<AllowSenderDestination> {
                            AllowedSenderScreen(
                                onBack = {
                                    navController.navigate(HomeDestination) {
                                        launchSingleTop = true
                                    }
                                })
                        }
                    }
                }
            }
        }
    }
}
