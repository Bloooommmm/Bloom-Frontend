package id.ac.binus.bloommts.data.repository

import id.ac.binus.bloommts.data.model.LearnDataState
import kotlinx.coroutines.flow.StateFlow

interface LearnRepository {
    val dataState: StateFlow<LearnDataState>
    suspend fun refreshArticles()
}