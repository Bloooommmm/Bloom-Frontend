package id.ac.binus.bloommts.ui.screens.learn

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import id.ac.binus.bloommts.data.model.LearnCategory
import id.ac.binus.bloommts.data.model.LearnDataState
import id.ac.binus.bloommts.data.repository.LearnRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LearnViewModel(
    private val repository: LearnRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val query = savedStateHandle.getStateFlow(SEARCH_QUERY, "")
    private val categoryName = savedStateHandle.getStateFlow<String?>(SELECTED_CATEGORY, null)

    val uiState: StateFlow<LearnUiState> = combine(
        repository.dataState, query, categoryName
    ) { data, text, name ->
        createUiState(data, text, name)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = createUiState(repository.dataState.value, query.value, categoryName.value)
    )

    fun onSearchQueryChange(text: String) {
        savedStateHandle[SEARCH_QUERY] = text
    }

    fun onCategorySelected(category: LearnCategory?) {
        savedStateHandle[SELECTED_CATEGORY] = category?.name
    }

    fun retry() {
        viewModelScope.launch { repository.refreshArticles() }
    }

    private companion object {
        const val SEARCH_QUERY = "learn_search_query"
        const val SELECTED_CATEGORY = "learn_selected_category"
    }
}

private val whitespace = Regex("\\s+")

internal fun createUiState(
    data: LearnDataState,
    query: String,
    categoryName: String?
): LearnUiState {
    val category = LearnCategory.entries.firstOrNull { it.name == categoryName }
    val keyword = query.trim().replace(whitespace, " ")
    val articles = (data as? LearnDataState.Success)?.articles.orEmpty()

    val results = articles.filter { article ->
        (category == null || article.category == category) &&
                (keyword.isEmpty() ||
                        article.title.contains(keyword, ignoreCase = true) ||
                        article.content.replace(whitespace, " ")
                            .contains(keyword, ignoreCase = true))
    }

    return LearnUiState(
        searchQuery = query,
        selectedCategory = category,
        filteredArticles = results,
        isLoading = data is LearnDataState.Loading,
        errorMessage = if (data is LearnDataState.Error) {
            "We couldn't load the articles. Please try again."
        } else null
    )
}
