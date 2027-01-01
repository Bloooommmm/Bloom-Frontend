package id.ac.binus.bloommts.ui.components.scroll

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Mint

@Composable
fun HorizontalScrollbar(
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
    trackColor: Color = Border,
    thumbColor: Color = Mint,
    thickness: Dp = 4.dp
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness)
    ) {
        val viewportWidth = scrollState.viewportSize.toFloat()
        val maxScroll = scrollState.maxValue.toFloat()

        if (viewportWidth <= 0f || maxScroll <= 0f) {
            return@Canvas
        }

        val contentWidth = viewportWidth + maxScroll

        val thumbWidth = size.width *
                (viewportWidth / contentWidth)

        val scrollProgress = (
                scrollState.value / maxScroll
                ).coerceIn(0f, 1f)

        val availableWidth = size.width - thumbWidth

        val thumbOffset = if (
            layoutDirection == LayoutDirection.Rtl
        ) {
            availableWidth * (1f - scrollProgress)
        } else {
            availableWidth * scrollProgress
        }

        val radius = CornerRadius(size.height / 2)

        drawRoundRect(
            color = trackColor,
            size = size,
            cornerRadius = radius
        )

        drawRoundRect(
            color = thumbColor,
            topLeft = Offset(
                x = thumbOffset,
                y = 0f
            ),
            size = Size(
                width = thumbWidth,
                height = size.height
            ),
            cornerRadius = radius
        )
    }
}