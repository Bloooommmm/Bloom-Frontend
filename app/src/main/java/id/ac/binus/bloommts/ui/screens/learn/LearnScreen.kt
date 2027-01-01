package id.ac.binus.bloommts.ui.screens.learn

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import id.ac.binus.bloommts.data.model.LearnCategory
import id.ac.binus.bloommts.data.repository.LearnRepository
import id.ac.binus.bloommts.ui.components.card.ArticleCard
import id.ac.binus.bloommts.ui.components.icon.displayName
import id.ac.binus.bloommts.ui.modifier.pressableDepth
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Mint
import id.ac.binus.bloommts.ui.theme.MintDark
import id.ac.binus.bloommts.ui.theme.MintLight
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import id.ac.binus.bloommts.ui.theme.TextTertiary
import kotlinx.coroutines.launch

@Composable
fun LearnScreen(
    learnRepository: LearnRepository,
    onArticleClick: (String) -> Unit
) {
    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var selectedCategory by rememberSaveable {
        mutableStateOf<LearnCategory?>(null)
    }

    val filteredArticles = remember(
        searchQuery,
        selectedCategory,
        learnRepository
    ) {
        val category = selectedCategory

        when {
            searchQuery.isBlank() && category == null -> {
                learnRepository.getAllArticles()
            }

            searchQuery.isBlank() && category != null -> {
                learnRepository.getArticlesByCategory(category)
            }

            else -> {
                val searchResults = learnRepository.searchArticles(
                    searchQuery
                )

                if (category == null) {
                    searchResults
                } else {
                    searchResults.filter { article ->
                        article.category == category
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .padding(horizontal = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LearnHeader()

            ArticleSearchBar(
                query = searchQuery,
                onQueryChange = {
                    searchQuery = it
                }
            )

            CategoryFilterRow(
                selectedCategory = selectedCategory,
                onCategorySelected = {
                    selectedCategory = it
                }
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                top = 8.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (filteredArticles.isEmpty()) {
                item {
                    Text(
                        text = if (searchQuery.isNotBlank()) {
                            "No articles match your search."
                        } else {
                            "No articles available for this topic yet."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            } else {
                items(
                    items = filteredArticles,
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
private fun ArticleSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = {
            Text(
                text = "Search articles...",
                style = MaterialTheme.typography.bodyLarge,
                color = TextTertiary
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = {
                        onQueryChange("")
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MintDark,
            unfocusedBorderColor = Border,
            focusedContainerColor = Surface,
            unfocusedContainerColor = Surface,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = MintDark
        )
    )
}

@Composable
private fun CategoryFilterRow(
    selectedCategory: LearnCategory?,
    onCategorySelected: (LearnCategory?) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf<LearnCategory?>(null) +
            LearnCategory.entries

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    val showArrows = scrollState.viewportSize > 0 &&
            scrollState.maxValue > 0

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showArrows) {
                Box(
                    modifier = Modifier.width(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (scrollState.canScrollBackward) {
                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    scrollState.animateScrollBy(
                                        -scrollState.viewportSize * 0.7f
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous categories",
                                tint = MintDark,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(scrollState)
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    val isSelected = selectedCategory == category

                    val containerColor = if (isSelected) {
                        MintLight
                    } else {
                        Surface
                    }

                    val borderColor = if (isSelected) {
                        Mint
                    } else {
                        Border
                    }

                    val labelColor = if (isSelected) {
                        MintDark
                    } else {
                        TextSecondary
                    }

                    Box(
                        modifier = Modifier
                            .pressableDepth(
                                onClick = {
                                    onCategorySelected(category)
                                },
                                selected = isSelected,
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
                            text = category?.displayName ?: "All",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Medium
                            },
                            color = labelColor,
                            maxLines = 1
                        )
                    }
                }
            }
            if (showArrows) {
                Box(
                    modifier = Modifier.width(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (scrollState.canScrollForward) {
                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    scrollState.animateScrollBy(
                                        scrollState.viewportSize * 0.7f
                                    )
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next categories",
                                tint = MintDark,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }

        if (showArrows) {
            CategoryScrollbar(
                scrollState = scrollState,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun CategoryScrollbar(
    scrollState: ScrollState,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier.height(4.dp)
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

        // Scrollbar track
        drawRoundRect(
            color = Border,
            size = size,
            cornerRadius = radius
        )

        // Scrollbar thumb
        drawRoundRect(
            color = Mint,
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