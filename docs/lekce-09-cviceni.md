# Lekce 09 – doklady k povinným cvičením

Emulátor Pixel_8, Android 17 (API 37), debug build. Měřeno 19. 12. 2026.

## Cvičení 9.1 – blokující načtení přepsané na main-safe korutinu

`HistorieZdroj.tydenniHistorie()` je `suspend` a celé tělo běží ve `withContext(ioDispatcher)`.
Dispatcher dodává Hilt z `di/DispatcherModul.kt` (`@Named("io")`). `Thread.sleep(2000)` zůstal
jako simulace blokující knihovny.

### (a) UI během načítání neztuhne

Na obrazovce je v databázi zatím jen jedno město (Zlín), takže seznam není co scrollovat.
Místo scrollování jsem během načítání klepl na přepínač °C / °F: teplota se okamžitě
přepočítala na 49,8 °F, tlačítko „Načti historii“ bylo zašedlé a točil se indikátor
(snímek `lekce-09-historie-nacitam.png`). Po dvou sekundách se ukázalo sedm hodnot
(`lekce-09-historie-hodnoty.png`), jindy text „Chyba: Historie není k dispozici“.

### (b) Jména vláken v Logcatu (filtr `tag:Historie`)

Správná verze (s `withContext(ioDispatcher)`):

```
D Historie: ViewModel před voláním zdroje: main
D Historie: withContext začátek (Zlín): DefaultDispatcher-worker-3
D Historie: withContext konec: DefaultDispatcher-worker-3
```

Pro srovnání původní blokující kód (dočasně bez `withContext`, pak vráceno):

```
D Historie: ViewModel před voláním zdroje: main
D Historie: withContext začátek (Zlín): main
D Historie: withContext konec: main
I Choreographer: Skipped 121 frames!  The application may be doing too much work on its main thread.
```

Bez `withContext` blokuje `Thread.sleep` hlavní vlákno a 121 snímků (2 s) se zahodí.

## Cvičení 9.2 – periodická aktualizace přes CoroutineWorker

`prace/HistorieWorker.kt` (`@HiltWorker`, `@AssistedInject`, `HistorieZdroj` z 9.1 dodá Hilt).
Vstup: název města v `inputData` (`mesto`), výstup: počet dnů v `Data` (`pocetDnu`).
Při výjimce `Result.retry()`, dokud `runAttemptCount < 3`, pak `Result.failure()`.

Naplánování: `Planovac.naplanujHistorii()` – unikátní periodická úloha `historie-aktualizace`,
15 minut, `ExistingPeriodicWorkPolicy.UPDATE`, `NetworkType.CONNECTED`,
`setRequiresBatteryNotLow(true)`, značka `meteo`, exponenciální backoff od 30 s.
Volá se z UI (tlačítko „Naplánovat historii“) přes `LocalContext.current`; stav se čte
v composable přes `getWorkInfosForUniqueWorkFlow(...)` a `collectAsStateWithLifecycle`.

### Stav úlohy na obrazovce po klepnutí na „Naplánovat historii“

```
t+1 s: Stav úlohy: RUNNING
t+2 s: Stav úlohy: ENQUEUED
```

Periodická úloha bez `setInitialDelay` proběhne poprvé hned, pak se vrací do ENQUEUED
(`lekce-09-stav-ulohy.png`). Logcat:

```
D Historie: withContext začátek (Zlín): DefaultDispatcher-worker-4
D Historie: withContext konec: DefaultDispatcher-worker-4
I HistorieWorker: Historie pro Zlín stažena: 7 dnů (pokus 1)
I WM-WorkerWrapper: Worker result SUCCESS for Work [ ..., tags={ cz.utb.meteodenik.prace.HistorieWorker,meteo } ]
```

Podmínky v plánovači systému (`adb shell dumpsys jobscheduler`):

```
JOB androidx.work.systemjobscheduler:u0a233/5: ... #HistorieWorker# ...
  Requires: charging=false batteryNotLow=true deviceIdle=false
  Network type: NetworkRequest [ ... INTERNET&TRUSTED&VALIDATED ... ]
  Minimum latency: +14m59s993ms
```

### Vynucené spuštění (krok 6) a čekání na podmínku

Hned po naplánování periodické úlohy, která už v aktuálním intervalu proběhla, vynucený běh
WorkManager přeskočí jako předčasný (`Status ... is ENQUEUED; not doing any work`).
Proto jsem nejdřív nasimuloval vybitou baterii (`adb shell dumpsys battery unplug`,
`adb shell dumpsys battery set level 5`) a teprve pak klepl na „Naplánovat historii“:

```
Stav úlohy: ENQUEUED
JOB androidx.work.systemjobscheduler:u0a233/0: ... #HistorieWorker# ...
  Unsatisfied constraints: BATTERY_NOT_LOW
```

Úloha čekala na podmínku. Pak vynucení (WorkManager 2.11 má úlohy v jmenném prostoru,
proto `-n`):

```
adb shell cmd jobscheduler run -f -n androidx.work.systemjobscheduler cz.utb.meteodenik 0
Running job [FORCED]
```

Na obrazovce: `Stav úlohy: RUNNING` → `Stav úlohy: ENQUEUED`. Logcat:

```
D Historie: withContext začátek (Zlín): DefaultDispatcher-worker-1
D Historie: withContext konec: DefaultDispatcher-worker-1
I HistorieWorker: Historie pro Zlín stažena: 7 dnů (pokus 1)
I WM-WorkerWrapper: Worker result SUCCESS for Work [ ..., tags={ cz.utb.meteodenik.prace.HistorieWorker,meteo } ]
```

Nakonec `adb shell dumpsys battery reset`.

### Background Task Inspector

Panel Task Details (App Inspection › Background Task Inspector, řádek HistorieWorker):
třída `HistorieWorker`, značka `meteo`, v Execution podmínky „Network must be connected“
a „Requires battery not low“, frekvence Periodic (`lekce-09-task-details.png`).
Ve WorkContinuation je úloha jako jediný článek unikátního řetězce, v Results stav před
prvním během: Run count 0, výstup zatím žádný (`lekce-09-task-details-vysledky.png`).
