package cz.utb.meteodenik.ui.mesta

import cz.utb.meteodenik.model.Mesto

// Jedna neměnná třída popisuje celou obrazovku seznamu. Změna = nová instance, nikdy přepis.
data class MestaUiState(
    val mesta: List<Mesto> = emptyList(),
    val vybraneMestoId: Int? = null,
    val jeDuplikat: Boolean = false,   // cvičení 7.2: pole ukáže chybu „město už v seznamu je“
    val nacitaSe: Boolean = false,     // zaplní se v lekci 11
    val chyba: Int? = null             // identifikátor stringového zdroje, ne hotový text (lekce 11)
)
