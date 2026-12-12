package org.napharcos.gameloopcodmkeymap

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.HtmlElementView
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import gameloopcodmkeymap.composeapp.generated.resources.Res
import gameloopcodmkeymap.composeapp.generated.resources.kofi
import gameloopcodmkeymap.composeapp.generated.resources.support
import kotlinx.browser.document
import kotlinx.browser.window
import org.jetbrains.compose.resources.imageResource
import org.jetbrains.compose.resources.stringResource
import org.napharcos.gameloopcodmkeymap.theme.Padding
import org.napharcos.gameloopcodmkeymap.theme.Shape
import org.napharcos.gameloopcodmkeymap.theme.textButtonLightBlue
import org.w3c.dom.HTMLIFrameElement
import kotlin.math.roundToInt

@OptIn(ExperimentalComposeUiApi::class, ExperimentalFoundationApi::class)
@Composable
fun Kofi(
    uiState: UiState,
    viewModel: ViewModel
) {
    val density = LocalDensity.current

    var position by remember { mutableStateOf(IntOffset.Zero) }

    Column(
        modifier = Modifier
            .width(400.dp)
            .onGloballyPositioned {
                position = it.positionInRoot().run {
                    IntOffset(x.toInt(), y.toInt())
                }
            }
    ) {
        Button(
            onClick = { viewModel.showKofiPanel(true) },
            contentPadding = PaddingValues(Padding.mini),
            modifier = Modifier
                .height(48.dp)
                .width(180.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    bitmap = imageResource(Res.drawable.kofi),
                    contentDescription = stringResource(Res.string.support),
                    modifier = Modifier.size(34.dp)
                )
                Text(
                    text = stringResource(Res.string.support),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.DarkGray,
                    ),
                    fontSize = 18.sp,
                )
            }
        }

        if (uiState.showKofiPanel) {
            Popup(
                alignment = Alignment.TopStart,
                onDismissRequest = { viewModel.showKofiPanel(false) },
                properties = PopupProperties(focusable = true),
                offset = IntOffset(x = (-with(density) { maxOf(0, 110.dp.toPx().roundToInt()) }), y = position.y + 12)
            ) {
                Box(
                    modifier = Modifier
                        .width(400.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                ) {
                    Column(
                        modifier = Modifier
                            .border(1.dp, MaterialTheme.colorScheme.surfaceContainerHighest, Shape.small)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Padding.mini),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Text(
                                text = "https://ko-fi.com/napharcos",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = textButtonLightBlue,
                                    textDecoration = TextDecoration.Underline
                                ),
                                textAlign = TextAlign.Center,
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .pointerHoverIcon(PointerIcon.Hand)
                                    .onClick { window.open("https://ko-fi.com/napharcos", "_blank") }
                            )
                        }

                        HtmlElementView(
                            factory = {
                                (document.createElement("iframe") as HTMLIFrameElement)
                                    .apply {
                                        id = "kofiframe"
                                        src = "https://ko-fi.com/napharcos/?hidefeed=true&widget=true&embed=true&preview=true"
                                        title = "napharcos"
                                    }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(700.dp)
                                .padding(Padding.mini),
                            update = { it.src = it.src },
                        )
                    }
                }
            }
        }
    }
}