package ao.isptec.geskitinfo.core.utils

import java.time.LocalDateTime

/** Formatação de datas em português (ex.: "08 Dez 2026 • 10:15"). */
object DatePt {
    private val meses = listOf("Jan", "Fev", "Mar", "Abr", "Mai", "Jun", "Jul", "Ago", "Set", "Out", "Nov", "Dez")

    private fun pad(v: Int) = v.toString().padStart(2, '0')

    /** "08 Dez 2026" */
    fun date(d: LocalDateTime) = "${pad(d.dayOfMonth)} ${meses[d.monthValue - 1]} ${d.year}"

    /** "10:15" */
    fun time(d: LocalDateTime) = "${pad(d.hour)}:${pad(d.minute)}"

    /** "08 Dez 2026 • 10:15" */
    fun dateTime(d: LocalDateTime) = "${date(d)} • ${time(d)}"

    /** "08 Dez" (curto) */
    fun dayMonth(d: LocalDateTime) = "${pad(d.dayOfMonth)} ${meses[d.monthValue - 1]}"
}
