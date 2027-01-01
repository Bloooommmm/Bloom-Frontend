package id.ac.binus.bloommts.data.repository

import id.ac.binus.bloommts.data.model.LearnCategory
import id.ac.binus.bloommts.data.model.LearnDataState
import id.ac.binus.bloommts.ui.screens.learn.createUiState
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class LearnRepositoryTest {
    private val lesson = JSONObject()
        .put("id", "test")
        .put("slug", "care")
        .put("title", "Care")
        .put("content", "School\n  day")
        .put("category", "SELF_CARE")

    @Test
    fun emptyApiResponseDoesNotLoadSampleArticles() = runBlocking {
        val repository = RemoteLearnRepository { JSONObject().put("data", JSONArray()) }
        assertEquals(LearnDataState.Loading, repository.dataState.value)
        repository.refreshArticles()
        assertEquals(LearnDataState.Success(emptyList()), repository.dataState.value)
    }

    @Test
    fun failedRequestCanBeRetriedWithExistingFilters() = runBlocking {
        var calls = 0
        val repository = RemoteLearnRepository {
            if (++calls == 1) throw IOException()
            JSONObject().put("data", JSONArray().put(lesson).put(lesson))
        }
        repository.refreshArticles()
        val error = createUiState(repository.dataState.value, "school day", "SELF_CARE")
        assertNotNull(error.errorMessage)
        assertFalse(error.isLoading)
        repository.refreshArticles()
        val result = createUiState(
            repository.dataState.value,
            error.searchQuery,
            error.selectedCategory?.name
        )
        assertEquals(LearnCategory.SELF_CARE, result.selectedCategory)
        assertEquals("test", result.filteredArticles.single().id)
        assertTrue(
            createUiState(
                repository.dataState.value,
                "Care",
                "MY_CYCLE"
            ).filteredArticles.isEmpty()
        )
    }

    @Test
    fun invalidResponseDoesNotBecomeEmptySuccess() = runBlocking {
        val repository = RemoteLearnRepository { JSONObject() }
        repository.refreshArticles()
        assertEquals(LearnDataState.Error, repository.dataState.value)
    }
}
