package com.example.explorador.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.explorador.model.LineaInvestigacion
import com.example.explorador.model.Proyecto
import com.example.explorador.ui.theme.*
import com.example.explorador.viewmodel.ExploradorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExplorarScreen(
    viewModel: ExploradorViewModel,
    nombreUsuario: String,
    onLineaClick: (LineaInvestigacion) -> Unit,
    onVerTodosProyectos: () -> Unit = {},
    onVerTodosInvestigadores: () -> Unit = {},
    onVerTodasPublicaciones: () -> Unit = {},
    onProyectoDestacadoClick: (String) -> Unit = {}
) {
    val lineas by viewModel.lineas.collectAsState()
    val proyectos by viewModel.proyectos.collectAsState()
    val investigadores by viewModel.investigadores.collectAsState()
    val publicaciones by viewModel.publicaciones.collectAsState()
    val seguidosIds by viewModel.proyectosSeguidosIds.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    val error by viewModel.mensajeError.collectAsState()

    val proyectosActivosCount = proyectos.count { it.estado.equals("En ejecución", ignoreCase = true) }
    val destacados = remember(proyectos) {
        proyectos.filter { it.estado.equals("En ejecución", ignoreCase = true) }.take(5)
    }

    val bannerGradient = Brush.linearGradient(
        colors = listOf(AzulPrimario, MoradoBanner, RosaBanner)
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Encabezado
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("CENAMAD Explorador", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
                    if (nombreUsuario.isNotEmpty()) {
                        Text(
                            "¡Bienvenido, $nombreUsuario!",
                            fontSize = 14.sp,
                            color = AzulPrimario,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Text("Panel de investigación e innovación", fontSize = 13.sp, color = GrisTexto, modifier = Modifier.padding(top = 2.dp))
                }
                if (seguidosIds.isNotEmpty()) {
                    Surface(
                        color = DoradoSeguidoFondo,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, DoradoSeguido.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = DoradoSeguido, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${seguidosIds.size} seguidos", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
                        }
                    }
                }
            }
        }

        // Banner Hero
        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
            ) {
                Box(modifier = Modifier.background(bannerGradient)) {
                    Column(modifier = Modifier.padding(22.dp)) {
                        Text("CIENCIA, TECNOLOGÍA Y MADERA", color = AzulFondoClaro, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(
                            "Conocimiento que construye futuro.",
                            color = Blanco,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 6.dp),
                            lineHeight = 28.sp
                        )
                        Text("Monitorea proyectos activos, investigadores y publicaciones en tiempo real.", color = MoradoFondoClaro, fontSize = 13.sp)
                    }
                }
            }
        }

        // 1. Dashboard de Indicadores Interactivos
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Indicadores en tiempo real", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardKpiCard(
                        modifier = Modifier.weight(1f),
                        valor = proyectosActivosCount.toString(),
                        etiqueta = "Proyectos Activos",
                        icono = Icons.Default.RocketLaunch,
                        colorIcono = VerdeEstadoTexto,
                        fondoIcono = VerdeEstadoFondo,
                        onClick = onVerTodosProyectos
                    )
                    DashboardKpiCard(
                        modifier = Modifier.weight(1f),
                        valor = investigadores.size.toString(),
                        etiqueta = "Investigadores",
                        icono = Icons.Default.Groups,
                        colorIcono = AzulPrimario,
                        fondoIcono = AzulFondoClaro,
                        onClick = onVerTodosInvestigadores
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DashboardKpiCard(
                        modifier = Modifier.weight(1f),
                        valor = publicaciones.size.toString(),
                        etiqueta = "Publicaciones",
                        icono = Icons.AutoMirrored.Filled.Article,
                        colorIcono = MoradoBanner,
                        fondoIcono = MoradoFondoClaro,
                        onClick = onVerTodasPublicaciones
                    )
                    DashboardKpiCard(
                        modifier = Modifier.weight(1f),
                        valor = lineas.size.toString(),
                        etiqueta = "Líneas CENAMAD",
                        icono = Icons.Default.Forest,
                        colorIcono = NaranjaLinea,
                        fondoIcono = NaranjaLineaFondo,
                        onClick = { lineas.firstOrNull()?.let { onLineaClick(it) } }
                    )
                }
            }
        }

        // 2. Carrusel Horizontal de Contenidos Destacados
        if (destacados.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Destacados CENAMAD", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
                        Text(
                            "Ver todos",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AzulPrimario,
                            modifier = Modifier.clickable { onVerTodosProyectos() }
                        )
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(destacados) { proyecto ->
                            DestacadoProyectoCard(
                                proyecto = proyecto,
                                esSeguido = seguidosIds.contains(proyecto.id),
                                onClick = { onProyectoDestacadoClick(proyecto.titulo) }
                            )
                        }
                    }
                }
            }
        }

        // 3. Líneas de Investigación
        item {
            Text("Líneas de investigación", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextoOscuro, modifier = Modifier.padding(top = 4.dp))
        }

        if (cargando && lineas.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AzulPrimario)
                }
            }
        } else if (error != null && lineas.isEmpty()) {
            item {
                Text(text = error ?: "Error al conectar con el servidor", color = RojoError, fontSize = 14.sp)
            }
        } else {
            items(lineas.size) { index ->
                val linea = lineas[index]
                LineaInvestigacionCard(
                    titulo = linea.titulo,
                    detalle = linea.detalle.ifEmpty { "Línea CENAMAD" },
                    icono = when (index % 4) {
                        0 -> Icons.Default.Build
                        1 -> Icons.Default.Science
                        2 -> Icons.Default.Forest
                        else -> Icons.Default.Factory
                    },
                    colorIcono = when (index % 4) {
                        0 -> RosaLinea
                        1 -> VerdeLinea
                        2 -> NaranjaLinea
                        else -> CelesteLinea
                    },
                    fondoIcono = when (index % 4) {
                        0 -> RosaLineaFondo
                        1 -> VerdeLineaFondo
                        2 -> NaranjaLineaFondo
                        else -> CelesteLineaFondo
                    },
                    onClick = { onLineaClick(linea) }
                )
            }
        }
    }
}

