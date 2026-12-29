package ao.isptec.geskitinfo.servidor.dominio

import java.security.MessageDigest
import java.util.HexFormat

/** SHA-256 em hexadecimal: usado para o sid, o qrToken e a cadeia de actos. */
fun sha256(texto: String): String = sha256(texto.toByteArray(Charsets.UTF_8))

fun sha256(bytes: ByteArray): String = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes))
