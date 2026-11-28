package com.example.futbolinfo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.futbolinfo.data.Equipo
import com.example.futbolinfo.data.Partido
import com.example.futbolinfo.R
import java.util.Locale
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun AppFutbol(vm: FutbolViewModel = viewModel()) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { margen ->
        Box(Modifier.padding(margen).fillMaxSize()) {
            val equipo = vm.seleccionado
            when {
                equipo != null -> DetalleEquipo(vm, equipo)
                vm.liga == null -> SeleccionLigas(vm)
                else -> ListaEquipos(vm)
            }
        }
    }
}

@Composable
private fun SeleccionLigas(vm: FutbolViewModel) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Text(
            "FÚTBOLINFO",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            stringResource(R.string.choose_league),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 28.dp)
        )
        Text(
            stringResource(R.string.choose_league_description),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp, bottom = 20.dp)
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(LIGAS, key = { it.clave }) { liga ->
                Card(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.88f)
                        .clickable {
                            vm.cargarEquipos(liga.clave)
                        },
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AsyncImage(
                            model = vm.escudosLiga[liga.clave],
                            contentDescription = stringResource(R.string.team_badge, liga.nombre),
                            modifier = Modifier
                                .size(92.dp)
                                .padding(bottom = 12.dp)
                        )
                        Text(
                            liga.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Text(
                            stringResource(R.string.view_teams),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ListaEquipos(vm: FutbolViewModel) {
    BackHandler { vm.regresarLigas() }
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "F",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Black
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    "FÚTBOLINFO",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    stringResource(R.string.tagline),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        TextButton(
            onClick = { vm.regresarLigas() },
            modifier = Modifier.padding(start = 8.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text("←  ${stringResource(R.string.change_league)}", fontWeight = FontWeight.SemiBold)
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            Contenido(vm.equipos, reintentar = { vm.liga?.let { vm.cargarEquipos(it) } }) { lista ->
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = vm.escudosLiga[vm.liga],
                                contentDescription = stringResource(
                                    R.string.team_badge,
                                    LIGAS.firstOrNull { it.clave == vm.liga }?.nombre.orEmpty()
                                ),
                                modifier = Modifier
                                    .size(44.dp)
                                    .padding(end = 8.dp)
                            )
                            Column(Modifier.weight(1f)) {
                                Text(
                                    LIGAS.firstOrNull { it.clave == vm.liga }?.nombre.orEmpty(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    stringResource(R.string.available_teams),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    "${lista.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                    items(lista, key = { it.idTeam }) { equipo ->
                        TarjetaEquipo(equipo) { vm.abrirEquipo(equipo) }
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
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        TextButton(
            onClick = { vm.regresar() },
            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
        ) {
            Text("←  ${stringResource(R.string.back_to_leagues)}", fontWeight = FontWeight.SemiBold)
        }

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    Modifier
                        .size(132.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = equipo.strBadge,
                        contentDescription = stringResource(R.string.team_badge, equipo.strTeam.orEmpty()),
                        modifier = Modifier.fillMaxSize().padding(12.dp)
                    )
                }
                Text(
                    equipo.strTeam.orEmpty(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    equipo.strLocation ?: stringResource(R.string.team_profile),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.club_data), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DatoEquipo(stringResource(R.string.founded), equipo.intFormedYear, Modifier.weight(1f))
                DatoEquipo(stringResource(R.string.capacity), equipo.intStadiumCapacity, Modifier.weight(1f))
            }
            DatoEquipo(stringResource(R.string.stadium), equipo.strStadium, Modifier.fillMaxWidth())
            DatoEquipo(stringResource(R.string.location), equipo.strLocation, Modifier.fillMaxWidth())
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.matches), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Contenido(vm.partidos, reintentar = { vm.cargarPartidos(equipo.idTeam) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TarjetaPartido(stringResource(R.string.last_home_match), it.ultimo)
                    TarjetaPartido(stringResource(R.string.next_home_match), it.proximo)
                }
            }
        }

        val esEspañol = Locale.getDefault().language.startsWith("es")
        val descripcion = if (esEspañol) {
            equipo.strDescriptionES?.takeIf { it.isNotBlank() }
                ?: equipo.strDescriptionEN.orEmpty()
        } else {
            equipo.strDescriptionEN?.takeIf { it.isNotBlank() }
                ?: equipo.strDescriptionES.orEmpty()
        }
        if (descripcion.isNotBlank()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.about_club), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(descripcion, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun TarjetaPartido(titulo: String, partido: Partido?) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                titulo.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            if (partido == null) {
                Text(stringResource(R.string.no_match_information), color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Text(partido.strEvent.orEmpty(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                val fecha = partido.dateEvent?.let { valor ->
                    try {
                        LocalDate.parse(valor).format(
                            DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT)
                                .withLocale(Locale.getDefault())
                        )
                    } catch (_: Exception) {
                        valor
                    }
                }
                Text(
                    listOfNotNull(fecha, partido.strLeague).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (partido.intHomeScore != null && partido.intAwayScore != null) {
                    Text(
                        "${stringResource(R.string.score)}  ${partido.intHomeScore} - ${partido.intAwayScore}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaEquipo(equipo: Equipo, alSeleccionar: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().clickable(onClick = alSeleccionar),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = equipo.strBadge,
                    contentDescription = stringResource(R.string.team_badge, equipo.strTeam.orEmpty()),
                    modifier = Modifier.fillMaxSize().padding(7.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    equipo.strTeam.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    equipo.strLocation ?: stringResource(R.string.view_profile_matches),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Text(
                "›",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun DatoEquipo(etiqueta: String, valor: String?, modifier: Modifier = Modifier) {
    Card(
        modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                etiqueta,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold
            )
            Text(
                valor?.takeIf { it.isNotBlank() } ?: stringResource(R.string.no_data),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// Muestra carga, error o datos según el estado de la consulta
@Composable
private fun <T> Contenido(estado: Estado<T>, reintentar: () -> Unit, exito: @Composable (T) -> Unit) {
    when (estado) {
        is Estado.Exito -> exito(estado.datos)
        Estado.Cargando -> Box(Modifier.fillMaxWidth().padding(36.dp), Alignment.Center) {
            CircularProgressIndicator()
        }
        is Estado.Error -> Column(
            Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                stringResource(estado.mensajeRes, *estado.argumentos),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Button(onClick = reintentar) { Text(stringResource(R.string.retry)) }
        }
    }
}
