package pl.zbiorki.app.data

import java.util.UUID

/** Jedna osoba na liście. Kwoty trzymamy w groszach, żeby uniknąć błędów zaokrągleń. */
data class Wpis(
    val id: String = UUID.randomUUID().toString(),
    val numer: Int,
    val osoba: String,
    val kwota: Long,
)

/** Lista (zbiórka): do czego jest, jaki ma cel i kto ile wpłacił. */
data class Zbiorka(
    val id: String = UUID.randomUUID().toString(),
    val nazwa: String,
    val cel: Long,
    val wpisy: List<Wpis> = emptyList(),
    val utworzono: Long = System.currentTimeMillis(),
) {
    val suma: Long get() = wpisy.sumOf { it.kwota }

    /** Dodatnie = ile jeszcze brakuje, 0 = zgadza się, ujemne = nadwyżka. */
    val brakuje: Long get() = cel - suma
}
