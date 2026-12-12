package com.scoop.app.ui.screen.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.outlined.Update
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.scoop.app.BuildConfig
import com.scoop.app.R
import com.scoop.app.core.update.UpdateCheckState
import com.scoop.app.ui.common.SettingHubRow
import com.scoop.app.ui.common.SettingsScreenTitle
import com.scoop.app.ui.theme.Spacing
import com.scoop.app.util.FileShareUtils
import org.koin.androidx.compose.koinViewModel

private enum class UpdatePhase { IDLE, CHECKING, DOWNLOADING }

private val UpdateCheckState.phase: UpdatePhase
    get() =
        when (this) {
            is UpdateCheckState.Checking -> UpdatePhase.CHECKING
            is UpdateCheckState.Downloading -> UpdatePhase.DOWNLOADING
            else -> UpdatePhase.IDLE
        }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsHubScreen(
    onBack: () -> Unit,
    onOpenMisc: () -> Unit,
    onOpenGeneral: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenImages: () -> Unit,
    onOpenVideoAudio: () -> Unit,
    onOpenStorage: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenAbout: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val updateState = viewModel.updateState

    if (BuildConfig.APP_SELF_UPDATE_ENABLED) {
        LaunchedEffect(updateState) {
            when (val state = updateState) {
                is UpdateCheckState.UpToDate -> {
                    snackbarHostState.showSnackbar(context.getString(R.string.update_up_to_date))
                    viewModel.consumeUpdateState()
                }
                is UpdateCheckState.Error -> {
                    snackbarHostState.showSnackbar(state.message)
                    viewModel.consumeUpdateState()
                }
                is UpdateCheckState.ReadyToInstall -> {
                    FileShareUtils.installApk(context, state.filePath)
                    viewModel.consumeUpdateState()
                }
                else -> Unit
            }
        }
    }

    Scaffold(
        topBar = {
            LargeTopAppBar(
                title = { SettingsScreenTitle(stringResource(R.string.nav_settings)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.action_back)) }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            LazyColumn(
                // The "Check for update" FAB floats over this list rather than living in
                // Scaffold's own FAB slot, so it never insets content on its own. Shrinking the
                // list's own bounds (rather than just adding contentPadding, which only reserves
                // trailing scroll space and leaves the last row exactly where it was) keeps the
                // last row (About) from ending up underneath it.
                modifier = Modifier.padding(bottom = if (BuildConfig.APP_SELF_UPDATE_ENABLED) 96.dp else 0.dp),
                contentPadding = PaddingValues(bottom = Spacing.md),
            ) {
                item {
                    SettingHubRow(
                        title = stringResource(R.string.settings_misc_title),
                        subtitle = stringResource(R.string.settings_misc_subtitle),
                        leadingIcon = Icons.Filled.Settings,
                        onClick = onOpenMisc,
                    )
                }
                item {
                    SettingHubRow(
                        title = stringResource(R.string.settings_general_title),
                        subtitle = stringResource(R.string.settings_general_subtitle),
                        leadingIcon = Icons.Filled.Palette,
                        onClick = onOpenGeneral,
                    )
                }
                item {
                    SettingHubRow(
                        title = stringResource(R.string.settings_downloads_title),
                        subtitle = stringResource(R.string.settings_downloads_subtitle),
                        leadingIcon = Icons.Filled.Download,
                        onClick = onOpenDownloads,
                    )
                }
                item {
                    SettingHubRow(
                        title = stringResource(R.string.mode_images),
                        subtitle = stringResource(R.string.settings_images_subtitle),
                        leadingIcon = Icons.Filled.Image,
                        onClick = onOpenImages,
                    )
                }
                item {
                    SettingHubRow(
                        title = stringResource(R.string.settings_video_audio_title),
                        subtitle = stringResource(R.string.settings_video_audio_hub_subtitle),
                        leadingIcon = Icons.Filled.VideoLibrary,
                        onClick = onOpenVideoAudio,
                    )
                }
                item {
                    SettingHubRow(
                        title = stringResource(R.string.settings_storage_title),
                        subtitle = stringResource(R.string.settings_storage_subtitle),
                        leadingIcon = Icons.Filled.Storage,
                        onClick = onOpenStorage,
                    )
                }
                item {
                    SettingHubRow(
                        title = stringResource(R.string.settings_permissions_title),
                        subtitle = stringResource(R.string.settings_permissions_subtitle),
                        leadingIcon = Icons.Filled.Security,
                        onClick = onOpenPermissions,
                    )
                }
                item {
                    SettingHubRow(
                        title = stringResource(R.string.settings_about_title),
                        subtitle = stringResource(R.string.settings_about_subtitle),
                        leadingIcon = Icons.Filled.Info,
                        onClick = onOpenAbout,
                    )
                }
            }

            if (BuildConfig.APP_SELF_UPDATE_ENABLED) {
                val updatePhase = updateState.phase
                val downloadProgress = (updateState as? UpdateCheckState.Downloading)?.progress ?: 0f
                val animatedProgress by animateFloatAsState(targetValue = downloadProgress, label = "update-progress")

                ExtendedFloatingActionButton(
                    onClick = viewModel::checkForUpdate,
                    modifier =
                        Modifier.align(Alignment.BottomEnd)
                            .padding(24.dp)
                            .clip(FloatingActionButtonDefaults.extendedFabShape),
                    elevation =
                        FloatingActionButtonDefaults.elevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp,
                            focusedElevation = 0.dp,
                            hoveredElevation = 0.dp,
                        ),
                    icon = {
                        AnimatedContent(
                            targetState = updatePhase,
                            label = "update-icon",
                            transitionSpec = {
                                (fadeIn(tween(200)) + scaleIn(tween(200), initialScale = 0.6f)) togetherWith
                                    (fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.6f))
                            },
                        ) { phase ->
                            when (phase) {
                                UpdatePhase.CHECKING -> CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                UpdatePhase.DOWNLOADING ->
                                    CircularProgressIndicator(progress = { animatedProgress }, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                UpdatePhase.IDLE -> Icon(Icons.Outlined.Update, contentDescription = null)
                            }
                        }
                    },
                    text = {
                        AnimatedContent(
                            targetState = updatePhase,
                            label = "update-text",
                            transitionSpec = {
                                (fadeIn(tween(200)) + slideInVertically(tween(200)) { it / 3 }) togetherWith
                                    (fadeOut(tween(150)) + slideOutVertically(tween(150)) { -it / 3 })
                            },
                        ) { phase ->
                            val label =
                                when (phase) {
                                    UpdatePhase.CHECKING -> stringResource(R.string.update_checking)
                                    UpdatePhase.DOWNLOADING -> stringResource(R.string.update_downloading)
                                    UpdatePhase.IDLE -> stringResource(R.string.action_check_for_update)
                                }
                            Text(label)
                        }
                    },
                )
            }
        }
    }
}
