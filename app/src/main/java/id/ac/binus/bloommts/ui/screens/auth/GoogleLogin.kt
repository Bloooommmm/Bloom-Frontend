package id.ac.binus.bloommts.ui.screens.auth

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import id.ac.binus.bloommts.R
import id.ac.binus.bloommts.ui.components.button.CustomElevatedButton
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import kotlinx.coroutines.launch

@Composable
fun GoogleLogin(
    onGoogleTokenReceived: (String) -> Unit,
    error: String? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }

    val webClientId = stringResource(id = R.string.default_web_client_id)

    LaunchedEffect(error) {
        error?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
        }
    }

    LoginScreen(modifier) {
        CustomElevatedButton(
            onClick = {
                if (webClientId.isBlank() ||
                    webClientId == "YOUR_WEB_CLIENT_ID"
                ) {
                    Toast.makeText(
                        context,
                        "Google Sign-In is not configured.",
                        Toast.LENGTH_LONG
                    ).show()

                    return@CustomElevatedButton
                }

                isLoading = true

                scope.launch {
                    try {
                        val idToken = performGoogleSignIn(
                            context = context,
                            webClientId = webClientId
                        )

                        onGoogleTokenReceived(idToken)
                    } catch (_: GetCredentialCancellationException) {
                        // The user canceled the sign-in process.
                    } catch (_: NoCredentialException) {
                        Toast.makeText(
                            context,
                            "No Google account is available.",
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (_: GoogleIdTokenParsingException) {
                        Toast.makeText(
                            context,
                            "Unable to process your Google account.",
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (e: GetCredentialException) {
                        Log.e(
                            "GoogleLogin",
                            "Google Sign-In failed: ${e.javaClass.simpleName}"
                        )

                        Toast.makeText(
                            context,
                            "Google Sign-In failed. Please try again.",
                            Toast.LENGTH_SHORT
                        ).show()
                    } catch (_: IllegalStateException) {
                        Toast.makeText(
                            context,
                            "Unsupported Google credential.",
                            Toast.LENGTH_SHORT
                        ).show()
                    } finally {
                        isLoading = false
                    }
                }
            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth(),
            backgroundColor = Surface,
            contentColor = TextPrimary,
            shadowColor = Border,
            outlineColor = Border,
            height = 60.dp
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = TextPrimary,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Signing in...",
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary.copy(alpha = 0.75f)
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.ic_google),
                    contentDescription = "Google",
                    modifier = Modifier.size(24.dp)
                )

                Spacer(Modifier.width(4.dp))

                Text(
                    text = "Sign in with Google",
                    fontWeight = FontWeight.SemiBold,
                    color = TextPrimary.copy(alpha = 0.75f)
                )
            }
        }
    }
}

private suspend fun performGoogleSignIn(
    context: Context,
    webClientId: String
): String {
    val credentialManager = CredentialManager.create(context)

    val googleSignInOption = GetSignInWithGoogleOption
        .Builder(webClientId)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleSignInOption)
        .build()

    val result = credentialManager.getCredential(
        context = context,
        request = request
    )

    val credential = result.credential

    if (
        credential !is CustomCredential ||
        credential.type !=
        GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
    ) {
        error("Unsupported Google credential")
    }

    return GoogleIdTokenCredential
        .createFrom(credential.data)
        .idToken
}
