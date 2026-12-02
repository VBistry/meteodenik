# Lekce 11 – tři stavy a tři různé chyby (cvičení 11.2)

Měřeno na emulátoru Pixel 8, Android 17 (API 37), 2. 12. 2026. Všechny dočasné změny v kódu jsou po měření vrácené a odevzdaná verze data načítá.

## Tři stavy obrazovky

| Stav | Jak vyvolán | Co je vidět | Snímek |
|---|---|---|---|
| **Načítám** | `adb emu network speed gsm` a `network delay gprs`, pak Obnovit | lineární indikátor pod nadpisem; už načtené teploty zůstávají pod ním | [nacitam](lekce-11-stav-nacitam.png) |
| **Hotovo** | běžné spuštění | teploty se slovním popisem, žádná hláška | [seznam](lekce-11-seznam.png) |
| **Chyba** | viz tabulka níže | text ze `strings.xml` a tlačítko Zkusit znovu; už načtená data se neschovávají | snímky níže |

## Tři různé chyby

| # | Jak vyvoláno | Výjimka (řádek z Logcatu, tag `Sit`) | Důvod | Hláška v aplikaci | Snímek |
|---|---|---|---|---|---|
| 1 | letadlový režim (`adb shell cmd connectivity airplane-mode enable`), pak Obnovit | `JINA_CHYBA_SITE: java.net.ConnectException: Failed to connect to api.open-meteo.com/157.90.83.168:443` a pro další dvě města `BEZ_PRIPOJENI: java.net.UnknownHostException: Unable to resolve host "api.open-meteo.com"` | `JINA_CHYBA_SITE` (první chyba) | „Spojení se nepovedlo dokončit.“ | [letadlo](lekce-11-chyba-letadlo.png) |
| 2 | dočasně `readTimeout(1, TimeUnit.MILLISECONDS)` v `Sit.kt` | `SERVER_NEODPOVIDA: java.net.SocketTimeoutException: Read timed out` | `SERVER_NEODPOVIDA` | „Server neodpovídá. Zkuste to prosím za chvíli.“ | [timeout](lekce-11-chyba-timeout.png) |
| 3 | dočasně `@GET("v1/neexistuje")` v `MeteoApi.kt` | `HTTP 404: retrofit2.HttpException: HTTP 404 Not Found` (OkHttp: `<-- 404 Not Found https://api.open-meteo.com/v1/neexistuje?...`) | `CHYBA_POZADAVKU` | „Data se nepovedlo načíst. Zkuste město odebrat a přidat znovu.“ | [404](lekce-11-chyba-404.png) |

Všechny tři hlášky se liší. U chyb 2 a 3 nebyla data předem načtená (nové spuštění), proto u měst zůstalo „Teplota není k dispozici“. U chyby 1 zůstaly teploty z předchozího načtení.

### Zkusit znovu funguje

Po vypnutí letadlového režimu a klepnutí na **Zkusit znovu** odešly tři požadavky s kódem 200, hláška zmizela a teploty se načetly.

## Zjištění: proč letadlo nedalo „Nejste připojeni k internetu“

Očekával jsem `BEZ_PRIPOJENI`. Skutečnost (dvakrát po sobě, i po minutě čekání):

- **První** požadavek skončil `ConnectException`. OkHttp měl adresu serveru `157.90.83.168` z předchozího spojení, takže DNS dotaz nepotřeboval a selhalo až navázání spojení.
- **Další** požadavky skončily `UnknownHostException`, protože DNS v letadlovém režimu nefunguje.
- `MestaViewModel` zobrazí **první** chybu (`prvniChyba`), a `ConnectException` padá v `bezpecneVolani` až do obecné větve `catch (e: IOException)`, proto „Spojení se nepovedlo dokončit.“

Důsledek: stejně jako to, že špatná doména dává hlášku „bez připojení“ (krok 8C průchodu), ani hláška není spolehlivý důkaz toho, co se doopravdy stalo. Možná oprava (zatím neprovedená, kód je podle skript): přidat `catch (e: ConnectException)` s důvodem `BEZ_PRIPOJENI` před obecnou `IOException`.

## Network Inspector

Údaje o požadavcích (URL, kód, doba, velikost) jsou v [lekce-11-sit.md](lekce-11-sit.md). Snímky z Network Inspectoru je potřeba pořídit ručně v Android Studiu (View › Tool Windows › App Inspection › Network Inspector) a uložit jako `docs/lekce-11-network-inspector.png`.
