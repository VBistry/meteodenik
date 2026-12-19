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
