package ao.isptec.geskitinfo.data.remote

import ao.isptec.geskitinfo.core.utils.GkResult
import ao.isptec.geskitinfo.data.models.Department
import ao.isptec.geskitinfo.data.models.Session
import ao.isptec.geskitinfo.data.models.User
import ao.isptec.geskitinfo.data.models.UserRole
import ao.isptec.geskitinfo.data.repositories.AuthRepository
import org.json.JSONObject

/** Registo, login e logout no servidor central (M1 a M6). */
class RemoteAuthRepository(private val api: ApiClient, private val areas: Areas, private val device: String) : AuthRepository {
    override suspend fun departments(): GkResult<List<Department>> = api.call("GET", "/areas") { r ->
        val areas = r.getJSONObject("dados").getJSONArray("areas")
        List(areas.length()) { i -> areas.getJSONObject(i).let { Department(it.getString("id"), it.getString("nome")) } }
    }

    override suspend fun login(email: String, password: String): GkResult<Session> {
        if (email.isBlank() || password.isBlank()) return GkResult.Err("Preencha o email e a palavra-passe.")
        val body = JSONObject().put("email", email).put("palavraPasse", password).put("dispositivo", device)
        return openSession("/sessoes", body)
    }

    override suspend fun loginWithGoogle(idToken: String): GkResult<Session> =
        openSession("/sessoes/google", JSONObject().put("idToken", idToken).put("dispositivo", device))

    override suspend fun registerWithGoogle(idToken: String, departmentId: String): GkResult<Session> =
        openSession("/utilizadores/google", JSONObject().put("idToken", idToken).put("area", departmentId).put("dispositivo", device))

    /** Mensagens que devolvem uma sessão nova: M3, M4 e M5 têm a mesma resposta. */
    private suspend fun openSession(path: String, body: JSONObject): GkResult<Session> {
        val result = api.call("POST", path, body) { r ->
            val d = r.getJSONObject("dados")
            Session(
                sessionId = d.getString("sessionId"),
                user = User(
                    id = d.getString("id"),
                    name = d.getString("nome"),
                    email = d.getString("email"),
                    department = d.getString("area"),
                    role = UserRole.valueOf(d.getString("perfil")),
                    password = "",
                ),
            )
        }
        val session = result.valueOrNull ?: return result
        api.sessionId = session.sessionId
        // O servidor devolve o id da área; sem o nome, o id chega para continuar.
        val area = areas.names()[session.user.department]
        return GkResult.Ok(if (area == null) session else session.copy(user = session.user.copy(department = area)))
    }

    override suspend fun register(email: String, departmentId: String, password: String): GkResult<Session> {
        val body = JSONObject().put("email", email).put("area", departmentId).put("palavraPasse", password)
        return when (val created = api.call("POST", "/utilizadores", body) { }) {
            is GkResult.Err -> created
            is GkResult.Ok -> when (val session = login(email, password)) {
                is GkResult.Ok -> session
                is GkResult.Err -> GkResult.Err("A conta foi criada, mas não foi possível entrar. Volte ao início de sessão.", session.code)
            }
        }
    }

    /** Termina a sessão no aparelho mesmo que o servidor não responda (lá, expira sozinha). */
    override suspend fun logout() {
        api.call("DELETE", "/sessoes/actual") { }
        api.sessionId = null
    }
}
