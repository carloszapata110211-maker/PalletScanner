package com.despacho.palletscanner.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Definición de un módulo del sistema. Agregar un módulo nuevo es tan simple como
 * añadir una entrada a [AppModules.all] y registrar su ruta en Navigation.kt.
 */
data class AppModule(
    val route: String,
    val title: String,
    val description: String,
    val group: String,
    val icon: ImageVector,
    val enabled: Boolean = true
)

/**
 * Registro central de módulos. El selector de inicio se construye a partir de esta
 * lista, agrupando por [AppModule.group] en el orden en que aparecen aquí.
 */
object AppModules {
    val all: List<AppModule> = listOf(
        AppModule(
            route = "main",
            title = "Despacho",
            description = "Gestión de viajes y escaneo de pallets",
            group = "Despacho",
            icon = Icons.Default.List
        ),
        AppModule(
            route = "testeador",
            title = "Testeador",
            description = "Consulta, verificación y eliminación de pallets",
            group = "Trazabilidad",
            icon = Icons.Default.Search
        ),
        AppModule(
            route = "registrador",
            title = "Registrador",
            description = "Próximamente",
            group = "Trazabilidad",
            icon = Icons.Default.Edit,
            enabled = false
        ),
        AppModule(
            route = "tareo",
            title = "Tareo",
            description = "Control de personal: ingreso, salida y refrigerios",
            group = "Personal",
            icon = Icons.Default.Person
        ),
        AppModule(
            route = "recepcion",
            title = "Recepción",
            description = "Registro de ingreso de fruta",
            group = "Operaciones",
            icon = Icons.Default.Add
        ),
        AppModule(
            route = "abocado",
            title = "Abocado",
            description = "Control de fruta enviada por línea",
            group = "Operaciones",
            icon = Icons.Default.List
        )
    )

    /** Módulos agrupados, preservando el orden de declaración. */
    val grouped: Map<String, List<AppModule>>
        get() = all.groupBy { it.group }
}
