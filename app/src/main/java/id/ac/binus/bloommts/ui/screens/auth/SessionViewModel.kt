package id.ac.binus.bloommts.ui.screens.auth

import android.app.Application
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.exceptions.ClearCredentialException
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import id.ac.binus.bloommts.data.client.ApiError
import id.ac.binus.bloommts.data.client.VolleyClient
import id.ac.binus.bloommts.data.repository.LearnRepository
import id.ac.binus.bloommts.data.repository.LearnRepositoryProvider
import id.ac.binus.bloommts.data.repository.RemoteCycleRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.job
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

sealed interface Session {
    data class Login(val error: String? = null) : Session
    data object Loading : Session
    data object Unavailable : Session
    data class Ready(
        val repository: RemoteCycleRepository,
        val learnRepository: LearnRepository
    ) : Session
}

class SessionViewModel(application: Application) : AndroidViewModel(application) {
    private val auth = FirebaseAuth.getInstance()
    private val credentialManager = CredentialManager.create(application)
    private var accountScope: CoroutineScope? = null
    val session = MutableStateFlow<Session>(Session.Login())

    init {
        if (auth.currentUser != null) connect()
    }

    fun connect(googleToken: String? = null) {
        if (session.value == Session.Loading) return
        accountScope?.cancel()
        val scope =
            CoroutineScope(viewModelScope.coroutineContext + SupervisorJob(viewModelScope.coroutineContext.job))
        accountScope = scope
        session.value = Session.Loading
        scope.launch {
            try {
                if (googleToken != null) {
                    auth.signInWithCredential(GoogleAuthProvider.getCredential(googleToken, null))
                        .await()
                }
                val user = requireNotNull(auth.currentUser)
                val client = VolleyClient.getInstance(getApplication())
                val token: suspend (Boolean) -> String = { refresh ->
                    check(auth.currentUser?.uid == user.uid)
                    requireNotNull(user.getIdToken(refresh).await().token)
                }
                val repository = RemoteCycleRepository(client, token, scope)
                val learnRepository = LearnRepositoryProvider.create(client, token)
                scope.launch { learnRepository.refreshArticles() }

                repository.load()
                ensureActive()
                session.value = Session.Ready(repository, learnRepository)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                when (e) {
                    is ApiError -> {
                        Log.e(
                            "SessionViewModel",
                            "Backend request failed with HTTP ${e.status}"
                        )
                    }

                    else -> {
                        Log.e(
                            "SessionViewModel",
                            "Session loading failed: ${e.javaClass.simpleName}"
                        )
                    }
                }

                if (auth.currentUser == null) {
                    loginFailed()
                } else {
                    session.value = Session.Unavailable
                }
            }
        }
    }

    private fun loginFailed() {
        session.value = Session.Login("Couldn't sign in. Check your connection and try again.")
    }

    fun logout() {
        accountScope?.cancel()
        accountScope = null

        auth.signOut()
        session.value = Session.Login()

        viewModelScope.launch {
            try {
                credentialManager.clearCredentialState(
                    ClearCredentialStateRequest()
                )
            } catch (e: ClearCredentialException) {
                Log.w(
                    "SessionViewModel",
                    "Failed to clear credential state: " +
                            e.javaClass.simpleName
                )
            }
        }
    }
}
