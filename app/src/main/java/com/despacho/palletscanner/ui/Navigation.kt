package com.despacho.palletscanner.ui

import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.despacho.palletscanner.ui.screens.*
import com.despacho.palletscanner.ui.components.PalletErrorDialog
import com.despacho.palletscanner.viewmodels.MainViewModel
import com.despacho.palletscanner.viewmodels.TesteadorViewModel
import com.despacho.palletscanner.viewmodels.TareoViewModel
import com.despacho.palletscanner.data.models.ServerConfiguration

import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalContext

@Composable
fun Navigation(
    viewModel: MainViewModel,
    configurationService: com.despacho.palletscanner.data.services.ConfigurationService
) {
    val navController = rememberNavController()
    val serverConfig by configurationService.serverConfiguration.collectAsState(initial = ServerConfiguration())
    val coroutineScope = rememberCoroutineScope()

    // TesteadorViewModel comparte el SignalRService del MainViewModel
    val testeadorViewModel = remember {
        TesteadorViewModel(viewModel.signalRService)
    }

    // TareoViewModel comparte el mismo SignalRService
    val tareoViewModel = remember {
        TareoViewModel(viewModel.signalRService)
    }

    // Determinar pantalla inicial basada en configuracion
    val startDestination = if (serverConfig.isValid()) "module_selector" else "configuration"

    // Reconexión automática al abrir el APK usando la dirección ya guardada,
    // sin necesidad de volver a Configuración y dar "Guardar".
    val isConnected by viewModel.connectionState.collectAsState()
    LaunchedEffect(serverConfig.isValid()) {
        if (serverConfig.isValid() && !isConnected) {
            viewModel.connectToServer(serverConfig)
        }
    }

    // Errores del escritorio visibles en todo el módulo Despacho (escaneo, lista, edición)
    val showErrorDialog by viewModel.showErrorDialog.collectAsState()
    val errorDialogMessage by viewModel.errorDialogMessage.collectAsState()

    if (showErrorDialog && errorDialogMessage != null) {
        PalletErrorDialog(
            message = errorDialogMessage!!,
            onDismiss = { viewModel.dismissErrorDialog() }
        )
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("configuration") {
            ConfigurationScreen(
                onNavigateBack = { navController.popBackStack() },
                onSaveConfiguration = { config ->
                    coroutineScope.launch {
                        configurationService.saveServerConfiguration(config)
                        viewModel.connectToServer(config)
                    }
                    navController.navigate("module_selector") {
                        popUpTo("configuration") { inclusive = true }
                    }
                },
                currentConfig = serverConfig
            )
        }

        composable("module_selector") {
            ModuleSelectorScreen(
                onModuleSelected = { route ->
                    navController.navigate(route)
                },
                onNavigateToConfiguration = {
                    navController.navigate("configuration")
                },
                onReconnect = {
                    viewModel.forceReconnect()
                },
                connectionState = viewModel.connectionState.collectAsState().value
            )
        }

        composable("main") {
            MainScreen(
                viewModel = viewModel,
                onNavigateToPalletList = {
                    navController.navigate("pallet_list")
                },
                onNavigateToConfiguration = {
                    navController.navigate("configuration")
                }
            )
        }

        composable("pallet_list") {
            PalletListScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("testeador") {
            TesteadorScreen(
                viewModel = testeadorViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("tareo") {
            TareoScreen(
                viewModel = tareoViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable("recepcion") {
            RecepcionScreen(onNavigateBack = { navController.popBackStack() })
        }

        composable("abocado") {
            AbocadoScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}