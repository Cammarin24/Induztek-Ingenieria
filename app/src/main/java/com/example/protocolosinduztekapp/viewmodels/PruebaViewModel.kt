package com.example.protocolosinduztekapp.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.protocolosinduztekapp.data.model.toEntity
import com.example.protocolosinduztekapp.repository.InduztekRepository
import com.example.protocolosinduztekapp.repository.data.AppDatabase
import com.example.protocolosinduztekapp.repository.models.EquipoEntity
import com.example.protocolosinduztekapp.repository.models.PruebaEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

data class FormularioUiState(
    val editandoId: Long? = null,
    val equipoId: Long? = null,
    val equipoTexto: String = "",
    val medicion: String = "",
    val fotoUri: String? = null,
    val latitud: Double? = null,
    val longitud: Double? = null,
    val cargandoUbicacion: Boolean = false,
    val errorUbicacion: String? = null,
    val errorEquipo: String? = null,
    val errorMedicion: String? = null,
    val guardando: Boolean = false,
    val errorGuardado: String? = null,
    val guardado: Boolean = false
)

data class ProtocoloUiState(
    val prueba: PruebaEntity? = null,
    val equipo: EquipoEntity? = null,
    val anterior: PruebaEntity? = null,
    val comparacion: Comparacion? = null,
    val numero: String = "",
    val resultado: String = "",
    val cargando: Boolean = true
)

class PruebaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.obtenerBaseDatos(application)
    private val repository = InduztekRepository(db)

    val listaPruebas: StateFlow<List<PruebaEntity>> = repository.pruebas
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val equipos: StateFlow<List<EquipoEntity>> = repository.equipos
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    fun mensajeMostrado() {
        _mensaje.value = null
    }

    private val _sincronizando = MutableStateFlow(false)
    val sincronizando: StateFlow<Boolean> = _sincronizando.asStateFlow()

    fun sincronizar() {
        if (_sincronizando.value) return
        viewModelScope.launch {
            _sincronizando.value = true
            repository.sincronizar()
                .onFailure { error -> _mensaje.value = error.message }
            _sincronizando.value = false
        }
    }

    private val _formulario = MutableStateFlow(FormularioUiState())
    val formulario: StateFlow<FormularioUiState> = _formulario.asStateFlow()

    fun onEquipoSeleccionado(equipo: EquipoEntity) {
        _formulario.update {
            it.copy(
                equipoId = equipo.id,
                equipoTexto = "${equipo.codigo} · ${equipo.tipo}",
                errorEquipo = null
            )
        }
    }

    fun preseleccionarEquipo(equipoId: Long) {
        if (_formulario.value.equipoId != null) return
        equipos.value.firstOrNull { it.id == equipoId }?.let { onEquipoSeleccionado(it) }
    }

    fun onMedicionChange(valor: String) {
        _formulario.update { it.copy(medicion = valor, errorMedicion = Validaciones.validarMedicion(valor)) }
    }

    fun onFotoTomada(uri: String) {
        _formulario.update { it.copy(fotoUri = uri) }
    }

    // Ubicación
    fun onUbicacionCargando() {
        _formulario.update { it.copy(cargandoUbicacion = true, errorUbicacion = null) }
    }

    fun onUbicacionObtenida(latitud: Double, longitud: Double) {
        _formulario.update {
            it.copy(latitud = latitud, longitud = longitud, cargandoUbicacion = false, errorUbicacion = null)
        }
    }

    fun onUbicacionError(mensaje: String) {
        _formulario.update { it.copy(cargandoUbicacion = false, errorUbicacion = mensaje) }
    }

    fun cargarPruebaParaEditar(pruebaId: Long) {
        viewModelScope.launch {
            val prueba = repository.obtenerPrueba(pruebaId) ?: return@launch
            val equipo = equipos.value.firstOrNull { it.id == prueba.equipoId }
                ?: repository.obtenerEquipo(prueba.equipoId)

            _formulario.value = FormularioUiState(
                editandoId = prueba.id,
                equipoId = prueba.equipoId,
                equipoTexto = equipo?.let { "${it.codigo} · ${it.tipo}" }
                    ?: "${prueba.codigoEquipo} · ${prueba.tipoEquipo}",
                medicion = prueba.valorMedicion,
                fotoUri = prueba.fotoUri,
                latitud = prueba.latitud,
                longitud = prueba.longitud
            )
        }
    }

    fun guardarFormulario() {
        val estado = _formulario.value
        if (estado.guardando) return

        if (estado.editandoId != null) {
            guardarEdicionPrueba(estado, estado.editandoId)
            return
        }

        val errorEquipo = Validaciones.validarEquipo(estado.equipoId)
        val errorMedicion = Validaciones.validarMedicion(estado.medicion)

        if (errorEquipo != null || errorMedicion != null) {
            _formulario.update { it.copy(errorEquipo = errorEquipo, errorMedicion = errorMedicion) }
            return
        }

        val equipo = equipos.value.firstOrNull { it.id == estado.equipoId }
        if (equipo == null) {
            _formulario.update { it.copy(errorEquipo = "El equipo seleccionado ya no existe") }
            return
        }

        _formulario.update { it.copy(guardando = true, errorGuardado = null) }
        viewModelScope.launch {
            repository.guardarPrueba(
                PruebaEntity(
                    equipoId = equipo.id,
                    codigoEquipo = equipo.codigo,
                    tipoEquipo = equipo.tipo,
                    valorMedicion = estado.medicion.trim(),
                    fecha = "", // la fecha la pone el backend
                    fotoUri = estado.fotoUri,
                    latitud = estado.latitud,
                    longitud = estado.longitud
                )
            )
                .onSuccess { _formulario.update { it.copy(guardando = false, guardado = true) } }
                .onFailure { error ->
                    _formulario.update { it.copy(guardando = false, errorGuardado = error.message) }
                }
        }
    }

    private fun guardarEdicionPrueba(estado: FormularioUiState, pruebaId: Long) {
        val errorMedicion = Validaciones.validarMedicion(estado.medicion)
        if (errorMedicion != null) {
            _formulario.update { it.copy(errorMedicion = errorMedicion) }
            return
        }

        _formulario.update { it.copy(guardando = true, errorGuardado = null) }
        viewModelScope.launch {
            val actual = repository.obtenerPrueba(pruebaId)
            val pruebaEditada = PruebaEntity(
                id = pruebaId,
                equipoId = actual?.equipoId ?: (estado.equipoId ?: 0L),
                codigoEquipo = actual?.codigoEquipo ?: estado.equipoTexto.substringBefore(" · "),
                tipoEquipo = actual?.tipoEquipo ?: estado.equipoTexto.substringAfter(" · ", ""),
                valorMedicion = estado.medicion.trim(),
                fecha = actual?.fecha.orEmpty(),
                fotoUri = estado.fotoUri,
                latitud = estado.latitud,
                longitud = estado.longitud
            )

            repository.actualizarPrueba(pruebaEditada)
                .onSuccess { _formulario.update { it.copy(guardando = false, guardado = true) } }
                .onFailure { error ->
                    _formulario.update { it.copy(guardando = false, errorGuardado = error.message) }
                }
        }
    }

    fun limpiarFormulario() {
        _formulario.value = FormularioUiState()
    }

    private val _protocolo = MutableStateFlow(ProtocoloUiState())
    val protocolo: StateFlow<ProtocoloUiState> = _protocolo.asStateFlow()

    fun cargarProtocolo(pruebaId: Long) {
        viewModelScope.launch {
            _protocolo.value = ProtocoloUiState(cargando = true)

            repository.obtenerProtocolo(pruebaId)
                .onSuccess { dto ->
                    val prueba = dto.prueba.toEntity()
                    val anterior = dto.anterior?.toEntity()
                    _protocolo.value = ProtocoloUiState(
                        prueba = prueba,
                        equipo = dto.equipo?.toEntity(),
                        anterior = anterior,
                        comparacion = anterior?.let { compararMediciones(prueba.valorMedicion, it.valorMedicion) },
                        numero = dto.numero,
                        resultado = dto.resultado,
                        cargando = false
                    )
                }
                .onFailure { cargarProtocoloLocal(pruebaId) }
        }
    }

    private suspend fun cargarProtocoloLocal(pruebaId: Long) {
        val prueba = repository.obtenerPrueba(pruebaId)
        if (prueba == null) {
            _protocolo.value = ProtocoloUiState(cargando = false)
            return
        }

        val equipo = repository.obtenerEquipo(prueba.equipoId)
        val historial = repository.pruebasDeEquipo(prueba.equipoId).first()
        val posicion = historial.indexOfFirst { it.id == prueba.id }
        val anterior = if (posicion >= 0) historial.getOrNull(posicion + 1) else null
        val comparacion = anterior?.let { compararMediciones(prueba.valorMedicion, it.valorMedicion) }

        _protocolo.value = ProtocoloUiState(
            prueba = prueba,
            equipo = equipo,
            anterior = anterior,
            comparacion = comparacion,
            numero = String.format(Locale.US, "PR-%04d", prueba.id),
            resultado = if (comparacion?.requiereRevision == true) "REVISAR" else "CONFORME",
            cargando = false
        )
    }

    fun eliminarPrueba(prueba: PruebaEntity) {
        viewModelScope.launch {
            repository.eliminarPrueba(prueba)
                .onSuccess { _mensaje.value = "Protocolo eliminado" }
                .onFailure { error -> _mensaje.value = error.message }
        }
    }
}