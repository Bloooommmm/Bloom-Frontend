package id.ac.binus.bloommts.ui.components.scroll

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.Surface

@Composable
fun HorizontalScrollArrow(
    isPrevious: Boolean,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    edgeWidth: Dp = 52.dp,
    backgroundColor: Color = Surface,
    iconColor: Color = MintDark
) {
    val isRtl = LocalLayoutDirection.current ==
            LayoutDirection.Rtl

    val isLeft = isPrevious != isRtl

    val gradientColors = listOf(
        backgroundColor,
        backgroundColor.copy(alpha = 0.92f),
        backgroundColor.copy(alpha = 0.45f),
        backgroundColor.copy(alpha = 0f)
    )

    Box(
        modifier = modifier
            .size(
                width = edgeWidth,
                height = 48.dp
            )
            .background(
                brush = Brush.horizontalGradient(
                    colors = if (isLeft) {
                        gradientColors
                    } else {
                        gradientColors.reversed()
                    }
                )
            ),
        contentAlignment = if (isPrevious) {
            Alignment.CenterStart
        } else {
            Alignment.CenterEnd
        }
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = if (isPrevious) {
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft
                } else {
                    Icons.AutoMirrored.Filled.KeyboardArrowRight
                },
                contentDescription = contentDescription,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}