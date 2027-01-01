package id.ac.binus.bloommts.data.repository

import id.ac.binus.bloommts.BuildConfig
import id.ac.binus.bloommts.data.client.VolleyClient

object LearnRepositoryProvider {

    fun create(
        client: VolleyClient,
        token: suspend (Boolean) -> String
    ): LearnRepository {
        return if (BuildConfig.USE_MOCK_LEARN) {
            MockLearnRepository()
        } else {
            RemoteLearnRepository(
                client = client,
                token = token
            )
        }
    }
}
