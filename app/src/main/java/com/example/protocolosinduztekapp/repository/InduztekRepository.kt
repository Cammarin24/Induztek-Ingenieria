package com.example.protocolosinduztekapp.repository

import androidx.room.withTransaction
import com.example.protocolosinduztekapp.data.model.EquipoRequest
import com.example.protocolosinduztekapp.data.model.LoginRequest
import com.example.protocolosinduztekapp.data.model.ProtocoloDto
import com.example.protocolosinduztekapp.data.model.PruebaRequest
import com.example.protocolosinduztekapp.data.model.UsuarioDto
import com.example.protocolosinduztekapp.data.model.toEntity
import com.example.protocolosinduztekapp.data.remote.InduztekApi
import com.example.protocolosinduztekapp.data.remote.MENSAJE_SIN_CONEXION
import com.example.protocolosinduztekapp.data.remote.RetrofitInstance
import com.example.protocolosinduztekapp.data.remote.mensajeError
import com.example.protocolosinduztekapp.repository.data.AppDatabase
import com.example.protocolosinduztekapp.repository.models.EquipoEntity
import com.example.protocolosinduztekapp.repository.models.PruebaEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import retrofit2.Response
import java.io.IOException


class InduztekRepository(
    private val db: AppDatabase,
    private val api: InduztekApi = RetrofitInstance.api
) {

    private val equipoDao = db.equipoDao()
    private val pruebaDao = db.pruebaDao()



    val equipos: Flow<List<EquipoEntity>> = equipoDao.obtenerEquipos()

    val pruebas: Flow<List<PruebaEntity>> = pruebaDao.obtenerPruebas()

    fun pruebasDeEquipo(equipoId: Long): Flow<List<PruebaEntity>> =
        pruebaDao.obtenerPruebasPorEquipo(equipoId)

    suspend fun obtenerEquipo(id: Long): EquipoEntity? = equipoDao.obtenerEquipoPorId(id)


    fun observarEquipo(id: Long): Flow<EquipoEntity?> = equipoDao.observarEquipo(id)

    suspend fun obtenerPrueba(id: Long): PruebaEntity? = pruebaDao.obtenerPruebaPorId(id)




    suspend fun sincronizar(): Result<Unit> {
        val equiposRemotos = ejecutar { api.obtenerEquipos() }.getOrElse { return Result.failure(it) }
        val pruebasRemotas = ejecutar { api.obtenerPruebas() }.getOrElse { return Result.failure(it) }


        db.withTransaction {
            pruebaDao.eliminarTodas()
            equipoDao.eliminarTodos()
            equipoDao.insertarEquipos(equiposRemotos.map { it.toEntity() })
            pruebaDao.insertarPruebas(pruebasRemotas.map { it.toEntity() })
        }
        return Result.success(Unit)
    }


    suspend fun guardarEquipo(equipo: EquipoEntity): Result<Long> {
        val body = EquipoRequest(
            codigo = equipo.codigo,
            tipo = equipo.tipo,
            marca = equipo.marca,
            instalacion = equipo.instalacion,
            fotoPlacaUri = equipo.fotoPlacaUri
        )
        val resultado = if (equipo.id == 0L) {
            ejecutar { api.crearEquipo(body) }
        } else {
            ejecutar { api.actualizarEquipo(equipo.id, body) }
        }
        return resultado.map { dto ->
            equipoDao.guardarEquipo(dto.toEntity())
            dto.id
        }
    }


    suspend fun guardarPrueba(prueba: PruebaEntity): Result<Long> {
        val body = PruebaRequest(
            equipoId = prueba.equipoId,
            valorMedicion = prueba.valorMedicion,
            fotoUri = prueba.fotoUri,
            latitud = prueba.latitud,
            longitud = prueba.longitud
        )
        return ejecutar { api.crearPrueba(body) }.map { dto ->
            pruebaDao.insertarPrueba(dto.toEntity())
            dto.id
        }
    }


    suspend fun eliminarPrueba(prueba: PruebaEntity): Result<Unit> {
        return ejecutarSinCuerpo { api.eliminarPrueba(prueba.id) }.map {
            pruebaDao.eliminarPrueba(prueba)
        }
    }


    suspend fun obtenerProtocolo(pruebaId: Long): Result<ProtocoloDto> =
        ejecutar { api.obtenerProtocolo(pruebaId) }


    suspend fun login(username: String, password: String): Result<UsuarioDto> =
        ejecutar { api.login(LoginRequest(username.trim(), password)) }




    private suspend fun <T> ejecutar(llamada: suspend () -> Response<T>): Result<T> {
        return try {
            val respuesta = llamada()
            val cuerpo = respuesta.body()
            if (respuesta.isSuccessful && cuerpo != null) {
                Result.success(cuerpo)
            } else {
                Result.failure(Exception(respuesta.mensajeError()))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(Exception(MENSAJE_SIN_CONEXION))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Error inesperado"))
        }
    }


    private suspend fun ejecutarSinCuerpo(llamada: suspend () -> Response<Unit>): Result<Unit> {
        return try {
            val respuesta = llamada()
            if (respuesta.isSuccessful) Result.success(Unit)
            else Result.failure(Exception(respuesta.mensajeError()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(Exception(MENSAJE_SIN_CONEXION))
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Error inesperado"))
        }
    }

    suspend fun actualizarPrueba(prueba: PruebaEntity): Result<Long> {
        val body = PruebaRequest(
            equipoId = prueba.equipoId,
            valorMedicion = prueba.valorMedicion,
            fotoUri = prueba.fotoUri,
            latitud = prueba.latitud,
            longitud = prueba.longitud
        )
        return ejecutar { api.actualizarPrueba(prueba.id, body) }.map { dto ->
            pruebaDao.insertarPrueba(dto.toEntity())
            dto.id
        }
    }
}