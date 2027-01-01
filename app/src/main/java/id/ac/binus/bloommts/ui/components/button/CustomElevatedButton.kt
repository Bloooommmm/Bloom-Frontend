package id.ac.binus.bloommts.ui.components.button

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ac.binus.bloommts.ui.modifier.pressableDepth
import id.ac.binus.bloommts.ui.theme.Mint
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.TextTertiary

private val DisabledContainer = Color(0xFFE5E3E8)
private val DisabledShadow = Color(0xFFC2C2C6)

@Composable
fun CustomElevatedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backgroundColor: Color = Mint,
    contentColor: Color = Color.White,
    shadowColor: Color = MintDark,
    outlineColor: Color? = null,
    height: Dp = 56.dp,
    shadowDepth: Dp = 6.dp,
    cornerRadius: Dp = 64.dp,
    content: @Composable RowScope.() -> Unit
) {
    val containerColor = if (enabled) {
        backgroundColor
    } else {
        DisabledContainer
    }

    val depthColor = if (enabled) {
        shadowColor
    } else {
        DisabledShadow
    }

    val labelColor = if (enabled) {
        contentColor
    } else {
        TextTertiary
    }

    Row(
        modifier = modifier
            .pressableDepth(
                onClick = onClick,
                enabled = enabled,
                backgroundColor = containerColor,
                shadowColor = depthColor,
                outlineColor = outlineColor,
                outlineWidth = 2.dp,
                shadowDepth = shadowDepth,
                cornerRadius = cornerRadius
            )
            .heightIn(min = height)
            .padding(
                horizontal = 24.dp,
                vertical = 8.dp
            ),
        horizontalArrangement = Arrangement.spacedBy(
            8.dp,
            Alignment.CenterHorizontally
        ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompositionLocalProvider(
            LocalContentColor provides labelColor
        ) {
            ProvideTextStyle(
                MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp
                )
            ) {
                content()
            }
        }
    }
}