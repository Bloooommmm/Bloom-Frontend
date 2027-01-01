package id.ac.binus.bloommts.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import id.ac.binus.bloommts.data.model.LearnArticle
import id.ac.binus.bloommts.data.model.LearnCategory
import id.ac.binus.bloommts.ui.components.button.CustomElevatedButton
import id.ac.binus.bloommts.ui.components.card.ArticleCard
import id.ac.binus.bloommts.ui.components.filter.CategoryFilterRow
import id.ac.binus.bloommts.ui.components.search.ArticleSearchBar
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary

@Composable
fun LearnScreen(
    uiState: LearnUiState,
    onRetry: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (LearnCategory?) -> Unit,
    onArticleClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Surface)
            .padding(horizontal = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = 24.dp,
                    bottom = 12.dp
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LearnHeader()

            ArticleSearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange
            )

            CategoryFilterRow(
                selectedCategory = uiState.selectedCategory,
                onCategorySelected = onCategorySelected
            )
        }

        val contentModifier = Modifier
            .fillMaxWidth()
            .weight(1f)
        when {
            uiState.isLoading || uiState.errorMessage != null -> LearnRequestStatus(
                errorMessage = uiState.errorMessage,
                onRetry = onRetry,
                modifier = contentModifier
            )

            uiState.filteredArticles.isEmpty() -> LearnEmptyState(
                hasSearchQuery = uiState.searchQuery.isNotBlank(),
                hasCategory = uiState.selectedCategory != null
            )

            else -> ArticleList(
                articles = uiState.filteredArticles,
                onArticleClick = onArticleClick,
                modifier = contentModifier
            )
        }
    }
}

@Composable
internal fun LearnRequestStatus(
    errorMessage: String?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (errorMessage == null) {
            CircularProgressIndicator()
        } else {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
                CustomElevatedButton(onClick = onRetry) {
                    Text("Try again")
                }
            }
        }
    }
}

@Composable
private fun LearnHeader() {
    Text(
        text = "Learn",
        style = MaterialTheme.typography.headlineLarge,
        color = TextPrimary
    )
}

@Composable
private fun ArticleList(
    articles: List<LearnArticle>,
    onArticleClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            top = 8.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(items = articles, key = { it.id }) { article ->
            ArticleCard(
                article = article,
                onClick = { onArticleClick(article.id) }
            )
        }
    }
}

@Composable
private fun LearnEmptyState(
    hasSearchQuery: Boolean,
    hasCategory: Boolean
) {
    Text(
        text = when {
            hasSearchQuery -> "No articles match your search."
            hasCategory -> "No articles available for this topic yet."
            else -> "No articles available yet."
        },
        modifier = Modifier.padding(top = 8.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary
    )
}
