package com.despacho.palletscanner.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.despacho.palletscanner.data.services.SignalRService
import com.despacho.palletscanner.data.models.TareoResult
import com.despacho.palletscanner.data.models.TareoReporteItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ViewModel del módulo Tareo. Solo envía eventos al escritorio vía SignalR;
 * el escritorio es quien persiste en la base Despachos y genera los reportes.
 */
class TareoViewModel(
    private val signalRService: SignalRService
) : ViewModel() {

    val connectionState: StateFlow<Boolean> = signalRService.connectionState
    val tareoResult: StateFlow<TareoResult?> = signalRService.tareoResult
    val reporteTareo: StateFlow<List<TareoReporteItem>?> = signalRService.reporteTareo

    private val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
    private val fechaFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun registrarEvento(codigo: String, tipoEvento: String, duracionMinutos: Int?) {
        val codigoLimpio = codigo.trim()
        if (codigoLimpio.isEmpty()) return
        viewModelScope.launch {
            signalRService.registrarEventoTareo(
                codigo = codigoLimpio,
                tipoEvento = tipoEvento,
                duracionMinutos = duracionMinutos,
                fechaHora = isoFormat.format(Date())
            )
        }
    }

    /** Solicita el reporte de la fecha indicada (Date → yyyy-MM-dd). */
    fun solicitarReporte(fecha: Date = Date()) {
        viewModelScope.launch {
            signalRService.requestReporteTareo(fechaFormat.format(fecha))
        }
    }

    fun limpiar() {
        signalRService.clearTareoStates()
    }
}
