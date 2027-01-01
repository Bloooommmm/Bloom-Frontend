package id.ac.binus.bloommts.data.model

sealed interface LearnDataState {
    data object Loading : LearnDataState
    data class Success(
        val articles: List<LearnArticle>
    ) : LearnDataState

    data object Error : LearnDataState
}