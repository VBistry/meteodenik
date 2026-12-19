package cz.utb.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime

// Bezstavový obsah: tři stavy obrazovky (načítám / hotovo / chyba) podle MestaUiState.
@Composable
fun SeznamMestObsah(
    stav: MestaUiState,
    onZkusitZnovu: () -> Unit,
    onMestoKliknuto: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (stav.nacitaSe) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
        val duvod = stav.chyba
        if (duvod != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(duvod.textProUzivatele()),
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = onZkusitZnovu) {
                    Text(stringResource(R.string.akce_zkusit_znovu))
                }
            }
        }
        // Už načtená data se při chybě neschovávají – seznam je pod hláškou dál.
        LazyColumn {
            items(stav.mesta, key = { it.mesto.id }) { radek ->
                MestoKarta(
                    radek = radek,
                    jednotka = stav.jednotka,
                    modifier = Modifier.clickable { onMestoKliknuto(radek.mesto.id) }
                )
            }
        }
    }
}

private val ukazkoveRadky = listOf(
    MestoSPocasim(
        Mesto(1, "Zlín", 49.2265, 17.6683),
        MeteoZaznam(LocalDateTime.of(2026, 12, 2, 18, 45), -6.4, 91, 2.0, StavPocasi.JASNO)
    ),
    MestoSPocasim(
        Mesto(2, "Brno", 49.1951, 16.6068),
        MeteoZaznam(LocalDateTime.of(2026, 12, 2, 18, 45), -3.1, 85, 7.5, StavPocasi.POLOJASNO)
    ),
    MestoSPocasim(Mesto(3, "Ostrava", 49.8209, 18.2625), pocasi = null)
)

@Preview(name = "Seznam — hotovo", showBackground = true)
@Preview(name = "Seznam — hotovo, tmavý", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SeznamMestObsahHotovoPreview() {
    MeteoDenikTheme {
        Surface {
            SeznamMestObsah(stav = MestaUiState(mesta = ukazkoveRadky), onZkusitZnovu = {}, onMestoKliknuto = {})
        }
    }
}

@Preview(name = "Seznam — načítám", showBackground = true)
@Composable
private fun SeznamMestObsahNacitamPreview() {
    MeteoDenikTheme {
        Surface {
            SeznamMestObsah(
                stav = MestaUiState(mesta = ukazkoveRadky.map { it.copy(pocasi = null) }, nacitaSe = true),
                onZkusitZnovu = {}, onMestoKliknuto = {}
            )
        }
    }
}

@Preview(name = "Seznam — chyba, data zůstala", showBackground = true)
@Composable
private fun SeznamMestObsahChybaPreview() {
    MeteoDenikTheme {
        Surface {
            SeznamMestObsah(
                stav = MestaUiState(mesta = ukazkoveRadky, chyba = DuvodSelhani.BEZ_PRIPOJENI),
                onZkusitZnovu = {}, onMestoKliknuto = {}
            )
        }
    }
}
