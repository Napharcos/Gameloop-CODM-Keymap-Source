package org.napharcos.gameloopcodmkeymap

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import gameloopcodmkeymap.composeapp.generated.resources.Res
import gameloopcodmkeymap.composeapp.generated.resources.close
import gameloopcodmkeymap.composeapp.generated.resources.copied
import gameloopcodmkeymap.composeapp.generated.resources.copyright
import gameloopcodmkeymap.composeapp.generated.resources.libraries
import gameloopcodmkeymap.composeapp.generated.resources.license
import gameloopcodmkeymap.composeapp.generated.resources.source
import gameloopcodmkeymap.composeapp.generated.resources.support
import gameloopcodmkeymap.composeapp.generated.resources.support_description
import kotlinx.browser.window
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.napharcos.gameloopcodmkeymap.icons.close
import org.napharcos.gameloopcodmkeymap.theme.*
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
fun App() {
    val density = LocalDensity.current

    val darkTheme by remember { mutableStateOf(true) }

    var topPadding by remember { mutableStateOf(0.dp) }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = AppTypography(),
    ) {
        LaunchedEffect(Unit) {
            ManageFile.initTexts()
        }

        AppEnvironment {
            val scrollState = rememberScrollState(0)

            val viewModel = viewModel { ViewModel() }

            val uiState by viewModel.uiState.collectAsState()

            LaunchedEffect(uiState.showCopied) {
                if (uiState.showCopied){
                    delay(2.seconds)
                    viewModel.showCopied(false)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .width(1152.dp)
                            .padding(
                                top = Padding.medium,
                                bottom = Padding.medium
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    other = Modifier
                                        .border(Dp.Hairline, MaterialTheme.colorScheme.surfaceContainerHighest, Shape.small)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!uiState.showingLibraries && !uiState.showingLicense)
                                MainScreen(
                                    modifier = Modifier
                                        .padding(top = topPadding),
                                    uiState = uiState,
                                    viewModel = viewModel
                                )
                            else if (uiState.showingLibraries) About(Modifier.padding(top = topPadding))
                            else if (uiState.showingLicense) LicensePage(Modifier.padding(top = topPadding))
                        }
                        Licenses(viewModel)
                    }
                }
                VerticalScrollbar(
                    adapter = rememberScrollbarAdapter(scrollState),
                    style = LocalScrollbarStyle.current.copy(
                        unhoverColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        hoverColor = MaterialTheme.colorScheme.surfaceContainerHighest
                    ),
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                )
                if (uiState.showingLibraries || uiState.showingLicense)
                    Box(
                        modifier = Modifier
                            .width(768.dp)
                            .padding(top = Padding.small + topPadding),
                        contentAlignment = Alignment.TopEnd
                    ) {
                        var onEnter by remember { mutableStateOf(false) }

                        Icon(
                            imageVector = close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .onPointerEvent(PointerEventType.Enter) { onEnter = true }
                                .onPointerEvent(PointerEventType.Exit) { onEnter = false }
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (onEnter) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent)
                                .padding(Padding.small)
                                .onClick {
                                    viewModel.onLibrariesClick(false)
                                    viewModel.onLicenseClick(false)
                                }
                        )
                    }

                Topbar(
                    modifier = Modifier
                        .onSizeChanged { (_, h) ->
                            topPadding = with(density) { h.toDp() }
                        },
                    scrollState = scrollState,
                    uiState = uiState,
                    viewModel = viewModel
                )

                if (uiState.showCopied) Copied()

                if (uiState.showSupportDialog)
                    AlertDialog(
                        onDismissRequest = { viewModel.showSupportDialog(false) },
                        confirmButton = {
                            TextButton(
                                onClick = { viewModel.showSupportDialog(false) }
                            ) { Text(stringResource(Res.string.close), fontSize = 16.sp) }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    viewModel.showSupportDialog(false)
                                    viewModel.showKofiPanel(true)
                                }
                            ) { Text(stringResource(Res.string.support), fontSize = 16.sp) }
                        },
                        text = { Text(stringResource(Res.string.support_description), fontSize = 18.sp) }
                    )
            }
        }
    }
}

@Composable
fun Licenses(
    viewModel: ViewModel
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            ClickableElement(
                text = stringResource(Res.string.license),
                onClick = {
                    viewModel.onLicenseClick(true)
                }
            )
            Text(
                text = stringResource(Res.string.copyright),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
        Column {
            ClickableElement(
                text = stringResource(Res.string.libraries),
                onClick = {
                    viewModel.onLibrariesClick(true)
                }
            )
            ClickableElement(
                text = stringResource(Res.string.source),
                onClick = {
                    window.open("https://github.com/Napharcos/Gameloop-CODM-Keymap-Source", "_blank")
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ClickableElement(
    text: String,
    onClick: () -> Unit
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium.copy(
            color = textButtonLightBlue,
            textDecoration = TextDecoration.Underline
        ),
        modifier = Modifier
            .pointerHoverIcon(PointerIcon.Hand)
            .onClick { onClick() }
    )
}

@Composable
fun LicensePage(modifier: Modifier = Modifier) {
    var license by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        license = Res.readBytes("files/LICENSE.txt").decodeToString()
    }

    Box(
        modifier = modifier
            .width(672.dp)
            .padding(Padding.small),
        contentAlignment = Alignment.TopCenter
    ) {
        SelectionContainer {
            Text(
                text = license,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
            )
        }
    }
}

@Composable
fun Copied() {
    Box(
        modifier = Modifier
            .padding(top = Padding.large)
    ) {
        Box(
            modifier = Modifier
                .clip(Shape.extraLarge)
                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                .padding(Padding.medium)
        ) {
            SelectionContainer {
                Text(
                    text = stringResource(Res.string.copied),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
        }
    }
}