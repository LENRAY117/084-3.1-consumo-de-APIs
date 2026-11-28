package com.example.futbolinfo.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.futbolinfo.data.ClienteApi
import com.example.futbolinfo.data.Equipo
import com.example.futbolinfo.data.Partido
import com.example.futbolinfo.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface Estado<out T> {
    data object Cargando : Estado<Nothing>
    data class Exito<T>(val datos: T) : Estado<T>
    data class Error(val mensajeRes: Int, val argumentos: Array<Any> = emptyArray()) : Estado<Nothing>
}

data class Partidos(val ultimo: Partido?, val proximo: Partido?)

data class Liga(
    val nombre: String,
    val clave: String,
    val id: String
)

val LIGAS = listOf(
    Liga("Liga MX", "Mexican Primera League", "4350"),
    Liga("Premier League", "English Premier League", "4328"),
    Liga("La Liga", "Spanish La Liga", "4335"),
    Liga("Serie A", "Italian Serie A", "4332"),
    Liga("Bundesliga", "German Bundesliga", "4331")
)

class FutbolViewModel : ViewModel() {
    var liga by mutableStateOf<String?>(null)
        private set
    var escudosLiga by mutableStateOf<Map<String, String>>(emptyMap())
        private set
    var equipos by mutableStateOf<Estado<List<Equipo>>>(Estado.Cargando)
        private set
    var seleccionado by mutableStateOf<Equipo?>(null)
        private set
    var partidos by mutableStateOf<Estado<Partidos>>(Estado.Cargando)
        private set

    private var tareaEquipos: Job? = null
    private var tareaPartidos: Job? = null

    init {
        cargarEscudosLigas()
    }

    private fun cargarEscudosLigas() {
        viewModelScope.launch {
            val escudos = mutableMapOf<String, String>()
            for (ligaInfo in LIGAS) {
                try {
                    val badge = ClienteApi.api.detallesLiga(ligaInfo.id).leagues
                        ?.firstOrNull()
                        ?.strBadge
                    if (!badge.isNullOrBlank()) escudos[ligaInfo.clave] = badge
                } catch (_: Exception) {
                    // Una liga sin imagen no debe impedir la carga de las demás.
                }
            }
            escudosLiga = escudos
        }
    }

    fun cargarEquipos(nuevaLiga: String) {
        liga = nuevaLiga
        tareaEquipos?.cancel() // evita que una respuesta vieja reemplace a la nueva
        equipos = Estado.Cargando
        tareaEquipos = viewModelScope.launch {
            equipos = try {
                val lista = ClienteApi.api.equiposDeLiga(nuevaLiga).teams.orEmpty()
                if (lista.isEmpty()) Estado.Error(R.string.no_teams_found)
                else Estado.Exito(lista)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensajeDe(e)
            }
        }
    }

    fun abrirEquipo(equipo: Equipo) {
        seleccionado = equipo
        cargarPartidos(equipo.idTeam)
    }

    fun cargarPartidos(idEquipo: String) {
        tareaPartidos?.cancel()
        partidos = Estado.Cargando
        tareaPartidos = viewModelScope.launch {
            partidos = try {
                val ultimo = ClienteApi.api.ultimosPartidos(idEquipo).results?.firstOrNull()
                val proximo = ClienteApi.api.proximosPartidos(idEquipo).events?.firstOrNull()
                Estado.Exito(Partidos(ultimo, proximo))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensajeDe(e)
            }
        }
    }

    fun regresar() { seleccionado = null }

    fun regresarLigas() {
        tareaEquipos?.cancel()
        liga = null
        equipos = Estado.Cargando
    }

    private fun mensajeDe(e: Exception) = when {
        e is IOException -> Estado.Error(R.string.no_internet)
        e is HttpException && e.code() == 429 -> Estado.Error(R.string.too_many_requests)
        e is HttpException -> Estado.Error(R.string.server_error, arrayOf(e.code()))
        else -> Estado.Error(R.string.read_response_error)
    }
}
