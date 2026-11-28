package com.example.futbolinfo.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// Cada función representa un endpoint de TheSportsDB (API v1).
interface ApiFutbol {
    @GET("search_all_teams.php")
    suspend fun equiposDeLiga(@Query("l") liga: String): RespuestaEquipos

    @GET("lookupleague.php")
    suspend fun detallesLiga(@Query("id") idLiga: String): RespuestaLiga

    @GET("eventsnext.php")
    suspend fun proximosPartidos(@Query("id") idEquipo: String): RespuestaProximos

    @GET("eventslast.php")
    suspend fun ultimosPartidos(@Query("id") idEquipo: String): RespuestaUltimos
}

object ClienteApi {
    // "123" es la clave gratuita pública de TheSportsDB
    private const val URL_BASE = "https://www.thesportsdb.com/api/v1/json/123/"

    val api: ApiFutbol by lazy {
        Retrofit.Builder()
            .baseUrl(URL_BASE)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiFutbol::class.java)
    }
}
