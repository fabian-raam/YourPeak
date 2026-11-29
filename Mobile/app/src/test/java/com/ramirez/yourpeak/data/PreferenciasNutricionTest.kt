package com.ramirez.yourpeak.data

import com.ramirez.yourpeak.data.network.RetrofitClient
import com.ramirez.yourpeak.data.repository.NutricionRepository
import com.ramirez.yourpeak.data.repository.ResultadoNutricion
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Lista de alergias/preferencias e ideas de comida desde la app. */
class PreferenciasNutricionTest {

    private lateinit var servidor: MockWebServer
    private lateinit var repository: NutricionRepository

    @Before
    fun preparar() {
        servidor = MockWebServer().apply { start() }
        repository = NutricionRepository(RetrofitClient.crearApiService(servidor.url("/").toString()), RetrofitClient.gson, "clave-prueba")
    }

    @After
    fun cerrar() = servidor.shutdown()

    private fun json(codigo: Int, cuerpo: String) =
        MockResponse().setResponseCode(codigo).setHeader("Content-Type", "application/json").setBody(cuerpo)

    @Test
    fun agregaUnaAlergia() = runBlocking {
        servidor.enqueue(json(201, """{"idExclusion":4,"nombre":"Maní","tipo":"ALERGIA"}"""))

        val resultado = repository.agregarExclusion(7, "  Maní ", "ALERGIA")

        val peticion = servidor.takeRequest()
        assertEquals("/api/cliente/nutricion/exclusiones", peticion.path)
        assertEquals("""{"nombre":"Maní","tipo":"ALERGIA"}""", peticion.body.readUtf8())
        assertTrue((resultado as ResultadoNutricion.Exito).dato.esAlergia)
    }

    @Test
    fun unDuplicadoMuestraElMensajeDeSpring() = runBlocking {
        servidor.enqueue(json(409, """{"detail":"«Maní» ya está en tu lista.","status":409}"""))

        val resultado = repository.agregarExclusion(7, "maní", "ALERGIA")

        assertEquals("«Maní» ya está en tu lista.", (resultado as ResultadoNutricion.Error).mensaje)
    }

    @Test
    fun pideIdeasParaUnMomento() = runBlocking {
        servidor.enqueue(json(200, """{"fuente":"IA","momento":"CENA","mensaje":"","opciones":[{"titulo":"Pollo con quinua","descripcion":"150 g","alimentos":["Pollo","Quinua"],"kcalAprox":520}],"kcalRestantes":600,"proteinaRestanteG":40}"""))

        val resultado = repository.sugerir(7, "CENA")

        val peticion = servidor.takeRequest()
        assertEquals("POST", peticion.method)
        assertEquals("""{"momento":"CENA"}""", peticion.body.readUtf8())
        val sugerencia = (resultado as ResultadoNutricion.Exito).dato
        assertEquals("Pollo con quinua", sugerencia.opciones!!.first().titulo)
        assertEquals(520, sugerencia.opciones!!.first().kcalAprox)
    }
}
