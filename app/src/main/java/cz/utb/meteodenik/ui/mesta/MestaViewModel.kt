package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MestaZdroj
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

class MestaViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Vybrané město je v SavedStateHandle, takže přežije i smrt procesu.
    private val vybraneMestoId: StateFlow<Int?> =
        savedStateHandle.getStateFlow<Int?>(KLIC_VYBRANE_MESTO, null)

    // Soukromý a měnitelný – jen ViewModel smí nastavit chybu duplicity.
    private val _jeDuplikat = MutableStateFlow(false)

    // Ven jde jen StateFlow ke čtení (typ napsaný výslovně, ne odvozený MutableStateFlow).
    val uiState: StateFlow<MestaUiState> =
        combine(MestaZdroj.mesta, vybraneMestoId, _jeDuplikat) { seznam, vybraneId, duplikat ->
            MestaUiState(mesta = seznam, vybraneMestoId = vybraneId, jeDuplikat = duplikat)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MestaUiState()
        )

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
    }

    /** Vrátí true, když se město přidalo (UI pak vyprázdní pole). Prázdný vstup ignoruje. */
    fun pridejMesto(nazev: String): Boolean {
        val cistyNazev = nazev.trim()
        if (cistyNazev.isEmpty()) return false
        // Duplikát bez ohledu na velikost písmen a mezery okolo (cvičení 7.2).
        val uzExistuje = MestaZdroj.mesta.value.any { it.nazev.trim().equals(cistyNazev, ignoreCase = true) }
        if (uzExistuje) {
            _jeDuplikat.value = true
            return false
        }
        MestaZdroj.pridej(cistyNazev)
        return true
    }

    /** Uživatel změnil text v poli – chyba duplicity už neplatí. */
    fun zrusChybuDuplikatu() {
        _jeDuplikat.value = false
    }

    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)
        if (vybraneMestoId.value == id) savedStateHandle[KLIC_VYBRANE_MESTO] = null
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("Stav", "MestaViewModel onCleared")   // cvičení 8.1: při otočení se NEsmí vypsat
    }
}
