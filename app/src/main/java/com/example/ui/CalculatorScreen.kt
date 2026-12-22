package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CalculationHistoryEntity
import com.example.ui.components.CalculatorDisplay
import com.example.ui.components.CalculatorKeypad
import com.example.ui.components.ClearHistoryConfirmDialog
import com.example.ui.components.HistoryPanelContent
import com.example.ui.theme.BrandAmber
import com.example.ui.theme.BrandCoral
import com.example.ui.theme.BrandEmeraldBright
import com.example.ui.theme.BrandIndigo
import com.example.ui.theme.LocalCalculatorPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    uiState: CalculatorUiState,
    history: List<CalculationHistoryEntity>,
    isDarkTheme: Boolean,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Char) -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    onReuseHistoryResult: (CalculationHistoryEntity) -> Unit,
    onReuseHistoryExpression: (CalculationHistoryEntity) -> Unit,
    onDeleteHistoryItem: (Long) -> Unit,
    onRequestClearHistory: () -> Unit,
    onDismissClearHistoryDialog: () -> Unit,
    onConfirmClearHistory: () -> Unit,
    onOpenHistory: () -> Unit,
    onCloseHistory: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val palette = LocalCalculatorPalette.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.action_copied)

    val onCopied: () -> Unit = {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(copiedMessage)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.canvas,
                        if (isDarkTheme) Color(0xFF0E1529) else Color(0xFFECF1FA),
                    ),
                ),
            ),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            val isWideScreen = maxWidth >= 600.dp
            val isCompactHeight = maxHeight < 680.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isWideScreen) 24.dp else 16.dp)
                    .padding(top = 8.dp, bottom = 14.dp),
            ) {
                CalculatorTopBar(
                    isDarkTheme = isDarkTheme,
                    historyCount = history.size,
                    showHistoryButton = !isWideScreen,
                    onOpenHistory = onOpenHistory,
                    onToggleTheme = onToggleTheme,
                )

                Spacer(modifier = Modifier.height(if (isWideScreen) 14.dp else 10.dp))

                if (isWideScreen) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.15f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            CalculatorDisplay(
                                state = uiState,
                                onCopied = onCopied,
                                modifier = Modifier.weight(0.42f),
                            )
                            CalculatorKeypad(
                                activeTrailingOperator = uiState.activeTrailingOperator,
                                onDigit = onDigit,
                                onDecimal = onDecimal,
                                onOperator = onOperator,
                                onPercent = onPercent,
                                onToggleSign = onToggleSign,
                                onBackspace = onBackspace,
                                onClear = onClear,
                                onEquals = onEquals,
                                modifier = Modifier.weight(0.58f),
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .weight(0.85f)
                                .fillMaxHeight(),
                            shape = RoundedCornerShape(30.dp),
                            color = palette.sheetSurface,
                            border = BorderStroke(1.dp, palette.displayBorder),
                            shadowElevation = if (isDarkTheme) 0.dp else 4.dp,
                        ) {
                            HistoryPanelContent(
                                history = history,
                                onReuseResult = onReuseHistoryResult,
                                onReuseExpression = onReuseHistoryExpression,
                                onDeleteItem = onDeleteHistoryItem,
                                onRequestClearAll = onRequestClearHistory,
                            )
                        }
                    }
                } else {
                    val displayWeight = if (isCompactHeight) 0.34f else 0.37f
                    val keypadWeight = 1f - displayWeight

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 12.dp else 16.dp),
                    ) {
                        CalculatorDisplay(
                            state = uiState,
                            onCopied = onCopied,
                            modifier = Modifier.weight(displayWeight),
                        )
                        CalculatorKeypad(
                            activeTrailingOperator = uiState.activeTrailingOperator,
                            onDigit = onDigit,
                            onDecimal = onDecimal,
                            onOperator = onOperator,
                            onPercent = onPercent,
                            onToggleSign = onToggleSign,
                            onBackspace = onBackspace,
                            onClear = onClear,
                            onEquals = onEquals,
                            modifier = Modifier.weight(keypadWeight),
                        )
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp),
            )

            // Bottom sheet history on compact phones
            if (!isWideScreen && uiState.showHistorySheet) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = onCloseHistory,
                    sheetState = sheetState,
                    containerColor = palette.sheetSurface,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                ) {
                    HistoryPanelContent(
                        history = history,
                        onReuseResult = onReuseHistoryResult,
                        onReuseExpression = onReuseHistoryExpression,
                        onDeleteItem = onDeleteHistoryItem,
                        onRequestClearAll = onRequestClearHistory,
                        onClose = onCloseHistory,
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.76f),
                    )
                }
            }
        }
    }

    if (uiState.showClearHistoryDialog) {
        ClearHistoryConfirmDialog(
            onConfirm = onConfirmClearHistory,
            onDismiss = onDismissClearHistoryDialog,
        )
    }
}

@Composable
private fun CalculatorTopBar(
    isDarkTheme: Boolean,
    historyCount: Int,
    showHistoryButton: Boolean,
    onOpenHistory: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val palette = LocalCalculatorPalette.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SmartCalculatorEmblem(modifier = Modifier.size(34.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = palette.inkPrimary,
                fontWeight = FontWeight.Bold,
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (showHistoryButton) {
                Surface(
                    shape = CircleShape,
                    color = palette.displaySurface,
                    border = BorderStroke(1.dp, palette.displayBorder),
                ) {
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.testTag("open_history_button"),
                    ) {
                        BadgedBox(
                            badge = {
                                if (historyCount > 0) {
                                    Badge(
                                        containerColor = palette.accentPrimary,
                                        contentColor = Color.White,
                                    ) {
                                        Text(
                                            text = if (historyCount > 99) "99+" else historyCount.toString(),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = stringResource(R.string.history_title),
                                tint = palette.inkPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = palette.displaySurface,
                border = BorderStroke(1.dp, palette.displayBorder),
            ) {
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("theme_toggle_button"),
                ) {
                    AnimatedContent(
                        targetState = isDarkTheme,
                        transitionSpec = {
                            (fadeIn(tween(180)) + scaleIn(tween(180))) togetherWith
                                (fadeOut(tween(140)) + scaleOut(tween(140)))
                        },
                        label = "theme_icon",
                    ) { dark ->
                        Icon(
                            imageVector = if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = stringResource(
                                if (dark) R.string.toggle_theme_light else R.string.toggle_theme_dark,
                            ),
                            tint = if (dark) BrandAmber else BrandIndigo,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Crisp 4-quadrant geometric emblem matching the Smart Calculator launcher icon.
 */
@Composable
private fun SmartCalculatorEmblem(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val gap = size.width * 0.10f
        val tile = (size.width - gap) / 2f
        val radius = CornerRadius(tile * 0.34f, tile * 0.34f)
        drawRoundRect(
            color = BrandEmeraldBright,
            topLeft = Offset(0f, 0f),
            size = Size(tile, tile),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = BrandCoral,
            topLeft = Offset(tile + gap, 0f),
            size = Size(tile, tile),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = BrandAmber,
            topLeft = Offset(0f, tile + gap),
            size = Size(tile, tile),
            cornerRadius = radius,
        )
        drawRoundRect(
            color = BrandIndigo,
            topLeft = Offset(tile + gap, tile + gap),
            size = Size(tile, tile),
            cornerRadius = radius,
        )
    }
}
