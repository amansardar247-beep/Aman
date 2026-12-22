package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.CalculatorUiState
import com.example.ui.UiErrorType
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalCalculatorPalette
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun CalculatorDisplay(
    state: CalculatorUiState,
    onCopied: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCalculatorPalette.current
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()
    var justCopied by remember { mutableStateOf(false) }

    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(state.errorShakeCounter) {
        if (state.errorShakeCounter > 0) {
            val sequence = listOf(14f, -14f, 10f, -10f, 5f, -5f, 0f)
            for (target in sequence) {
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 38))
            }
        }
    }

    LaunchedEffect(state.formattedExpression) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    LaunchedEffect(justCopied) {
        if (justCopied) {
            delay(1_400)
            justCopied = false
        }
    }

    val errorMessage = state.error?.let { err ->
        when (err) {
            UiErrorType.DIVIDE_BY_ZERO -> stringResource(R.string.error_divide_by_zero)
            UiErrorType.INVALID_EXPRESSION -> stringResource(R.string.error_invalid_expression)
            UiErrorType.INCOMPLETE_EXPRESSION -> stringResource(R.string.error_incomplete_expression)
            UiErrorType.NUMBER_TOO_LARGE -> stringResource(R.string.error_number_too_large)
            UiErrorType.DIGIT_LIMIT_REACHED -> stringResource(R.string.error_digit_limit)
        }
    }

    val dynamicFontSize = remember(state.formattedExpression) {
        calculateDisplayFontSize(state.formattedExpression.length)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
            .testTag("calculator_display_card"),
        shape = RoundedCornerShape(30.dp),
        color = palette.displaySurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (state.error != null) palette.errorBorder else palette.displayBorder,
        ),
        shadowElevation = if (palette.isDark) 0.dp else 6.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.glowTop, Color.Transparent),
                            center = Offset(size.width * 0.85f, size.height * 0.12f),
                            radius = size.maxDimension * 0.65f,
                        ),
                        radius = size.maxDimension * 0.65f,
                        center = Offset(size.width * 0.85f, size.height * 0.12f),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.glowBottom, Color.Transparent),
                            center = Offset(size.width * 0.12f, size.height * 0.92f),
                            radius = size.maxDimension * 0.55f,
                        ),
                        radius = size.maxDimension * 0.55f,
                        center = Offset(size.width * 0.12f, size.height * 0.92f),
                    )
                }
                .padding(horizontal = 20.dp, vertical = 14.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Top metadata bar inside display: offline indicator + Copy button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.accentEmerald.copy(alpha = if (palette.isDark) 0.14f else 0.12f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(palette.accentEmerald),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.offline_ready),
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentEmerald,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    AnimatedVisibility(
                        visible = state.hasCopyableValue,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        IconButton(
                            onClick = {
                                val text = state.copyableText
                                if (text.isNotEmpty()) {
                                    clipboardManager.setText(AnnotatedString(text))
                                    justCopied = true
                                    onCopied()
                                }
                            },
                            modifier = Modifier.testTag("copy_result_button"),
                        ) {
                            AnimatedContent(
                                targetState = justCopied,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "copy_icon",
                            ) { copied ->
                                Icon(
                                    imageVector = if (copied) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                    contentDescription = stringResource(R.string.action_copy),
                                    tint = if (copied) palette.accentEmerald else palette.inkSecondary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    }
                }

                // Calculation area aligned to bottom-right
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    horizontalAlignment = Alignment.End,
                ) {
                    // Previous completed expression
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(26.dp),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        AnimatedContent(
                            targetState = state.previousExpression.orEmpty(),
                            transitionSpec = {
                                (fadeIn() + slideInVertically { it / 2 }) togetherWith
                                    (fadeOut() + slideOutVertically { -it / 2 })
                            },
                            label = "prev_expr",
                        ) { prev ->
                            Text(
                                text = prev,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = DisplayFontFamily,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = palette.inkSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.End,
                                modifier = Modifier.testTag("previous_expression_text"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Huge main expression / result text
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        Text(
                            text = state.formattedExpression,
                            color = if (state.isResultShown) palette.inkPrimary else palette.inkPrimary.copy(alpha = 0.94f),
                            fontFamily = DisplayFontFamily,
                            fontWeight = if (state.isResultShown) FontWeight.Bold else FontWeight.SemiBold,
                            fontSize = dynamicFontSize,
                            lineHeight = (dynamicFontSize.value + 6f).sp,
                            letterSpacing = (-1.0).sp,
                            maxLines = 1,
                            softWrap = false,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            modifier = Modifier.testTag("display_main_text"),
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Bottom line: either Error Banner or Live Preview Result
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        contentAlignment = Alignment.CenterEnd,
                    ) {
                        androidx.compose.animation.AnimatedVisibility(
                            visible = errorMessage != null,
                            enter = fadeIn() + slideInVertically { it / 2 },
                            exit = fadeOut() + slideOutVertically { it / 2 },
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = palette.errorSurface,
                                border = BorderStroke(1.dp, palette.errorBorder),
                                modifier = Modifier.testTag("error_message_banner"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = palette.errorInk,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = errorMessage.orEmpty(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.errorInk,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        androidx.compose.animation.AnimatedVisibility(
                            visible = errorMessage == null && state.previewResult != null,
                            enter = fadeIn() + slideInVertically { it / 3 },
                            exit = fadeOut(),
                        ) {
                            Text(
                                text = "= ${state.previewResult.orEmpty()}",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 24.sp,
                                color = palette.accentPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontFeatureSettings = "tnum",
                                ),
                                modifier = Modifier.testTag("live_preview_text"),
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun calculateDisplayFontSize(length: Int): TextUnit = when {
    length <= 8 -> 54.sp
    length <= 12 -> 44.sp
    length <= 16 -> 36.sp
    length <= 22 -> 28.sp
    else -> 24.sp
}
