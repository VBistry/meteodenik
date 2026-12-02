package cz.utb.meteodenik.data

sealed interface VysledekSite<out T> {
    data class Uspech<out T>(val data: T) : VysledekSite<T>
    data class Selhani(val duvod: DuvodSelhani) : VysledekSite<Nothing>
}

enum class DuvodSelhani {
    BEZ_PRIPOJENI,
    SERVER_NEODPOVIDA,
    PRILIS_MNOHO_DOTAZU, // 429 – překročený limit API
    CHYBA_POZADAVKU,     // 4xx – chyba na naší straně
    CHYBA_SERVERU,       // 5xx – chyba na jejich straně
    NEPLATNA_ODPOVED,
    JINA_CHYBA_SITE
}
