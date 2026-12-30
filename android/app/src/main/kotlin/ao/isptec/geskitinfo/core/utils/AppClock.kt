package ao.isptec.geskitinfo.core.utils

import java.time.LocalDateTime
import java.time.ZoneId

/**
 * "Agora" da app: a hora de Luanda ou, só com dados simulados, um instante
 * **fixo** (ver decisão D5).
 *
 * Fixar o instante torna o estado de entrega determinístico: o pedido #0119
 * (prazo 06 Dez) aparece sempre ATRASADA e o #0123 (prazo hoje 17:30) NORMAL.
 */
object AppClock {
    val LUANDA: ZoneId = ZoneId.of("Africa/Luanda")

    /** 08 Dez 2026, 11:00 (dia da apresentação da GUI); nulo = hora real. */
    @Volatile
    var fixed: LocalDateTime? = LocalDateTime.of(2026, 12, 8, 11, 0)

    fun now(): LocalDateTime = fixed ?: LocalDateTime.now(LUANDA)
}
