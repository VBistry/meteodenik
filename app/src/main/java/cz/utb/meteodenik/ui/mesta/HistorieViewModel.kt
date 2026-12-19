package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HistorieViewModel @Inject constructor(
    private val zdroj: HistorieZdroj
) : ViewModel() {

    private val _stav = MutableStateFlow(HistorieUiState())
    val stav: StateFlow<HistorieUiState> = _stav.asStateFlow()

    fun nactiHistorii() {
        viewModelScope.launch {
            _stav.update { it.copy(nacitaSe = true, chyba = null) }
            Log.d(HistorieZdroj.TAG, "ViewModel před voláním zdroje: ${Thread.currentThread().name}")
            try {
                val hodnoty = zdroj.tydenniHistorie(MESTO)
                _stav.update { it.copy(nacitaSe = false, hodnoty = hodnoty) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _stav.update {
                    it.copy(nacitaSe = false, hodnoty = emptyList(), chyba = e.message)
                }
            }
        }
    }

    private companion object {
        const val MESTO = "Zlín"
    }
}
