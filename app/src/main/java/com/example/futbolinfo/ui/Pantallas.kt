package com.example.futbolinfo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.futbolinfo.data.Equipo
import com.example.futbolinfo.data.Partido

@Composable
fun AppFutbol(vm: FutbolViewModel = viewModel()) {
    Scaffold { margen ->
        Box(Modifier.padding(margen).fillMaxSize()) {
            val equipo = vm.seleccionado
            if (equipo == null) ListaEquipos(vm) else DetalleEquipo(vm, equipo)
        }
    }
}

@Composable
private fun ListaEquipos(vm: FutbolViewModel) {
    Column {
        Text("FútbolInfo", style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(LIGAS) { (nombre, clave) ->
                FilterChip(
                    selected = vm.liga == clave,
                    onClick = { vm.cargarEquipos(clave) },
                    label = { Text(nombre) }
                )
            }
        }
        Contenido(vm.equipos, reintentar = { vm.cargarEquipos(vm.liga) }) { lista ->
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(lista, key = { it.idTeam }) { equipo ->
                    Card(Modifier.fillMaxWidth().clickable { vm.abrirEquipo(equipo) }) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(equipo.strBadge, "Escudo", Modifier.size(56.dp))
                            Spacer(Modifier.width(16.dp))
                            Text(equipo.strTeam.orEmpty(), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetalleEquipo(vm: FutbolViewModel, equipo: Equipo) {
    BackHandler { vm.regresar() }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = { vm.regresar() }) { Text("← Regresar") }
        AsyncImage(equipo.strBadge, "Escudo",
            Modifier.size(140.dp).align(Alignment.CenterHorizontally))
        Text(equipo.strTeam.orEmpty(), style = MaterialTheme.typography.headlineMedium)
        Text("Fundado: ${equipo.intFormedYear ?: "Sin dato"}")
        Text("Estadio: ${equipo.strStadium ?: "Sin dato"}")
        Text("Capacidad: ${equipo.intStadiumCapacity ?: "Sin dato"}")
        Text("Ubicación: ${equipo.strLocation ?: "Sin dato"}")

        Box(Modifier.fillMaxWidth().heightIn(min = 120.dp)) {
            Contenido(vm.partidos, reintentar = { vm.cargarPartidos(equipo.idTeam) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TarjetaPartido("Último partido en casa", it.ultimo)
                    TarjetaPartido("Próximo partido en casa", it.proximo)
                }
            }
        }

        val descripcion = equipo.strDescriptionES?.takeIf { it.isNotBlank() }
            ?: equipo.strDescriptionEN.orEmpty()
        Text(descripcion)
    }
}

@Composable
private fun TarjetaPartido(titulo: String, partido: Partido?) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleSmall)
            if (partido == null) {
                Text("Sin información disponible")
            } else {
                Text(partido.strEvent.orEmpty())
                Text("${partido.dateEvent.orEmpty()} · ${partido.strLeague.orEmpty()}")
                if (partido.intHomeScore != null && partido.intAwayScore != null) {
                    Text("Marcador: ${partido.intHomeScore} - ${partido.intAwayScore}")
                }
            }
        }
    }
}

// Muestra carga, error o datos según el estado de la consulta
@Composable
private fun <T> Contenido(estado: Estado<T>, reintentar: () -> Unit, exito: @Composable (T) -> Unit) {
    when (estado) {
        is Estado.Exito -> exito(estado.datos)
        Estado.Cargando -> Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) {
            CircularProgressIndicator()
        }
        is Estado.Error -> Column(
            Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(estado.mensaje)
            Button(onClick = reintentar) { Text("Reintentar") }
        }
    }
}
