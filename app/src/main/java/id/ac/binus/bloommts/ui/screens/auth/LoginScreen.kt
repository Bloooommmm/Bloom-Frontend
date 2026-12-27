package id.ac.binus.bloommts.ui.screens.auth

import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import id.ac.binus.bloommts.BuildConfig
import id.ac.binus.bloommts.R
import id.ac.binus.bloommts.data.repository.RemoteAuthRepository
import id.ac.binus.bloommts.ui.components.button.CustomElevatedButton
import id.ac.binus.bloommts.ui.theme.Border
import id.ac.binus.bloommts.ui.theme.Surface
import id.ac.binus.bloommts.ui.theme.TextPrimary
import id.ac.binus.bloommts.ui.theme.TextSecondary
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLoginClick: () -> Unit,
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Surface)
            .padding(horizontal = 28.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Image(
            painter = painterResource(id = R.drawable.bloom_logo_text),
            contentDescription = "Bloom",
            modifier = Modifier
                .height(24.dp)
                .fillMaxWidth()
        )

        Spacer(modifier = Modifier.weight(0.7f))

        Image(
            painter = painterResource(id = R.drawable.login_illustration),
            contentDescription = "Bloom illustration",
            modifier = Modifier
                .fillMaxWidth()
                .weight(2.4f)
        )

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = "Your journey starts here!",
            color = TextPrimary,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Track your cycle and understand more about yourself with Bloom.",
            color = TextSecondary,
            fontSize = 15.sp,
            textAlign = TextAlign.Center,
            lineHeight = 23.sp,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.weight(0.8f))

        CustomElevatedButton(
            onClick = {
                if (webClientId.isBlank() || webClientId == "YOUR_WEB_CLIENT_ID") {
                    Toast.makeText(
                        context,
                        "Harap isi WEB_CLIENT_ID di local.properties atau strings.xml",
                        Toast.LENGTH_LONG
                    ).show()
                    onLoginClick()
                    return@CustomElevatedButton
                }

                isLoading = true
                performGoogleSignIn(
                    context = context,
                    scope = scope,
                    webClientId = webClientId,
                    onSuccess = {
                        isLoading = false
                        onLoginClick()
                    },
                    onError = { message ->
                        isLoading = false
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                    }
                )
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

private fun performGoogleSignIn(
    context: Context,
    scope: CoroutineScope,
    webClientId: String,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
) {
    val credentialManager = CredentialManager.create(context)
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId(webClientId)
        .build()

    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    scope.launch {
        try {
            val result = credentialManager.getCredential(
                request = request,
                context = context
            )
            val credential = result.credential

            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdTokenCredential.idToken
                val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)

                FirebaseAuth.getInstance().signInWithCredential(firebaseCredential)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val user = FirebaseAuth.getInstance().currentUser
                            user?.getIdToken(false)?.addOnSuccessListener { tokenResult ->
                                val token = tokenResult.token
                                if (token != null) {
                                    RemoteAuthRepository(context).syncFirebaseToBackend(
                                        token = token,
                                        onSuccess = { onSuccess() },
                                        onError = { onSuccess() }
                                    )
                                } else {
                                    onSuccess()
                                }
                            } ?: onSuccess()
                        } else {
                            val msg = task.exception?.localizedMessage ?: "Failed to login"
                            Log.e("LoginScreen", msg)
                            onError(msg)
                        }
                    }
            } else {
                onError("Credential isn't recognized")
            }
        } catch (e: GoogleIdTokenParsingException) {
            Log.e("LoginScreen", "Token error: ${e.message}", e)
            onError("Fail to procced token")
        } catch (e: GetCredentialException) {
            Log.e("LoginScreen", "Google sign-in fail: ${e.message}", e)
            onError("Sign-in canceled or failed")
        } catch (e: Exception) {
            Log.e("LoginScreen", "Error: ${e.message}", e)
            onError("An error occured when login")
        }
    }
}
