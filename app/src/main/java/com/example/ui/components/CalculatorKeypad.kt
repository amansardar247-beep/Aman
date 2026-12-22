package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.LocalCalculatorPalette

private enum class KeyRole {
    DIGIT,
    FUNCTION,
    CLEAR,
    OPERATOR,
    EQUALS,
}

private data class CalcKeySpec(
    val label: String,
    val role: KeyRole,
    val testTag: String,
    val contentDescRes: Int? = null,
    val isBackspace: Boolean = false,
    val operatorSymbol: Char? = null,
    val action: () -> Unit,
    val longAction: (() -> Unit)? = null,
)

@Composable
fun CalculatorKeypad(
    activeTrailingOperator: Char?,
    onDigit: (String) -> Unit,
    onDecimal: () -> Unit,
    onOperator: (Char) -> Unit,
    onPercent: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEquals: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows = remember(onDigit, onDecimal, onOperator, onPercent, onToggleSign, onBackspace, onClear, onEquals) {
        listOf(
            listOf(
                CalcKeySpec("AC", KeyRole.CLEAR, "btn_clear", R.string.cd_btn_clear, action = onClear),
                CalcKeySpec("⌫", KeyRole.FUNCTION, "btn_backspace", R.string.cd_btn_backspace, isBackspace = true, action = onBackspace, longAction = onClear),
                CalcKeySpec("%", KeyRole.FUNCTION, "btn_percent", R.string.cd_btn_percent, action = onPercent),
                CalcKeySpec("÷", KeyRole.OPERATOR, "btn_divide", R.string.cd_btn_divide, operatorSymbol = '÷', action = { onOperator('÷') }),
            ),
            listOf(
                CalcKeySpec("7", KeyRole.DIGIT, "btn_7", action = { onDigit("7") }),
                CalcKeySpec("8", KeyRole.DIGIT, "btn_8", action = { onDigit("8") }),
                CalcKeySpec("9", KeyRole.DIGIT, "btn_9", action = { onDigit("9") }),
                CalcKeySpec("×", KeyRole.OPERATOR, "btn_multiply", R.string.cd_btn_multiply, operatorSymbol = '×', action = { onOperator('×') }),
            ),
            listOf(
                CalcKeySpec("4", KeyRole.DIGIT, "btn_4", action = { onDigit("4") }),
                CalcKeySpec("5", KeyRole.DIGIT, "btn_5", action = { onDigit("5") }),
                CalcKeySpec("6", KeyRole.DIGIT, "btn_6", action = { onDigit("6") }),
                CalcKeySpec("−", KeyRole.OPERATOR, "btn_subtract", R.string.cd_btn_subtract, operatorSymbol = '−', action = { onOperator('−') }),
            ),
            listOf(
                CalcKeySpec("1", KeyRole.DIGIT, "btn_1", action = { onDigit("1") }),
                CalcKeySpec("2", KeyRole.DIGIT, "btn_2", action = { onDigit("2") }),
                CalcKeySpec("3", KeyRole.DIGIT, "btn_3", action = { onDigit("3") }),
                CalcKeySpec("+", KeyRole.OPERATOR, "btn_add", R.string.cd_btn_add, operatorSymbol = '+', action = { onOperator('+') }),
            ),
            listOf(
                CalcKeySpec("±", KeyRole.FUNCTION, "btn_toggle_sign", R.string.cd_btn_toggle_sign, action = onToggleSign),
                CalcKeySpec("0", KeyRole.DIGIT, "btn_0", action = { onDigit("0") }),
                CalcKeySpec(".", KeyRole.DIGIT, "btn_decimal", R.string.cd_btn_decimal, action = onDecimal),
                CalcKeySpec("=", KeyRole.EQUALS, "btn_equals", R.string.cd_btn_equals, action = onEquals),
            ),
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val spacing = if (maxWidth < 340.dp || maxHeight < 340.dp) 8.dp else 12.dp
        val maxKeyHeight = ((maxHeight - spacing * 4) / 5f).coerceAtLeast(48.dp)
        val cornerRadius = (maxKeyHeight * 0.34f).coerceIn(18.dp, 28.dp)
        val fontSize = when {
            maxKeyHeight < 56.dp -> 22.sp
            maxKeyHeight < 68.dp -> 26.sp
            else -> 29.sp
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(spacing),
        ) {
            rows.forEach { rowSpecs ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                ) {
                    rowSpecs.forEach { spec ->
                        CalculatorButton(
                            spec = spec,
                            isActiveOperator = spec.operatorSymbol != null && spec.operatorSymbol == activeTrailingOperator,
                            cornerRadius = cornerRadius,
                            textSize = fontSize.value,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CalculatorButton(
    spec: CalcKeySpec,
    isActiveOperator: Boolean,
    cornerRadius: Dp,
    textSize: Float,
    modifier: Modifier = Modifier,
) {
    val palette = LocalCalculatorPalette.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh,
        ),
        label = "key_scale",
    )

    val shape = RoundedCornerShape(cornerRadius)
    val contentDesc = spec.contentDescRes?.let { stringResource(it) } ?: spec.label

    val targetContainer = when (spec.role) {
        KeyRole.DIGIT -> palette.keyDigit
        KeyRole.FUNCTION -> palette.keyFunction
        KeyRole.CLEAR -> palette.keyClear
        KeyRole.OPERATOR -> if (isActiveOperator) palette.keyOperatorActive else palette.keyOperator
        KeyRole.EQUALS -> palette.equalsGradientStart
    }
    val containerColor by animateColorAsState(
        targetValue = targetContainer,
        animationSpec = tween(durationMillis = 160),
        label = "key_bg",
    )

    val targetContent = when (spec.role) {
        KeyRole.DIGIT -> palette.keyDigitInk
        KeyRole.FUNCTION -> palette.keyFunctionInk
        KeyRole.CLEAR -> palette.keyClearInk
        KeyRole.OPERATOR -> if (isActiveOperator) Color.White else palette.keyOperatorInk
        KeyRole.EQUALS -> Color.White
    }
    val contentColor by animateColorAsState(
        targetValue = targetContent,
        animationSpec = tween(durationMillis = 160),
        label = "key_fg",
    )

    val borderColor = when (spec.role) {
        KeyRole.DIGIT -> palette.keyDigitBorder
        KeyRole.FUNCTION -> palette.keyFunctionBorder
        KeyRole.CLEAR -> palette.keyClearBorder
        KeyRole.OPERATOR -> if (isActiveOperator) palette.keyOperatorActive else palette.keyOperatorBorder
        KeyRole.EQUALS -> Color.Transparent
    }

    val clickModifier = Modifier
        .clip(shape)
        .combinedClickable(
            interactionSource = interactionSource,
            indication = ripple(
                color = if (spec.role == KeyRole.EQUALS || isActiveOperator) Color.White else contentColor,
            ),
            role = Role.Button,
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                spec.action()
            },
            onLongClick = spec.longAction?.let { longClick ->
                {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    longClick()
                }
            },
        )
        .semantics { contentDescription = contentDesc }
        .testTag(spec.testTag)

    if (spec.role == KeyRole.EQUALS) {
        val equalsBrush = Brush.linearGradient(
            colors = listOf(
                palette.equalsGradientStart,
                palette.equalsGradientMid,
                palette.equalsGradientEnd,
            ),
        )
        Box(
            modifier = modifier
                .scale(scale)
                .clip(shape)
                .background(equalsBrush)
                .then(clickModifier),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = spec.label,
                color = Color.White,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = (textSize + 4f).sp,
                maxLines = 1,
            )
        }
    } else {
        Surface(
            modifier = modifier.scale(scale),
            shape = shape,
            color = containerColor,
            shadowElevation = if (palette.isDark || spec.role != KeyRole.DIGIT) 0.dp else 2.dp,
            border = BorderStroke(1.dp, borderColor),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(clickModifier),
                contentAlignment = Alignment.Center,
            ) {
                if (spec.isBackspace) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(25.dp),
                    )
                } else {
                    Text(
                        text = spec.label,
                        color = contentColor,
                        fontFamily = DisplayFontFamily,
                        fontWeight = when (spec.role) {
                            KeyRole.OPERATOR -> FontWeight.Bold
                            KeyRole.CLEAR -> FontWeight.Bold
                            KeyRole.FUNCTION -> FontWeight.SemiBold
                            else -> FontWeight.SemiBold
                        },
                        fontSize = when {
                            spec.label == "AC" -> (textSize - 6f).coerceAtLeast(17f).sp
                            spec.role == KeyRole.OPERATOR -> (textSize + 3f).sp
                            else -> textSize.sp
                        },
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
