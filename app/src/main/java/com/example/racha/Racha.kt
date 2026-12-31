package com.example.racha

import java.time.LocalDate

data class Moneda(val nombre: String, val dias: Int)

/** De menor a mayor. Los años se cuentan como 365 días. */
val MONEDAS = listOf(
    Moneda("Papel higiénico", 1),
    Moneda("Papel de cocina", 2),
    Moneda("Folio", 3),
    Moneda("Cartón", 5),
    Moneda("Cartulina", 7),
    Moneda("Madera", 10),
    Moneda("Piedra", 14),
    Moneda("Plástico", 18),
    Moneda("Hierro", 21),
    Moneda("Aluminio", 25),
    Moneda("Cobre", 30),
    Moneda("Plata", 40),
    Moneda("Oro", 50),
    Moneda("Platino", 60),
    Moneda("Ópalo", 75),
    Moneda("Zafiro", 90),
    Moneda("Esmeralda", 120),
    Moneda("Rubí", 180),
    Moneda("Diamante", 365),
    Moneda("Diamante rosa", 730),
    Moneda("Diamante azul", 1095),
    Moneda("Diamante rojo", 1825)
)

/**
 * Lógica de la racha, sin nada de Android.
 * ultimoDia es el último día ya resuelto (marcado, respondido o reiniciado).
 */
data class Estado(
    val racha: Int = 0,
    val mejor: Int = 0,
    val ultima: Int = 0,
    val ultimoDia: LocalDate? = null
) {
    /** Las monedas salen de la racha actual, así que al llegar a 0 se pierden. */
    val monedas: List<Moneda> get() = MONEDAS.filter { it.dias <= racha }

    /** Día anterior a hoy que aún está sin responder, o null si no queda ninguno. */
    fun diaPendiente(hoy: LocalDate): LocalDate? =
        ultimoDia?.plusDays(1)?.takeIf { it.isBefore(hoy) }

    fun puedeMarcar(hoy: LocalDate): Boolean =
        ultimoDia == null || (ultimoDia.isBefore(hoy) && diaPendiente(hoy) == null)

    fun marcarHoy(hoy: LocalDate): Estado =
        if (puedeMarcar(hoy)) conRacha(racha + 1, hoy) else this

    fun responder(hoy: LocalDate, venciste: Boolean): Estado {
        val dia = diaPendiente(hoy) ?: return this
        return if (venciste) conRacha(racha + 1, dia) else aCero(dia)
    }

    fun reiniciar(hoy: LocalDate): Estado = aCero(hoy)

    /** El número introducido incluye el día de hoy. */
    fun definir(dias: Int, hoy: LocalDate): Estado =
        if (dias <= 0) aCero(hoy) else conRacha(dias, hoy)

    private fun conRacha(dias: Int, dia: LocalDate) =
        copy(racha = dias, mejor = maxOf(mejor, dias), ultimoDia = dia)

    private fun aCero(dia: LocalDate) =
        copy(racha = 0, ultima = if (racha > 0) racha else ultima, ultimoDia = dia)
}
