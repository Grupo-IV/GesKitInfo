package ao.isptec.geskitinfo.servidor.adaptador.saida.seguranca

import ao.isptec.geskitinfo.servidor.aplicacao.porta.saida.*
import ao.isptec.geskitinfo.servidor.configuracao.Propriedades
import ao.isptec.geskitinfo.servidor.dominio.Erros
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator
import org.springframework.security.oauth2.core.OAuth2Error
import org.springframework.security.oauth2.core.OAuth2TokenValidator
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult
import org.springframework.security.oauth2.jwt.*
import org.springframework.stereotype.Component
import java.security.KeyFactory
import java.security.PublicKey
import java.security.SecureRandom
import java.security.Signature
import java.security.interfaces.ECPublicKey
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

@Component
class CifraArgon2 : CifraPalavraPasse {
    private val argon2 = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8()
    override fun cifrar(palavraPasse: String): String = checkNotNull(argon2.encode(palavraPasse))
    override fun confere(palavraPasse: String, hash: String) = argon2.matches(palavraPasse, hash)
}

@Component
class GeradorSeguro : GeradorSegredos {
    private val aleatorio = SecureRandom()
    private fun aleatorio(bytes: Int) =
        Base64.getUrlEncoder().withoutPadding().encodeToString(ByteArray(bytes).also(aleatorio::nextBytes))

    override fun token() = aleatorio(16)
    override fun seisDigitos() = aleatorio.nextInt(1_000_000).toString().padStart(6, '0')
    override fun id(prefixo: String) = "$prefixo-${aleatorio(9)}"
}

/** ID token da Google: assinatura pelas chaves públicas, emissor, destinatário (aud), validade e email verificado. */
@Component
class GoogleOidc(private val propriedades: Propriedades) : VerificadorGoogle {
    private val descodificador by lazy {
        NimbusJwtDecoder.withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs").build().apply {
            setJwtValidator(DelegatingOAuth2TokenValidator(JwtTimestampValidator(), OAuth2TokenValidator<Jwt>(::validarOrigem)))
        }
    }

    private fun validarOrigem(jwt: Jwt): OAuth2TokenValidatorResult {
        val valido = jwt.getClaimAsString("iss") in setOf("https://accounts.google.com", "accounts.google.com") &&
            propriedades.googleClientId in jwt.audience.orEmpty() &&
            jwt.getClaimAsString("email_verified") == "true"
        return if (valido) OAuth2TokenValidatorResult.success() else OAuth2TokenValidatorResult.failure(OAuth2Error("invalid_token"))
    }

    override fun verificar(idToken: String): IdentidadeGoogle {
        if (propriedades.googleClientId.isBlank()) throw Erros.googleNaoConfigurado()
        val jwt = try {
            descodificador.decode(idToken)
        } catch (_: JwtException) {
            throw Erros.tokenInvalido()
        }
        val email = jwt.getClaimAsString("email") ?: throw Erros.tokenInvalido()
        return IdentidadeGoogle(jwt.subject ?: throw Erros.tokenInvalido(), email, jwt.getClaimAsString("name"))
    }
}

/** ECDSA P-256 com SHA-256: o que o Android Keystore gera e guarda em hardware. */
@Component
class AssinaturaEcdsa : VerificadorAssinatura {
    private fun ler(chave: String): PublicKey? = try {
        KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(Base64.getDecoder().decode(chave)))
            .takeIf { (it as ECPublicKey).params.curve.field.fieldSize == 256 }
    } catch (_: Exception) {
        null
    }

    override fun chaveValida(chave: String) = ler(chave) != null

    override fun confere(chave: String, mensagem: String, assinatura: String): Boolean = try {
        Signature.getInstance("SHA256withECDSA").run {
            initVerify(ler(chave))
            update(mensagem.toByteArray(Charsets.UTF_8))
            verify(Base64.getDecoder().decode(assinatura))
        }
    } catch (_: Exception) {
        false
    }
}
