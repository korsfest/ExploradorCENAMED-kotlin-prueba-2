package com.example.explorador.view

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.explorador.R
import com.example.explorador.model.Proyecto
import com.example.explorador.ui.theme.*
import com.example.explorador.viewmodel.ExploradorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProyectosScreen(
    viewModel: ExploradorViewModel,
    lineaFiltro: String? = null,
    onVolver: () -> Unit,
    onVerProyecto: (String) -> Unit
) {
    val context = LocalContext.current
    val todos by viewModel.proyectos.collectAsState()
    val seguidosIds by viewModel.proyectosSeguidosIds.collectAsState()

    val proyectos = if (!lineaFiltro.isNullOrBlank() && lineaFiltro != "Búsqueda") {
        todos.filter { it.lineaNombre.equals(lineaFiltro, ignoreCase = true) }
    } else {
        todos
    }

    var mostrarDialogo by remember { mutableStateOf(false) }
    var proyectoEnEdicion by remember { mutableStateOf<Proyecto?>(null) }
    var proyectoPendienteNotificacion by remember { mutableStateOf<Proyecto?>(null) }
    var titulo by remember { mutableStateOf("") }
    var subtitulo by remember { mutableStateOf("") }
    var anio by remember { mutableStateOf("2026") }
    var estado by remember { mutableStateOf("En ejecución") }
    var investigador by remember { mutableStateOf("") }
    var fotoEvidencia by remember { mutableStateOf<Bitmap?>(null) }

    val permisoNotificacionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        val pendiente = proyectoPendienteNotificacion
        if (concedido && pendiente != null) {
            mostrarNotificacionSeguimiento(context, pendiente)
        }
        proyectoPendienteNotificacion = null
    }

    val camaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            fotoEvidencia = bitmap
        }
    }

    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            camaraLauncher.launch()
        } else {
            Toast.makeText(context, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Proyectos CENAMAD", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("${proyectos.size} registrados · ${seguidosIds.size} seguidos", fontSize = 12.sp, color = GrisTexto)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Blanco)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    proyectoEnEdicion = null
                    titulo = ""
                    subtitulo = ""
                    anio = "2026"
                    estado = "En ejecución"
                    investigador = ""
                    fotoEvidencia = null
                    mostrarDialogo = true
                },
                containerColor = AzulPrimario,
                contentColor = Blanco
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nuevo Proyecto")
            }
        },
        containerColor = FondoApp
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(proyectos) { proyecto ->
                val esSeguido = seguidosIds.contains(proyecto.id)
                val esEnEjecucion = proyecto.estado.equals("En ejecución", ignoreCase = true)

                val esConstruccion = proyecto.lineaNombre.contains("Construcción", ignoreCase = true)
                val esBioproductos = proyecto.lineaNombre.contains("Bioproductos", ignoreCase = true)
                val esGestion = proyecto.lineaNombre.contains("Gestión", ignoreCase = true)

                val colorPrincipal = when {
                    esConstruccion -> RosaLinea
                    esBioproductos -> VerdeLinea
                    esGestion -> NaranjaLinea
                    else -> CelesteLinea
                }

                val colorFondoLigero = when {
                    esConstruccion -> RosaLineaFondo
                    esBioproductos -> VerdeLineaFondo
                    esGestion -> NaranjaLineaFondo
                    else -> CelesteLineaFondo
                }

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth().clickable { onVerProyecto(proyecto.titulo) },
                    colors = CardDefaults.elevatedCardColors(containerColor = Blanco),
                    elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier.size(46.dp).background(colorFondoLigero, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Build, contentDescription = null, tint = colorPrincipal)
                            }
                            Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
                                // Píldora de estado visual consistente (Verde = En ejecución, Azul = Finalizado)
                                Surface(
                                    color = if (esEnEjecucion) VerdeEstadoFondo else AzulEstadoFondo,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (esEnEjecucion) Icons.Default.PlayCircle else Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = if (esEnEjecucion) VerdeEstadoTexto else AzulEstadoTexto,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "${proyecto.anio} · ${proyecto.estado}".uppercase(),
                                            fontSize = 10.sp,
                                            color = if (esEnEjecucion) VerdeEstadoTexto else AzulEstadoTexto,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(proyecto.titulo, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextoOscuro)
                                if (proyecto.investigadorNombre.isNotBlank()) {
                                    Text(proyecto.investigadorNombre, fontSize = 12.sp, color = GrisTexto, modifier = Modifier.padding(top = 2.dp))
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = BordeSutil)

                        // Barra de acciones: Seguir (Room + Notificación) | Editar | Eliminar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    viewModel.alternarSeguimientoProyecto(proyecto) { siguiendoAhora ->
                                        if (siguiendoAhora) {
                                            Toast.makeText(
                                                context,
                                                "Siguiendo: ${proyecto.titulo}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                ContextCompat.checkSelfPermission(
                                                    context,
                                                    Manifest.permission.POST_NOTIFICATIONS
                                                ) != PackageManager.PERMISSION_GRANTED
                                            ) {
                                                proyectoPendienteNotificacion = proyecto
                                                permisoNotificacionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else {
                                                mostrarNotificacionSeguimiento(context, proyecto)
                                            }
                                        } else {
                                            Toast.makeText(
                                                context,
                                                "Seguimiento desactivado",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = if (esSeguido) DoradoSeguidoFondo else AzulFondoClaro,
                                    contentColor = if (esSeguido) TextoOscuro else AzulPrimario
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (esSeguido) Icons.Default.NotificationsActive else Icons.Outlined.NotificationsNone,
                                    contentDescription = "Seguir proyecto",
                                    tint = if (esSeguido) DoradoSeguido else AzulPrimario,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (esSeguido) "Siguiendo" else "Seguir proyecto",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Row {
                                IconButton(onClick = {
                                    proyectoEnEdicion = proyecto
                                    titulo = proyecto.titulo
                                    subtitulo = proyecto.subtitulo
                                    anio = proyecto.anio
                                    estado = proyecto.estado
                                    investigador = proyecto.investigadorNombre
                                    fotoEvidencia = null
                                    mostrarDialogo = true
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = AzulPrimario)
                                }
                                IconButton(onClick = {
                                    viewModel.eliminarProyecto(proyecto.id)
                                    Toast.makeText(context, "Proyecto eliminado", Toast.LENGTH_SHORT).show()
                                }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = RojoError)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (mostrarDialogo) {
            val esEdicion = proyectoEnEdicion != null
            AlertDialog(
                onDismissRequest = {
                    fotoEvidencia = null
                    proyectoEnEdicion = null
                    mostrarDialogo = false
                },
                title = { Text(if (esEdicion) "Editar Proyecto CENAMAD" else "Registrar Proyecto en CENAMAD") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = titulo, onValueChange = { titulo = it }, label = { Text("Título del proyecto") })
                        OutlinedTextField(value = subtitulo, onValueChange = { subtitulo = it }, label = { Text("Subtítulo / Descripción") })
                        OutlinedTextField(value = anio, onValueChange = { anio = it }, label = { Text("Año") })
                        if (esEdicion) {
                            OutlinedTextField(value = estado, onValueChange = { estado = it }, label = { Text("Estado (En ejecución / Finalizado)") })
                        }
                        OutlinedTextField(value = investigador, onValueChange = { investigador = it }, label = { Text("Investigador responsable") })

                        OutlinedButton(
                            onClick = {
                                val tienePermiso = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED

                                if (tienePermiso) {
                                    camaraLauncher.launch()
                                } else {
                                    permisoCamaraLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = "Cámara")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (fotoEvidencia == null) "Capturar Evidencia (Cámara)" else "Volver a tomar foto")
                        }

                        fotoEvidencia?.let { bitmap ->
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Evidencia capturada",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(10.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (titulo.isNotBlank() && investigador.isNotBlank()) {
                            val detalleConFoto = if (fotoEvidencia != null) "$subtitulo (Con evidencia fotográfica)" else subtitulo
                            val editando = proyectoEnEdicion
                            if (editando != null) {
                                viewModel.actualizarProyecto(editando.id, titulo, detalleConFoto, anio, estado, investigador)
                                Toast.makeText(context, "Proyecto actualizado", Toast.LENGTH_SHORT).show()
                            } else {
                                viewModel.crearProyecto(titulo, detalleConFoto, anio, "En ejecución", investigador)
                                Toast.makeText(context, "Proyecto guardado en CENAMAD", Toast.LENGTH_SHORT).show()
                            }
                            titulo = ""; subtitulo = ""; investigador = ""; fotoEvidencia = null; proyectoEnEdicion = null
                            mostrarDialogo = false
                        }
                    }) { Text(if (esEdicion) "Actualizar" else "Guardar") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        fotoEvidencia = null
                        proyectoEnEdicion = null
                        mostrarDialogo = false
                    }) { Text("Cancelar") }
                }
            )
        }
    }
}

private fun mostrarNotificacionSeguimiento(context: Context, proyecto: Proyecto) {
    val channelId = "cenamad_seguimiento_channel"
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            "Seguimiento de Proyectos CENAMAD",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Alertas sobre proyectos seguidos en CENAMAD"
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    val builder = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(R.mipmap.ic_launcher)
        .setContentTitle("CENAMAD · Seguimiento activo")
        .setContentText("Siguiendo proyecto: ${proyecto.titulo}. Te avisaremos ante actualizaciones.")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)

    try {
        NotificationManagerCompat.from(context).notify(proyecto.id, builder.build())
    } catch (_: SecurityException) {
    }
}