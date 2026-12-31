@file:Suppress("DEPRECATION")

package id.ac.binus.bloommts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.binus.bloommts.data.repository.RemoteCycleRepository
import id.ac.binus.bloommts.ui.navigation.AppNavigation
import id.ac.binus.bloommts.ui.screens.auth.LoginScreen
import id.ac.binus.bloommts.ui.screens.auth.Session
import id.ac.binus.bloommts.ui.screens.auth.SessionViewModel
import id.ac.binus.bloommts.ui.screens.personalization.PersonalizationScreen
import id.ac.binus.bloommts.ui.screens.personalization.PersonalizationViewModel
import id.ac.binus.bloommts.ui.theme.BloomMTSTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BloomMTSTheme {
                val model: SessionViewModel = viewModel()
                val state by model.session.collectAsState()
                val logout: () -> Unit = model::logout
                when (val current = state) {
                    is Session.Login -> LoginScreen(
                        onGoogleTokenReceived = { token ->
                            model.connect(token)
                        },
                        error = current.error,
                        modifier = Modifier.safeDrawingPadding()
                    )

                    Session.Loading -> Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }

                    Session.Unavailable -> Column(
                        Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("We couldn?t load your profile. Check your connection and try again.")
                        Button(onClick = { model.connect() }) { Text("Try again") }
                        TextButton(onClick = logout) { Text("Sign out") }
                    }

                    is Session.Ready -> SignedIn(current.repository, logout)
                }
            }
        }
    }
}

@Composable
private fun SignedIn(repository: RemoteCycleRepository, logout: () -> Unit) {
    val user by repository.profile.collectAsState()
    val lessons by repository.lessons.collectAsState()
    val saving by repository.saving.collectAsState()
    val failure by repository.failure.collectAsState()
    val profile = user ?: return
    key(profile.id) {
        if (profile.onboardingCompleted) {
            AppNavigation(repository, lessons, logout)
        } else {
            val model: PersonalizationViewModel = viewModel(key = "setup-" + profile.id) {
                PersonalizationViewModel(repository)
            }
            Box(Modifier.safeDrawingPadding()) {
                PersonalizationScreen(
                    viewModel = model,
                    onComplete = { model.completeOnboarding() })
            }
        }
    }
    if (saving) {
        Dialog(onDismissRequest = {}, properties = DialogProperties(false, false)) {
            CircularProgressIndicator()
        }
    }
    failure?.let { message ->
        AlertDialog(
            onDismissRequest = repository::dismissError,
            text = { Text(message) },
            confirmButton = { TextButton(onClick = repository::retrySave) { Text("Try again") } },
            dismissButton = { TextButton(onClick = repository::dismissError) { Text("Close") } }
        )
    }
}
