package id.ac.binus.bloommts.ui.modifier

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import id.ac.binus.bloommts.ui.theme.TextPrimary

@Composable
fun Modifier.pressableDepth(
    onClick: () -> Unit,
    backgroundColor: Color,
    shadowColor: Color,
    cornerRadius: Dp,
    shadowDepth: Dp = 4.dp,
    outlineColor: Color? = null,
    outlineWidth: Dp = 1.dp,
    enabled: Boolean = true,
    selected: Boolean? = null
): Modifier {
    val interactionSource = remember {
        MutableInteractionSource()
    }

    val isPressed by interactionSource.collectIsPressedAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val haptic = LocalHapticFeedback.current

    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled) {
            shadowDepth
        } else {
            0.dp
        },
        animationSpec = tween(durationMillis = 80),
        label = "pressableDepth"
    )

    val handleClick: () -> Unit = {
        haptic.performHapticFeedback(
            HapticFeedbackType.TextHandleMove
        )
        onClick()
    }

    val interactionModifier = if (selected != null) {
        Modifier.selectable(
            selected = selected,
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            role = Role.RadioButton,
            onClick = handleClick
        )
    } else {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            role = Role.Button,
            onClick = handleClick
        )
    }

    return this
        .then(interactionModifier)
        .drawBehind {
            val depth = shadowDepth.toPx()
            val press = pressOffset.toPx()

            val faceSize = Size(
                width = size.width,
                height = size.height - depth
            )

            val radius = minOf(
                cornerRadius.toPx(),
                faceSize.height / 2,
                faceSize.width / 2
            )

            val corner = CornerRadius(radius)

            // Bottom shadow
            drawRoundRect(
                color = shadowColor,
                topLeft = Offset(0f, depth),
                size = faceSize,
                cornerRadius = corner
            )

            // Connect the upper and lower surfaces
            drawRect(
                color = shadowColor,
                topLeft = Offset(0f, press + radius),
                size = Size(
                    width = size.width,
                    height = (depth - press).coerceAtLeast(0f)
                )
            )

            // Upper surface
            drawRoundRect(
                color = backgroundColor,
                topLeft = Offset(0f, press),
                size = faceSize,
                cornerRadius = corner
            )

            val border = when {
                isFocused -> TextPrimary
                outlineColor == null -> null
                enabled -> outlineColor
                else -> lerp(
                    outlineColor,
                    Color.White,
                    0.5f
                )
            }

            border?.let { color ->
                val stroke = outlineWidth.toPx()

                drawRoundRect(
                    color = color,
                    topLeft = Offset(
                        stroke / 2,
                        press + stroke / 2
                    ),
                    size = Size(
                        faceSize.width - stroke,
                        faceSize.height - stroke
                    ),
                    cornerRadius = CornerRadius(
                        (radius - stroke / 2).coerceAtLeast(0f)
                    ),
                    style = Stroke(width = stroke)
                )
            }
        }
        .padding(bottom = shadowDepth)
        .offset {
            IntOffset(
                x = 0,
                y = pressOffset.roundToPx()
            )
        }
}