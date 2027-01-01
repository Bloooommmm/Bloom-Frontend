package id.ac.binus.bloommts.ui.screens.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import id.ac.binus.bloommts.data.model.LearnArticle
import id.ac.binus.bloommts.data.model.LearnCategory
import id.ac.binus.bloommts.ui.components.card.ArticleCard
import id.ac.binus.bloommts.ui.components.filter.CategoryFilterRow
import id.ac.binus.bloommts.ui.components.search.ArticleSearchBar
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary

@Composable
fun LearnScreen(
    uiState: LearnUiState,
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

        ArticleList(
            articles = uiState.filteredArticles,
            searchQuery = uiState.searchQuery,
            onArticleClick = onArticleClick,
            modifier = Modifier.weight(1f)
        )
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
    searchQuery: String,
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
        if (articles.isEmpty()) {
            item {
                LearnEmptyState(
                    hasSearchQuery = searchQuery.isNotBlank()
                )
            }
        } else {
            items(
                items = articles,
                key = { article -> article.id }
            ) { article ->
                ArticleCard(
                    article = article,
                    onClick = {
                        onArticleClick(article.id)
                    }
                )
            }
        }
    }
}

@Composable
private fun LearnEmptyState(
    hasSearchQuery: Boolean
) {
    Text(
        text = if (hasSearchQuery) {
            "No articles match your search."
        } else {
            "No articles available for this topic yet."
        },
        style = MaterialTheme.typography.bodyMedium,
        color = TextSecondary
    )
}