package id.ac.binus.bloommts.data.repository

import id.ac.binus.bloommts.data.local.LearnContent
import id.ac.binus.bloommts.data.model.LearnDataState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MockLearnRepository : LearnRepository {

    private val _dataState =
        MutableStateFlow<LearnDataState>(
            LearnDataState.Success(
                articles = LearnContent.articles
            )
        )

    override val dataState = _dataState.asStateFlow()

    override suspend fun refreshArticles() {
        _dataState.value = LearnDataState.Success(
            articles = LearnContent.articles
        )
    }
}
