@file:OptIn(ExperimentalMaterial3Api::class)

package com.despacho.palletscanner.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.despacho.palletscanner.ui.components.InfoBanner

data class RegistroAbocado(
    val linea: String,
    val tipoFruta: String,
    val cantidad: Int
)

@Composable
fun AbocadoScreen(
    onNavigateBack: () -> Unit
) {
    var linea by remember { mutableStateOf("") }
    var tipoFruta by remember { mutableStateOf("") }
    var cantidad by remember { mutableStateOf("") }
    val registros = remember { mutableStateListOf<RegistroAbocado>() }

    val valido = linea.isNotBlank() && tipoFruta.isNotBlank() &&
        (cantidad.toIntOrNull() ?: 0) > 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Abocado por Línea") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Atrás")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            InfoBanner(
                text = "Control de tipo de fruta y cantidad enviada por cada línea. " +
                    "La persistencia en la base Despachos se conectará vía escritorio."
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = linea,
                    onValueChange = { linea = it },
                    label = { Text("Línea") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = cantidad,
                    onValueChange = { cantidad = it },
                    label = { Text("Cantidad") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            OutlinedTextField(
                value = tipoFruta,
                onValueChange = { tipoFruta = it },
                label = { Text("Tipo de fruta / Variedad") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    registros.add(
                        0,
                        RegistroAbocado(linea.trim(), tipoFruta.trim(), cantidad.toInt())
                    )
                    tipoFruta = ""; cantidad = ""
                },
                enabled = valido,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar registro")
            }

            Divider()

            // Totales por línea
            val totalesPorLinea = registros
                .groupBy { it.linea }
                .mapValues { entry -> entry.value.sumOf { it.cantidad } }

            if (totalesPorLinea.isNotEmpty()) {
                Text(
                    text = "Totales por línea",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                totalesPorLinea.forEach { (lin, total) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Línea $lin", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "$total",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Divider()
            }

            Text(
                text = "Registros (${registros.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (registros.isEmpty()) {
                Text(
                    text = "Aún no hay registros.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                registros.forEach { reg ->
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
                                    text = "Línea ${reg.linea}",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = reg.tipoFruta,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "${reg.cantidad}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
