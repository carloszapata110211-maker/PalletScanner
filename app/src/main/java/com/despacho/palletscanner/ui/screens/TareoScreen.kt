@file:OptIn(ExperimentalMaterial3Api::class)

package com.despacho.palletscanner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.despacho.palletscanner.ui.components.InfoBanner
import com.despacho.palletscanner.viewmodels.TareoViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Tipos de evento de tareo. La duración aplica a los refrigerios. */
enum class TipoTareo(val etiqueta: String, val duracionMin: Int? = null) {
    INGRESO("Ingreso"),
    SALIDA("Salida"),
    ALMUERZO("Almuerzo", 45),
    CENA("Cena", 20),
    PERMISO("Permiso")
}

data class EventoTareo(
    val codigo: String,
    val tipo: TipoTareo,
    val hora: String
)

@Composable
fun TareoScreen(
    viewModel: TareoViewModel,
    onNavigateBack: () -> Unit
) {
    var codigo by remember { mutableStateOf("") }
    var tipoSeleccionado by remember { mutableStateOf(TipoTareo.INGRESO) }
    var expanded by remember { mutableStateOf(false) }
    val eventos = remember { mutableStateListOf<EventoTareo>() }
    val horaFormat = remember { SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()) }

    val conectado by viewModel.connectionState.collectAsState()
    val resultado by viewModel.tareoResult.collectAsState()
    val reporte by viewModel.reporteTareo.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(resultado) {
        resultado?.let {
            snackbarHostState.showSnackbar(it.message)
            viewModel.limpiar()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tareo de Personal") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            InfoBanner(
                text = "Registre ingreso, salida y refrigerios del personal. " +
                    "Almuerzo: 45 min · Cena: 20 min. La persistencia y los reportes " +
                    "(faltantes, permisos, avance) se procesan en la app de escritorio."
            )

            OutlinedTextField(
                value = codigo,
                onValueChange = { codigo = it },
                label = { Text("Código / DNI del trabajador") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = tipoSeleccionado.etiqueta +
                        (tipoSeleccionado.duracionMin?.let { " ($it min)" } ?: ""),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de evento") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    TipoTareo.values().forEach { tipo ->
                        DropdownMenuItem(
                            text = {
                                Text(tipo.etiqueta + (tipo.duracionMin?.let { " ($it min)" } ?: ""))
                            },
                            onClick = {
                                tipoSeleccionado = tipo
                                expanded = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    viewModel.registrarEvento(
                        codigo = codigo.trim(),
                        tipoEvento = tipoSeleccionado.name,
                        duracionMinutos = tipoSeleccionado.duracionMin
                    )
                    eventos.add(0, EventoTareo(codigo.trim(), tipoSeleccionado, horaFormat.format(Date())))
                    codigo = ""
                },
                enabled = codigo.isNotBlank() && conectado,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (conectado) "Registrar evento" else "Sin conexión con el servidor")
            }

            Divider()

            OutlinedButton(
                onClick = { viewModel.solicitarReporte() },
                enabled = conectado,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ver reporte de hoy")
            }

            reporte?.let { items ->
                Text(
                    text = "Reporte de hoy (${items.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (items.isEmpty()) {
                    Text(
                        text = "Sin eventos registrados en la base para hoy.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    items.forEach { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = (item.nombre?.takeIf { it.isNotBlank() } ?: item.codigo),
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = item.fechaHora,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                AssistChip(
                                    onClick = {},
                                    label = { Text(item.tipoEvento) }
                                )
                            }
                        }
                    }
                }
                Divider()
            }

            Text(
                text = "Eventos de hoy (${eventos.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (eventos.isEmpty()) {
                Text(
                    text = "Aún no se han registrado eventos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                eventos.forEach { evento ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = evento.codigo,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = evento.hora,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            AssistChip(
                                onClick = {},
                                label = {
                                    Text(
                                        evento.tipo.etiqueta +
                                            (evento.tipo.duracionMin?.let { " $it'" } ?: "")
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
