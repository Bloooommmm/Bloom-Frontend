package id.ac.binus.bloommts.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.ac.binus.bloommts.data.model.LearnArticle
import id.ac.binus.bloommts.data.model.LearnDataState
import id.ac.binus.bloommts.data.repository.LearnRepository
import id.ac.binus.bloommts.ui.components.icon.displayName
import id.ac.binus.bloommts.ui.components.image.ArticleImage
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.PinkDark
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun ArticleDetailScreen(
    articleId: String,
    learnRepository: LearnRepository,
    onBackClick: () -> Unit
) {
    val state by learnRepository.dataState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier
        .fillMaxSize()
        .background(Surface)) {
        ArticleTopBar(onBackClick = onBackClick)

        when (val data = state) {
            LearnDataState.Loading, LearnDataState.Error -> LearnRequestStatus(
                errorMessage = if (data is LearnDataState.Error) {
                    "We couldn't load the article. Please try again."
                } else null,
                onRetry = { scope.launch { learnRepository.refreshArticles() } },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            is LearnDataState.Success -> {
                val article = data.articles.firstOrNull { it.id == articleId }
                if (article != null) {
                    ArticleContent(article = article, modifier = Modifier.weight(1f))
                } else {
                    Text(
                        text = "Article not found.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ArticleTopBar(
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            onClick = onBackClick
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = TextPrimary,
                modifier = Modifier.size(24.dp)
            )
        }

        Text(
            text = "Learn",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}

@Composable
private fun ArticleHeader(
    article: LearnArticle
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ArticleImage(
            imageUrl = article.imageUrl,
            category = article.category,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f),
            cornerRadius = 24.dp,
            iconSize = 64.dp
        )

        Text(
            text = article.category.displayName,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MintDark
        )
    }
}

@Composable
private fun ArticleContent(
    article: LearnArticle,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current

    var sourceError by remember(article.id) {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ArticleHeader(
            article = article
        )

        Text(
            text = article.title,
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        HorizontalDivider(
            color = Border,
            thickness = 1.dp
        )

        Text(
            text = article.content,
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = 26.sp,
            color = TextPrimary
        )

        if (article.sourceUrl.isBlank()) return@Column

        HorizontalDivider(
            color = Border,
            thickness = 1.dp
        )

        Text(
            text = "References",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Text(
            text = buildAnnotatedString {
                withLink(
                    LinkAnnotation.Url(
                        url = article.sourceUrl,
                        styles = TextLinkStyles(
                            style = SpanStyle(
                                color = MintDark,
                                textDecoration = TextDecoration.Underline
                            )
                        ),
                        linkInteractionListener = {
                            sourceError = false

                            try {
                                uriHandler.openUri(article.sourceUrl)
                            } catch (_: IllegalArgumentException) {
                                sourceError = true
                            }
                        }
                    )
                ) {
                    append(article.sourceUrl)
                }
            },
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = 22.sp
        )

        if (sourceError) {
            Text(
                text = "Unable to open this reference.",
                style = MaterialTheme.typography.bodyMedium,
                color = PinkDark
            )
        }
    }
}
