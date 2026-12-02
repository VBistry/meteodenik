# Lekce 11 – skutečná data z Open-Meteo (cvičení 11.1)

Měřeno na emulátoru Pixel 8, Android 17 (API 37), 2. 12. 2026.

## Ověření curlem

```
curl -s "https://api.open-meteo.com/v1/forecast?latitude=49.2265&longitude=17.6683&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m&timezone=auto"
```

Odpověď začínala `{"latitude":49.219643,...` a obsahovala objekt `current` s `"temperature_2m":-6.4` a `"weather_code":0`. Aplikace ukázala u Zlína **−6,4 °C · jasno**, tedy totéž.

## Požadavky aplikace

Po spuštění aplikace odešla tři volání, pro každé město jedno:

| Město | URL | Kód | Doba | Velikost | Content-Type |
|---|---|---|---|---|---|
| Zlín | `https://api.open-meteo.com/v1/forecast?latitude=49.2265&longitude=17.6683&current=temperature_2m%2Crelative_humidity_2m%2Cweather_code%2Cwind_speed_10m&timezone=auto` | 200 OK | 1101 ms (první spojení), po Obnovit 33 ms | 482 B | application/json; charset=utf-8 |
| Brno | `…latitude=49.1951&longitude=16.6068…` | 200 OK | 30 ms, po Obnovit 28 ms | 482 B | application/json; charset=utf-8 |
| Ostrava | `…latitude=49.8209&longitude=18.2625…` | 200 OK | 30 ms, po Obnovit 22 ms | 482 B | application/json; charset=utf-8 |

URL je totožná s příkazem curl, jen čárky jsou zakódované jako `%2C`. První požadavek trvá déle, protože se navazuje HTTPS spojení. Další ho znovu použijí.

Údaje pocházejí z Logcatu (filtr `OkHttp`, `HttpLoggingInterceptor` s úrovní `BODY` jen v ladicí verzi). Snímek z Network Inspectoru (View › Tool Windows › App Inspection) je potřeba přidat ručně z Android Studia: `docs/lekce-11-network-inspector.png`.

## Detail bez čtvrtého požadavku

Po otevření detailu Brna (`-5,4 °C`, zataženo, vlhkost 81 %, vítr 3,8 km/h, změřeno 02.12.26 18:45) v Logcatu **nepřibyl žádný nový požadavek**. `DetailViewModel` se ptá `Repozitare.meteo` a Repository vrátí záznam ze své cache (platnost 10 minut).

Snímky: [seznam](lekce-11-seznam.png), [detail](lekce-11-detail.png).
