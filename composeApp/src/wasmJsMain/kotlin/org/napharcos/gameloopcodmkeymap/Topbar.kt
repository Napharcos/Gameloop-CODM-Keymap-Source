package org.napharcos.gameloopcodmkeymap

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.onClick
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import gameloopcodmkeymap.composeapp.generated.resources.Res
import gameloopcodmkeymap.composeapp.generated.resources.app_name
import org.jetbrains.compose.resources.stringResource
import org.napharcos.gameloopcodmkeymap.theme.Padding
import kotlin.math.roundToInt

@Composable
fun Topbar(
    modifier: Modifier = Modifier,
    scrollState: ScrollState,
    uiState: UiState,
    viewModel: ViewModel
) {
    val density = LocalDensity.current

    Box(modifier = modifier.width(1152.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Padding.extraLarge)
                .background(
                    if (scrollState.value <= with(density) { Padding.medium.toPx() }.roundToInt())
                        Color.Transparent else MaterialTheme.colorScheme.surfaceContainerLow
                )
                .padding(top = Padding.medium)
        ) {
            Box(
                modifier = Modifier
                    .width(768.dp)
                    .padding(top = Padding.large)
                    .align(Alignment.TopStart),
                contentAlignment = Alignment.TopStart
            ) {
                Kofi(uiState, viewModel)
            }

            Title(viewModel)

            Box(
                modifier = Modifier
                    .width(768.dp)
                    .padding(top = Padding.large)
                    .align(Alignment.TopCenter),
                contentAlignment = Alignment.TopEnd
            ) {
                LanguageElement(
                    lang = LocalAppLocale.current
                ) {
                    changeLanguage(it)
                    saveLang(it)
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Title(viewModel: ViewModel) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = Padding.large,
                bottom = Padding.large,
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(Res.string.app_name),
            style = MaterialTheme.typography.headlineMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            modifier = Modifier
                .pointerHoverIcon(PointerIcon.Hand)
                .onClick {
                    viewModel.onLibrariesClick(false)
                    viewModel.onLicenseClick(false)
                }
        )
    }
}