@Composable
fun DashboardKpiCard(
    modifier: Modifier = Modifier,
    valor: String,
    etiqueta: String,
    icono: ImageVector,
    colorIcono: Color,
    fondoIcono: Color,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = modifier.clickable { onClick() },
        colors = CardDefaults.elevatedCardColors(containerColor = Blanco),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(fondoIcono, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, tint = colorIcono, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.padding(start = 10.dp)) {
                Text(valor, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = TextoOscuro)
                Text(etiqueta, fontSize = 11.sp, color = GrisTexto, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun DestacadoProyectoCard(
    proyecto: Proyecto,
    esSeguido: Boolean,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .width(245.dp)
            .clickable { onClick() },
        colors = CardDefaults.elevatedCardColors(containerColor = Blanco),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = VerdeEstadoFondo,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "EN EJECUCIÓN · ${proyecto.anio}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeEstadoTexto,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (esSeguido) {
                    Icon(
                        Icons.Default.NotificationsActive,
                        contentDescription = "Siguiendo",
                        tint = DoradoSeguido,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = proyecto.titulo,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextoOscuro,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = proyecto.investigadorNombre.ifBlank { "Equipo CENAMAD" },
                fontSize = 12.sp,
                color = AzulPrimario,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LineaInvestigacionCard(
    titulo: String,
    detalle: String,
    icono: ImageVector,
    colorIcono: Color,
    fondoIcono: Color,
    onClick: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.elevatedCardColors(containerColor = Blanco),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).background(fondoIcono, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, tint = colorIcono)
            }
            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                Text(titulo, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextoOscuro)
                Text(detalle, fontSize = 13.sp, color = GrisTexto, modifier = Modifier.padding(top = 4.dp))
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = GrisClaro)
        }
    }
}