package com.example.futbolinfo.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.futbolinfo.data.ClienteApi
import com.example.futbolinfo.data.Equipo
import com.example.futbolinfo.data.Partido
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface Estado<out T> {
    data object Cargando : Estado<Nothing>
    data class Exito<T>(val datos: T) : Estado<T>
    data class Error(val mensaje: String) : Estado<Nothing>
}

data class Partidos(val ultimo: Partido?, val proximo: Partido?)

// Nombre visible -> nombre que espera la API
val LIGAS = listOf(
    "Liga MX" to "Mexican Primera League",
    "Premier League" to "English Premier League",
    "La Liga" to "Spanish La Liga",
    "Serie A" to "Italian Serie A",
    "Bundesliga" to "German Bundesliga"
)

class FutbolViewModel : ViewModel() {
    var liga by mutableStateOf(LIGAS.first().second)
        private set
    var equipos by mutableStateOf<Estado<List<Equipo>>>(Estado.Cargando)
        private set
    var seleccionado by mutableStateOf<Equipo?>(null)
        private set
    var partidos by mutableStateOf<Estado<Partidos>>(Estado.Cargando)
        private set

    private var tareaEquipos: Job? = null
    private var tareaPartidos: Job? = null

    init { cargarEquipos(liga) }

    fun cargarEquipos(nuevaLiga: String) {
        liga = nuevaLiga
        tareaEquipos?.cancel() // evita que una respuesta vieja reemplace a la nueva
        equipos = Estado.Cargando
        tareaEquipos = viewModelScope.launch {
            equipos = try {
                val lista = ClienteApi.api.equiposDeLiga(nuevaLiga).teams.orEmpty()
                if (lista.isEmpty()) Estado.Error("No se encontraron equipos")
                else Estado.Exito(lista)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Estado.Error(mensajeDe(e))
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
                Estado.Error(mensajeDe(e))
            }
        }
    }

    fun regresar() { seleccionado = null }

    private fun mensajeDe(e: Exception) = when {
        e is IOException -> "Sin conexión a internet"
        e is HttpException && e.code() == 429 -> "Demasiadas consultas, espera un minuto"
        e is HttpException -> "Error del servidor (${e.code()})"
        else -> "No se pudo leer la respuesta"
    }
}
