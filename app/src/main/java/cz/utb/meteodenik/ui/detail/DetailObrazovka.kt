package cz.utb.meteodenik.ui.detail

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.mesta.popis
import cz.utb.meteodenik.ui.mesta.textProUzivatele
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

// Stavová obálka: zná ViewModel. Navigaci nezná – dostane jen lambdu onZpet.
@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    DetailObsah(stav = stav, onZpet = onZpet, onZkusitZnovu = viewModel::nactiPocasi)
}

// Bezstavový obsah pro @Preview.
@Composable
private fun DetailObsah(
    stav: DetailUiState,
    onZpet: () -> Unit,
    onZkusitZnovu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(modifier = modifier) { insety ->
        Column(modifier = Modifier.padding(insety).padding(16.dp)) {
            if (stav.nacitaSe) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            val mesto = stav.mesto
            if (mesto == null) {
                // Město s daným id neexistuje (třeba ho mezitím někdo smazal).
                Text(
                    text = stringResource(R.string.mesto_nezname),
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = stringResource(R.string.detail_mesto_nenalezeno),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(text = mesto.nazev, style = MaterialTheme.typography.headlineMedium)
                val pocasi = stav.pocasi
                if (pocasi != null) {
                    Text(
                        text = stringResource(R.string.teplota_format, pocasi.teplotaC),
                        style = MaterialTheme.typography.displaySmall
                    )
                    Text(
                        text = stringResource(pocasi.stav.popis()),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.detail_vlhkost, pocasi.vlhkostProcent),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    Text(
                        text = stringResource(R.string.detail_vitr, pocasi.rychlostVetruKmH),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(
                            R.string.detail_cas_mereni,
                            pocasi.cas.format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT))
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (!stav.nacitaSe && stav.chyba == null) {
                    Text(stringResource(R.string.teplota_chybi))
                }
                val duvod = stav.chyba
                if (duvod != null) {
                    Text(
                        text = stringResource(duvod.textProUzivatele()),
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    TextButton(onClick = onZkusitZnovu) {
                        Text(stringResource(R.string.akce_zkusit_znovu))
                    }
                }
            }
            Button(onClick = onZpet, modifier = Modifier.padding(top = 24.dp)) {
                Text(stringResource(R.string.zpet))
            }
        }
    }
}

private val ukazkaBrno = Mesto(id = 2, nazev = "Brno", sirka = 49.1951, delka = 16.6068)
private val ukazkaPocasi =
    MeteoZaznam(LocalDateTime.of(2026, 12, 2, 18, 45), -3.1, 85, 7.5, StavPocasi.POLOJASNO)

@Preview(name = "Detail — světlý", showBackground = true)
@Preview(name = "Detail — tmavý", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DetailObsahPreview() {
    MeteoDenikTheme {
        DetailObsah(stav = DetailUiState(ukazkaBrno, ukazkaPocasi), onZpet = {}, onZkusitZnovu = {})
    }
}

@Preview(name = "Detail — chyba sítě", showBackground = true)
@Composable
private fun DetailObsahChybaPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(ukazkaBrno, chyba = DuvodSelhani.BEZ_PRIPOJENI),
            onZpet = {}, onZkusitZnovu = {}
        )
    }
}

@Preview(name = "Detail — město neexistuje", showBackground = true)
@Composable
private fun DetailObsahNeexistujePreview() {
    MeteoDenikTheme {
        DetailObsah(stav = DetailUiState(mesto = null), onZpet = {}, onZkusitZnovu = {})
    }
}
