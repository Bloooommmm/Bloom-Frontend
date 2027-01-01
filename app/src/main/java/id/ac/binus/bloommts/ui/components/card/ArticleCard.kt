package id.ac.binus.bloommts.ui.components.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import id.ac.binus.bloommts.data.model.LearnArticle
import id.ac.binus.bloommts.ui.components.icon.displayName
import id.ac.binus.bloommts.ui.components.image.ArticleImage
import id.ac.binus.bloommts.ui.modifier.pressableDepth
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary

@Composable
fun ArticleCard(
    article: LearnArticle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .pressableDepth(
                onClick = onClick,
                backgroundColor = Surface,
                shadowColor = Border,
                outlineColor = Border,
                outlineWidth = 1.dp,
                shadowDepth = 4.dp,
                cornerRadius = 20.dp
            )
            .padding(16.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = article.category.displayName,
                style = MaterialTheme.typography.labelLarge,
                color = MintDark
            )

            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        ArticleImage(
            imageUrl = article.imageUrl,
            category = article.category,
            modifier = Modifier.size(88.dp),
            cornerRadius = 16.dp,
            iconSize = 32.dp,
            contentScale = ContentScale.Crop,
            showBorder = true
        )
    }
}