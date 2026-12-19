package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HistorieSekce(viewModel: HistorieViewModel = hiltViewModel()) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(onClick = viewModel::nactiHistorii, enabled = !stav.nacitaSe) {
            Text("Načti historii")
        }
        when {
            stav.nacitaSe -> CircularProgressIndicator(modifier = Modifier.size(32.dp))
            stav.chyba != null -> Text("Chyba: ${stav.chyba}")
            stav.hodnoty.isNotEmpty() -> Text(stav.hodnoty.joinToString { "%.1f".format(it) })
        }
    }
}
