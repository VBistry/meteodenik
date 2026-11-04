package cz.utb.meteodenik.cv04.prehled

data class Mesto(val nazev: String, val teplota: Double)

fun Double.naTeplotu(): String = "$this C"

fun Mesto.popis(): String = "$nazev: ${teplota.naTeplotu()}"

sealed interface Stav {
    data object Nacita : Stav
    data object Chyba : Stav
    data object Prazdno : Stav
    data class Hotovo(val pocet: Int) : Stav
}

fun Stav.text(): String = when (this) {
    Stav.Nacita -> "Načítám…"
    Stav.Chyba -> "Chyba"
    Stav.Prazdno -> "Nic tu není"
    is Stav.Hotovo -> "Měst: $pocet"
}

class Prehled(private val mesta: List<Mesto>) {

    val stav: Stav = if (mesta.isEmpty()) Stav.Prazdno else Stav.Hotovo(mesta.size)

    fun nejteplejsi(): Mesto? = mesta.maxByOrNull { it.teplota }

    fun vypis() {
        mesta.forEach { println(it.popis()) }
        println(stav.text())
        nejteplejsi()?.let { println("Nejtepleji: ${it.nazev} (${it.teplota.naTeplotu()})") }
    }
}

fun main() {
    Prehled(
        listOf(
            Mesto("Zlín", 21.4),
            Mesto("Brno", 23.0),
            Mesto("Otrokovice", 20.9),
        )
    ).vypis()
}
