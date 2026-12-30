package ao.isptec.geskitinfo.services

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import ao.isptec.geskitinfo.core.utils.GkResult
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

/** Escolha de uma conta Google do dispositivo. */
interface GoogleAccounts {
    /** Mostra as contas e devolve o ID token da escolhida; é o servidor que o verifica. [context]: a actividade. */
    suspend fun idToken(context: Context): GkResult<String>

    companion object {
        /** `code` quando o utilizador fecha a janela sem escolher. */
        const val CANCELLED = "CANCELADO"
    }
}

/** Contas reais, pelo Google Credential Manager. [clientId]: o ID de cliente OAuth do servidor. */
class CredentialManagerAccounts(private val clientId: String) : GoogleAccounts {
    override suspend fun idToken(context: Context): GkResult<String> {
        if (clientId.isBlank()) return GkResult.Err("O acesso com Google não está configurado nesta versão da app.")
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build())
            .build()
        return try {
            val credential = CredentialManager.create(context).getCredential(context, request).credential
            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                GkResult.Ok(GoogleIdTokenCredential.createFrom(credential.data).idToken)
            } else {
                GkResult.Err("A Google devolveu uma credencial inesperada.")
            }
        } catch (_: GetCredentialCancellationException) {
            GkResult.Err("Não foi escolhida nenhuma conta.", GoogleAccounts.CANCELLED)
        } catch (_: NoCredentialException) {
            GkResult.Err("Não há nenhuma conta Google disponível neste dispositivo.")
        } catch (_: GetCredentialException) {
            GkResult.Err("Não foi possível obter a conta Google. Tente novamente.")
        } catch (_: GoogleIdTokenParsingException) {
            GkResult.Err("A Google devolveu uma credencial inválida.")
        }
    }
}
