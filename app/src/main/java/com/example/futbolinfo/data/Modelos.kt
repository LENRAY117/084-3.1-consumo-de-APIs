package com.example.futbolinfo.data

// Los nombres de las propiedades coinciden con los campos del JSON (Gson los asigna solo).
data class RespuestaEquipos(val teams: List<Equipo>?)

data class RespuestaLiga(val leagues: List<LigaDetalle>?)

data class LigaDetalle(
    val strBadge: String?,
    val strLogo: String?
)

data class Equipo(
    val idTeam: String,
    val strTeam: String?,
    val strBadge: String?,
    val strStadium: String?,
    val intStadiumCapacity: String?,
    val intFormedYear: String?,
    val strLocation: String?,
    val strDescriptionES: String?,
    val strDescriptionEN: String?
)

// eventsnext.php responde con "events" y eventslast.php con "results"
data class RespuestaProximos(val events: List<Partido>?)
data class RespuestaUltimos(val results: List<Partido>?)

data class Partido(
    val idEvent: String,
    val strEvent: String?,
    val strLeague: String?,
    val dateEvent: String?,
    val intHomeScore: String?,
    val intAwayScore: String?
)
