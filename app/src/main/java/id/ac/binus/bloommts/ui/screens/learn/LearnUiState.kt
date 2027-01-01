package id.ac.binus.bloommts.ui.screens.learn

import id.ac.binus.bloommts.data.model.LearnArticle
import id.ac.binus.bloommts.data.model.LearnCategory

data class LearnUiState(
    val searchQuery: String = "",
    val selectedCategory: LearnCategory? = null,
    val filteredArticles: List<LearnArticle> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)