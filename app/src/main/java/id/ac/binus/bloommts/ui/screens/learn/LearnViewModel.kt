package id.ac.binus.bloommts.ui.screens.learn

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import id.ac.binus.bloommts.data.model.LearnArticle
import id.ac.binus.bloommts.data.model.LearnCategory
import id.ac.binus.bloommts.data.repository.LearnRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LearnViewModel(
    initialRepository: LearnRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private var repository = initialRepository

    private val initialQuery =
        savedStateHandle.get<String>(SEARCH_QUERY).orEmpty()

    private val initialCategory = LearnCategory.entries.firstOrNull {
        it.name == savedStateHandle.get<String>(SELECTED_CATEGORY)
    }

    private val _uiState = MutableStateFlow(
        LearnUiState(
            searchQuery = initialQuery,
            selectedCategory = initialCategory,
            filteredArticles = filterArticles(
                query = initialQuery,
                category = initialCategory
            )
        )
    )

    val uiState: StateFlow<LearnUiState> = _uiState.asStateFlow()

    fun onSearchQueryChange(query: String) {
        if (query == _uiState.value.searchQuery) {
            return
        }

        savedStateHandle[SEARCH_QUERY] = query

        updateArticles(
            query = query
        )
    }

    fun onCategorySelected(category: LearnCategory?) {
        if (category == _uiState.value.selectedCategory) {
            return
        }

        savedStateHandle[SELECTED_CATEGORY] = category?.name

        updateArticles(
            category = category
        )
    }

    fun updateRepository(newRepository: LearnRepository) {
        if (repository === newRepository) {
            return
        }

        repository = newRepository

        updateArticles()
    }

    private fun updateArticles(
        query: String = _uiState.value.searchQuery,
        category: LearnCategory? = _uiState.value.selectedCategory
    ) {
        _uiState.value = LearnUiState(
            searchQuery = query,
            selectedCategory = category,
            filteredArticles = filterArticles(
                query = query,
                category = category
            )
        )
    }

    private fun filterArticles(
        query: String,
        category: LearnCategory?
    ): List<LearnArticle> {
        if (query.isBlank()) {
            return if (category == null) {
                repository.getAllArticles()
            } else {
                repository.getArticlesByCategory(category)
            }
        }

        val searchResults = repository.searchArticles(query)

        return if (category == null) {
            searchResults
        } else {
            searchResults.filter { article ->
                article.category == category
            }
        }
    }

    private companion object {
        const val SEARCH_QUERY = "learn_search_query"
        const val SELECTED_CATEGORY = "learn_selected_category"
    }
}