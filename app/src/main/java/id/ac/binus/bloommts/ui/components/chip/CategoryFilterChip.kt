package id.ac.binus.bloommts.ui.components.chip

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import id.ac.binus.bloommts.ui.modifier.pressableDepth
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Mint
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.MintLight
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextSecondary

@Composable
fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val containerColor = if (selected) {
        MintLight
    } else {
        Surface
    }

    val borderColor = if (selected) {
        Mint
    } else {
        Border
    }

    val labelColor = if (selected) {
        MintDark
    } else {
        TextSecondary
    }

    Box(
        modifier = modifier
            .pressableDepth(
                onClick = onClick,
                selected = selected,
                backgroundColor = containerColor,
                shadowColor = borderColor,
                outlineColor = borderColor,
                outlineWidth = 1.dp,
                shadowDepth = 3.dp,
                cornerRadius = 64.dp
            )
            .widthIn(min = 48.dp)
            .heightIn(min = 40.dp)
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = Color.Transparent,
            maxLines = 1,
            modifier = Modifier.clearAndSetSemantics { }
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) {
                FontWeight.SemiBold
            } else {
                FontWeight.Medium
            },
            color = labelColor,
            maxLines = 1
        )
    }
}