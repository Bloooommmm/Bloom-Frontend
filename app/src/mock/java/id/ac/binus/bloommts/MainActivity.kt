package id.ac.binus.bloommts

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.binus.bloommts.data.repository.MockCycleRepository
import id.ac.binus.bloommts.data.repository.MockLearnRepository
import id.ac.binus.bloommts.ui.components.button.CustomElevatedButton
import id.ac.binus.bloommts.ui.navigation.AppNavigation
import id.ac.binus.bloommts.ui.screens.auth.LoginScreen
import id.ac.binus.bloommts.ui.screens.auth.SessionErrorScreen
import id.ac.binus.bloommts.ui.screens.personalization.PersonalizationScreen
import id.ac.binus.bloommts.ui.screens.personalization.PersonalizationViewModel
import id.ac.binus.bloommts.ui.theme.BloomMTSTheme

class MockSessionViewModel : ViewModel() {
    val cycles = MockCycleRepository()
    val lessons = MockLearnRepository()
    var signedIn by mutableStateOf(false)
    var showError by mutableStateOf(false)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BloomMTSTheme {
                val session: MockSessionViewModel = viewModel()
                val profile by session.cycles.profile.collectAsStateWithLifecycle()
                when {
                    session.showError -> SessionErrorScreen(
                        onRetry = {
                            session.showError = false
                            session.signedIn = true
                        },
                        onLogout = { session.showError = false },
                        modifier = Modifier.safeDrawingPadding()
                    )

                    !session.signedIn -> LoginScreen(Modifier.safeDrawingPadding()) {
                        CustomElevatedButton(
                            onClick = { session.signedIn = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Continue offline")
                        }
                        TextButton(onClick = { session.showError = true }) {
                            Text("Simulate connection error")
                        }
                    }

                    profile?.onboardingCompleted != true -> {
                        val setup: PersonalizationViewModel = viewModel {
                            PersonalizationViewModel(session.cycles)
                        }
                        Box(Modifier.safeDrawingPadding()) {
                            PersonalizationScreen(
                                viewModel = setup,
                                onComplete = { setup.completeOnboarding() }
                            )
                        }
                    }

                    else -> AppNavigation(
                        repository = session.cycles,
                        learnRepository = session.lessons,
                        onLogout = { session.signedIn = false }
                    )
                }
            }
        }
    }
}
