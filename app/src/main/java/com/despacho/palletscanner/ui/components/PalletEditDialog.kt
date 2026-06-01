package com.despacho.palletscanner.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.despacho.palletscanner.data.models.Pallet
import com.despacho.palletscanner.viewmodels.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PalletEditDialog(
    pallet: Pallet,
    onSave: (Pallet) -> Unit,
    onDismiss: () -> Unit,
    viewModel: MainViewModel,
    isSaving: Boolean = false,
    onCancel: () -> Unit = onDismiss
) {
    // Estados locales para edición
    var variedad by remember { mutableStateOf(pallet.variedad) }
    var calibre by remember { mutableStateOf(pallet.calibre) }
    var embalaje by remember { mutableStateOf(pallet.embalaje) }
    var numeroDeCajas by remember { mutableStateOf(pallet.numeroDeCajas.toString()) }

    // 🔥 Solo segundaVariedad (sin cajasSegundaVariedad)
    var segundaVariedad by remember { mutableStateOf(pallet.segundaVariedad ?: "") }

    // Estados para dropdowns
    var expandedVariedad by remember { mutableStateOf(false) }
    var expandedSegundaVariedad by remember { mutableStateOf(false) }

    // Observar lista de variedades
    val variedadesList by viewModel.variedadesList.collectAsState()

    // Detectar si es pallet bicolor
    val isBicolor = pallet.isBicolor

    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        viewModel.loadVariedadesForDialog()
    }

    // No permitir cerrar el diálogo tocando fuera ni con el botón "atrás":
    // el usuario debe usar los botones (Cancelar / Guardar).
    Dialog(
        onDismissRequest = { },
        properties = DialogProperties(
            dismissOnClickOutside = false,
            dismissOnBackPress = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // CONTENIDO SCROLLEABLE
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Título
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Editar Pallet: ${pallet.numeroPallet}",
                            style = MaterialTheme.typography.headlineSmall
                        )

                        if (isBicolor) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Text(
                                    text = "BICOLOR",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // Variedad principal
                    ExposedDropdownMenuBox(
                        expanded = expandedVariedad,
                        onExpandedChange = { expandedVariedad = !expandedVariedad }
                    ) {
                        OutlinedTextField(
                            value = variedad,
                            onValueChange = { variedad = it },
                            label = { Text(if (isBicolor) "Primera Variedad" else "Variedad") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedVariedad)
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = expandedVariedad,
                            onDismissRequest = { expandedVariedad = false }
                        ) {
                            variedadesList.forEach { variedadOption ->
                                DropdownMenuItem(
                                    text = { Text(variedadOption) },
                                    onClick = {
                                        variedad = variedadOption
                                        expandedVariedad = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = calibre,
                        onValueChange = { calibre = it },
                        label = { Text("Calibre") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = embalaje,
                        onValueChange = { embalaje = it },
                        label = { Text("Embalaje") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 🔥 Un solo campo de cajas (total para ambas variedades en bicolor)
                    OutlinedTextField(
                        value = numeroDeCajas,
                        onValueChange = { numeroDeCajas = it },
                        label = { Text("Número de Cajas") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // SECCIÓN BICOLOR (solo segunda variedad)
                    if (isBicolor) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Información Bicolor",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )

                                // Segunda variedad con dropdown
                                ExposedDropdownMenuBox(
                                    expanded = expandedSegundaVariedad,
                                    onExpandedChange = { expandedSegundaVariedad = !expandedSegundaVariedad }
                                ) {
                                    OutlinedTextField(
                                        value = segundaVariedad,
                                        onValueChange = { segundaVariedad = it },
                                        label = { Text("Segunda Variedad") },
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSegundaVariedad)
                                        },
                                        modifier = Modifier
                                            .menuAnchor()
                                            .fillMaxWidth()
                                    )

                                    ExposedDropdownMenu(
                                        expanded = expandedSegundaVariedad,
                                        onDismissRequest = { expandedSegundaVariedad = false }
                                    ) {
                                        variedadesList.forEach { variedadOption ->
                                            DropdownMenuItem(
                                                text = { Text(variedadOption) },
                                                onClick = {
                                                    segundaVariedad = variedadOption
                                                    expandedSegundaVariedad = false
                                                }
                                            )
                                        }
                                    }
                                }

                                // 🔥 Resumen simplificado
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    )
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "Resumen Bicolor:",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Total Cajas: ${numeroDeCajas.toIntOrNull() ?: 0}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Text(
                                            text = "Variedades: $variedad + ${segundaVariedad.ifEmpty { "?" }}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Información no editable
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Peso Unitario: ${pallet.pesoUnitario} kg")
                            Text("Peso Total: ${pallet.pesoTotal} kg")
                        }
                    }
                }

                // BOTONES FIJOS
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                            enabled = !isSaving
                        ) {
                            Text("Cancelar")
                        }

                        Button(
                            onClick = {
                                // ✅ DETECCIÓN DE CAMBIOS - SIN cajasSegundaVariedad
                                val sinCambiosBasicos = variedad == pallet.variedad &&
                                        calibre == pallet.calibre &&
                                        embalaje == pallet.embalaje &&
                                        numeroDeCajas == pallet.numeroDeCajas.toString()

                                val sinCambiosBicolor = if (isBicolor) {
                                    segundaVariedad == (pallet.segundaVariedad ?: "")
                                } else {
                                    true
                                }

                                val sinCambiosTotal = sinCambiosBasicos && sinCambiosBicolor

                                if (sinCambiosTotal) {
                                    onDismiss()
                                    return@Button
                                }

                                val editedPallet = if (isBicolor) {
                                    pallet.copy(
                                        variedad = variedad,
                                        calibre = calibre,
                                        embalaje = embalaje,
                                        numeroDeCajas = numeroDeCajas.toIntOrNull() ?: pallet.numeroDeCajas,
                                        segundaVariedad = segundaVariedad.takeIf { it.isNotBlank() },
                                        cajasSegundaVariedad = 0  // Se mantiene por compatibilidad, pero ya no se usa
                                    )
                                } else {
                                    pallet.copy(
                                        variedad = variedad,
                                        calibre = calibre,
                                        embalaje = embalaje,
                                        numeroDeCajas = numeroDeCajas.toIntOrNull() ?: pallet.numeroDeCajas,
                                        segundaVariedad = null,
                                        cajasSegundaVariedad = 0
                                    )
                                }
                                onSave(editedPallet)
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !isSaving
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                // Texto dinámico
                                val hayCambiosBasicos = variedad != pallet.variedad ||
                                        calibre != pallet.calibre ||
                                        embalaje != pallet.embalaje ||
                                        numeroDeCajas != pallet.numeroDeCajas.toString()

                                val hayCambiosBicolor = if (isBicolor) {
                                    segundaVariedad != (pallet.segundaVariedad ?: "")
                                } else {
                                    false
                                }

                                Text(if (hayCambiosBasicos || hayCambiosBicolor) "Guardar Cambios" else "Guardar")
                            }
                        }
                    }
                }
            }
        }
    }
}