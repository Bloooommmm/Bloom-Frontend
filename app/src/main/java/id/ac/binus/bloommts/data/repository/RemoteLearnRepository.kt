package id.ac.binus.bloommts.data.repository

import id.ac.binus.bloommts.data.client.VolleyClient
import id.ac.binus.bloommts.data.model.LearnDataState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import org.json.JSONObject

class RemoteLearnRepository internal constructor(
    private val fetchLessons: suspend () -> JSONObject
) : LearnRepository {

    constructor(
        client: VolleyClient,
        token: suspend (Boolean) -> String
    ) : this({ client.request(path = "lessons", token = token) })

    private val refreshLock = Mutex()
    private val _dataState = MutableStateFlow<LearnDataState>(LearnDataState.Loading)
    override val dataState = _dataState.asStateFlow()

    override suspend fun refreshArticles() {
        if (!refreshLock.tryLock()) return

        val previous = _dataState.value
        try {
            _dataState.value = LearnDataState.Loading
            val articles = fetchLessons()
                .getJSONArray("data")
                .objects()
                .map { it.lesson() }
                .distinctBy { it.id }

            _dataState.value = LearnDataState.Success(articles)
        } catch (e: CancellationException) {
            _dataState.value = previous
            throw e
        } catch (_: Exception) {
            _dataState.value = LearnDataState.Error
        } finally {
            refreshLock.unlock()
        }
    }
}
