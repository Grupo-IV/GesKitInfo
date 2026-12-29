package ao.isptec.geskitinfo.core.utils

import java.time.LocalDateTime

/**
 * "Agora" simulado e **fixo** para a Etapa 2 (ver decisão D5).
 *
 * Fixar o instante torna o estado de entrega determinístico: o pedido #0119
 * (prazo 06 Dez) aparece sempre ATRASADA e o #0123 (prazo hoje 17:30) NORMAL.
 */
object AppClock {
    /** 08 Dez 2026, 11:00 (dia da apresentação da GUI). */
    fun now(): LocalDateTime = LocalDateTime.of(2026, 12, 8, 11, 0)
}
