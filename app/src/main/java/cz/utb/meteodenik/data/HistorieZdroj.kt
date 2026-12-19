package cz.utb.meteodenik.data

import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import kotlin.random.Random

class HistorieZdroj @Inject constructor(
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {
    suspend fun tydenniHistorie(nazevMesta: String): List<Double> = withContext(ioDispatcher) {
        Log.d(TAG, "withContext začátek ($nazevMesta): ${Thread.currentThread().name}")
        // Simulace blokující knihovny třetí strany, kterou nejde přepsat.
        Thread.sleep(2000)
        Log.d(TAG, "withContext konec: ${Thread.currentThread().name}")
        if (Random.nextInt(4) == 0) error("Historie není k dispozici")
        List(7) { Random.nextDouble(-5.0, 28.0) }
    }

    companion object {
        const val TAG = "Historie"
    }
}
