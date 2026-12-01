package com.example.protocolosinduztekapp.data.remote

import com.example.protocolosinduztekapp.data.model.EquipoDto
import com.example.protocolosinduztekapp.data.model.EquipoRequest
import com.example.protocolosinduztekapp.data.model.LoginRequest
import com.example.protocolosinduztekapp.data.model.ProtocoloDto
import com.example.protocolosinduztekapp.data.model.PruebaDto
import com.example.protocolosinduztekapp.data.model.PruebaRequest
import com.example.protocolosinduztekapp.data.model.UsuarioDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path


interface InduztekApi {


    @POST("api/usuarios/login")
    suspend fun login(@Body body: LoginRequest): Response<UsuarioDto>

    // ---------- Equipos ----------
    @GET("api/equipos")
    suspend fun obtenerEquipos(): Response<List<EquipoDto>>

    @GET("api/equipos/{id}")
    suspend fun obtenerEquipo(@Path("id") id: Long): Response<EquipoDto>

    @GET("api/equipos/{id}/pruebas")
    suspend fun obtenerPruebasDeEquipo(@Path("id") id: Long): Response<List<PruebaDto>>

    @POST("api/equipos")
    suspend fun crearEquipo(@Body body: EquipoRequest): Response<EquipoDto>

    @PUT("api/equipos/{id}")
    suspend fun actualizarEquipo(@Path("id") id: Long, @Body body: EquipoRequest): Response<EquipoDto>

    @DELETE("api/equipos/{id}")
    suspend fun eliminarEquipo(@Path("id") id: Long): Response<Unit>



    @GET("api/pruebas")
    suspend fun obtenerPruebas(): Response<List<PruebaDto>>

    @POST("api/pruebas")
    suspend fun crearPrueba(@Body body: PruebaRequest): Response<PruebaDto>

    @DELETE("api/pruebas/{id}")
    suspend fun eliminarPrueba(@Path("id") id: Long): Response<Unit>

    @PUT("api/pruebas/{id}")
    suspend fun actualizarPrueba(
        @Path("id") id: Long,
        @Body body: PruebaRequest
    ): Response<PruebaDto>

    @GET("api/pruebas/{id}/protocolo")
    suspend fun obtenerProtocolo(@Path("id") id: Long): Response<ProtocoloDto>
}