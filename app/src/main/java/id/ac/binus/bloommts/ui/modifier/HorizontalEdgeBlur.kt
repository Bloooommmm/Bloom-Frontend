package id.ac.binus.bloommts.ui.modifier

import android.os.Build
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import id.ac.binus.bloommts.ui.theme.Surface

fun Modifier.recordBlurContent(
    layer: GraphicsLayer
): Modifier {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return this
    }

    return drawWithContent {
        layer.record {
            this@drawWithContent.drawContent()
        }

        drawLayer(layer)
    }
}

fun Modifier.horizontalEdgeBlur(
    layer: GraphicsLayer,
    blurStart: Boolean,
    blurEnd: Boolean,
    edgeWidth: Dp = 52.dp,
    blurRadius: Dp = 5.dp,
    backgroundColor: Color = Surface
): Modifier {
    if (
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        (!blurStart && !blurEnd)
    ) {
        return this
    }

    return this
        .graphicsLayer {
            compositingStrategy =
                CompositingStrategy.Offscreen
        }
        .drawWithContent {
            drawContent()

            if (size.width <= 0f) {
                return@drawWithContent
            }

            val isRtl = layoutDirection == LayoutDirection.Rtl

            val blurLeft = if (isRtl) {
                blurEnd
            } else {
                blurStart
            }

            val blurRight = if (isRtl) {
                blurStart
            } else {
                blurEnd
            }

            val edge = (edgeWidth.toPx() / size.width)
                .coerceIn(0f, 0.5f)

            drawRect(
                brush = Brush.horizontalGradient(
                    0f to if (blurLeft) {
                        Color.Black
                    } else {
                        Color.Transparent
                    },
                    edge to Color.Transparent,
                    (1f - edge) to Color.Transparent,
                    1f to if (blurRight) {
                        Color.Black
                    } else {
                        Color.Transparent
                    }
                ),
                blendMode = BlendMode.DstIn
            )
        }
        .blur(blurRadius)
        .drawBehind {
            drawRect(backgroundColor)
            drawLayer(layer)
        }
}