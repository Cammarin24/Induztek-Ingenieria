package com.example.protocolosinduztekapp

import com.example.protocolosinduztekapp.viewmodels.Validaciones
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionesTest {

    @Test
    fun validarCodigo_aceptaFormatoValidoYRechazaInvalidos() {
        assertNull(Validaciones.validarCodigo("TR-001"))
        assertNull(Validaciones.validarCodigo("  AB-123  "))

        assertNotNull(Validaciones.validarCodigo(""))
        assertNotNull(Validaciones.validarCodigo("T-001"))
        assertNotNull(Validaciones.validarCodigo("TR-12"))
        assertNotNull(Validaciones.validarCodigo("tr-001"))
    }

    @Test
    fun validarMedicion_aceptaDecimalConComaOPuntoYRechazaNoPositivos() {
        assertNull(Validaciones.validarMedicion("220"))
        assertNull(Validaciones.validarMedicion("12,5"))
        assertNull(Validaciones.validarMedicion("12.5"))

        assertNotNull(Validaciones.validarMedicion(""))
        assertNotNull(Validaciones.validarMedicion("abc"))
        assertNotNull(Validaciones.validarMedicion("0"))
        assertNotNull(Validaciones.validarMedicion("-5.0"))
    }

    @Test
    fun validarMarcaYInstalacion_respetanLimitesDeLongitud() {
        assertNull(Validaciones.validarMarca("ABB"))
        assertNotNull(Validaciones.validarMarca("A"))
        assertNotNull(Validaciones.validarMarca("M".repeat(31)))

        assertNull(Validaciones.validarInstalacion("Subestacion Norte"))
        assertNotNull(Validaciones.validarInstalacion("ab"))
        assertNotNull(Validaciones.validarInstalacion("   "))
    }
}