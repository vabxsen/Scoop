package com.scoop.app.ui.screen.home

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scoop.app.R
import com.scoop.app.BuildConfig
import com.scoop.app.ui.theme.Spacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    startUrl: String? = null,
    shareSequence: Int = 0,
    onOpenDownloads: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenInstagram: () -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) {
        viewModel.onInstagramSignInReturn()
        onPauseOrDispose { }
    }
    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(startUrl, shareSequence) {
        if (!startUrl.isNullOrBlank()) viewModel.onUrlChange(startUrl)
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Column(modifier = Modifier.fillMaxSize().padding(Spacing.md)) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.nav_settings))
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = onOpenDownloads) {
                        Icon(Icons.Outlined.VideoLibrary, contentDescription = stringResource(R.string.nav_downloads))
                    }
                }

                Text(
                    stringResource(R.string.app_name),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = Spacing.xxl),
                )

                val urlFieldInteractionSource = remember { MutableInteractionSource() }
                val urlFieldFocused by urlFieldInteractionSource.collectIsFocusedAsState()
                val urlFieldBorderColor = if (urlFieldFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                val urlFieldBorderWidth = if (urlFieldFocused) 2.dp else 1.5.dp

                OutlinedTextField(
                    value = viewModel.url,
                    onValueChange = viewModel::onUrlChange,
                    modifier =
                        Modifier.fillMaxWidth()
                            .padding(top = Spacing.xxl)
                            .border(width = urlFieldBorderWidth, color = urlFieldBorderColor, shape = OutlinedTextFieldDefaults.shape),
                    placeholder = { Text(stringResource(R.string.url_input_placeholder)) },
                    singleLine = true,
                    interactionSource = urlFieldInteractionSource,
                    colors =
                        OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    trailingIcon = {
                        if (viewModel.url.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onUrlChange("") }) {
                                Icon(Icons.Outlined.Clear, contentDescription = stringResource(R.string.action_clear))
                            }
                        }
                    },
                )
                Row(modifier = Modifier.padding(top = Spacing.sm)) {
                    FilterChip(selected = !viewModel.imagesOnly, onClick = { viewModel.selectImagesOnly(false) },
                        label = { Text(stringResource(R.string.mode_media)) }, modifier = Modifier.padding(end = Spacing.sm))
                    FilterChip(selected = viewModel.imagesOnly, onClick = { viewModel.selectImagesOnly(true) },
                        label = { Text(stringResource(R.string.mode_images)) })
                }
                if (BuildConfig.IS_PLAY_BUILD && !viewModel.imagesOnly) {
                    Text(
                        stringResource(R.string.play_direct_media_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = Spacing.sm),
                    )
                }
            }

            Column(
                modifier = Modifier.align(Alignment.BottomEnd).padding(Spacing.lg),
                horizontalAlignment = Alignment.End,
            ) {
                SmallFloatingActionButton(
                    onClick = { clipboardManager.getText()?.text?.let { viewModel.onUrlChange(it) } },
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 1.dp, pressedElevation = 1.dp),
                ) {
                    Icon(Icons.Filled.ContentPaste, contentDescription = stringResource(R.string.action_paste))
                }
                Spacer(modifier = Modifier.height(Spacing.md))
                ExtendedFloatingActionButton(
                    onClick = viewModel::startDownloadFlow,
                    modifier = Modifier.clip(FloatingActionButtonDefaults.extendedFabShape),
                    icon = { Icon(Icons.Filled.Download, contentDescription = null) },
                    text = { Text(stringResource(R.string.action_download)) },
                    elevation =
                        FloatingActionButtonDefaults.elevation(
                            defaultElevation = 0.dp,
                            pressedElevation = 0.dp,
                            focusedElevation = 0.dp,
                            hoveredElevation = 0.dp,
                        ),
                )
            }
        }
    }

    if (viewModel.configureState != ConfigureUiState.Hidden) {
        ConfigureDownloadSheet(viewModel = viewModel, onDismiss = viewModel::dismissConfigureSheet, onOpenDownloads = onOpenDownloads, onOpenInstagram = onOpenInstagram)
    }
}
