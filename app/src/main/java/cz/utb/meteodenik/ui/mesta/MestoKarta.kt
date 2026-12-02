package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R

@Composable
fun MestoKarta(
    radek: MestoSPocasim,
    modifier: Modifier = Modifier,
    vybrane: Boolean = false   // z lekce 08: vybrané město má rámeček
) {
    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        border = if (vybrane) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = radek.mesto.nazev, style = MaterialTheme.typography.titleMedium)
            val pocasi = radek.pocasi
            Text(
                // Cvičení 11.1: „-6,4 °C · jasno“ – číslo i popis ze strings.xml, nic natvrdo.
                text = if (pocasi != null) {
                    stringResource(R.string.pocasi_souhrn, pocasi.teplotaC, stringResource(pocasi.stav.popis()))
                } else {
                    stringResource(R.string.teplota_chybi)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
