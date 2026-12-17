package com.example.tiotecpreventivo

import com.example.tiotecpreventivo.data.local.*
import com.example.tiotecpreventivo.data.remote.*
import com.example.tiotecpreventivo.data.remote.backend.*
import com.example.tiotecpreventivo.viewmodel.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class FlujosViewModelTest {
    private val cuenta = Cuenta(1, "Persona QA", "persona", Rol.PARTICIPANTE, "espacio")
    private val sesion = Sesion("qa", cuenta, null)

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun cerrar() {
        SesionActiva.actual?.let { SesionActiva.cerrar(it.token) }
        Dispatchers.resetMain()
    }

    @Test
    fun registro_recuperacion_y_perfil_visibles_con_codigo_de_un_uso() = runTest {
        val servicio = CuentaFalsa(sesion)
        val modelo = CuentaViewModel(servicio)
        modelo.mostrar(FormularioCuenta.REGISTRO)
        modelo.enviar()
        assertEquals(3, modelo.uiState.errores.size)
        modelo.cambiar(CampoCuenta.NOMBRE, " Persona QA ")
        modelo.cambiar(CampoCuenta.USUARIO, "persona")
        modelo.cambiar(CampoCuenta.CLAVE, "ClaveSegura")
        modelo.enviar()
        advanceUntilIdle()
        assertEquals(CuentaFalsa.CODIGO, modelo.uiState.codigo)
        assertNull(SesionActiva.actual)
        modelo.confirmarCodigo()
        assertEquals(cuenta, SesionActiva.actual?.cuenta)
        assertFalse(SesionActiva.caduco)
        assertNull(SesionActiva.actual?.codigoRecuperacion)

        modelo.mostrar(FormularioCuenta.EDICION)
        assertEquals("Persona QA", modelo.uiState.campos[CampoCuenta.NOMBRE])
        modelo.cambiar(CampoCuenta.NOMBRE, "Otro nombre")
        var volvio = false
        modelo.enviar { volvio = true }
        advanceUntilIdle()
        assertTrue(volvio)
        assertEquals("Otro nombre", SesionActiva.actual?.cuenta?.nombre)

        modelo.salir()
        advanceUntilIdle()
        assertNull(SesionActiva.actual)
        assertTrue(servicio.salio)

        modelo.mostrar(FormularioCuenta.RECUPERACION)
        modelo.cambiar(CampoCuenta.USUARIO, "persona")
        modelo.cambiar(CampoCuenta.CODIGO, "malo")
        modelo.cambiar(CampoCuenta.CLAVE, "NuevaSegura")
        modelo.enviar()
        assertTrue(modelo.uiState.errores.containsKey(CampoCuenta.CODIGO))
        modelo.cambiar(CampoCuenta.CODIGO, CuentaFalsa.CODIGO)
        modelo.enviar()
        advanceUntilIdle()
        assertEquals("b".repeat(32), modelo.uiState.codigo)
        modelo.confirmarCodigo()
        assertNull(SesionActiva.actual)
        assertEquals(FormularioCuenta.ENTRADA, modelo.uiState.formulario)
    }

    @Test
    fun sesion_muestra_error_especifico_y_caducidad() = runTest {
        val servicio = CuentaFalsa(sesion)
        val modelo = CuentaViewModel(servicio)
        modelo.cambiar(CampoCuenta.USUARIO, "persona")
        modelo.cambiar(CampoCuenta.CLAVE, "ClaveSegura")
        servicio.falla = IOException()
        modelo.enviar()
        advanceUntilIdle()
        assertTrue(modelo.uiState.error.orEmpty().contains("conectar"))
        servicio.falla = http(401)
        modelo.enviar()
        advanceUntilIdle()
        assertTrue(modelo.uiState.error.orEmpty().contains("incorrectos"))
        servicio.falla = null
        modelo.enviar()
        advanceUntilIdle()
        assertEquals(sesion, SesionActiva.actual)
        SesionActiva.cerrar("otra", true)
        assertEquals(sesion, SesionActiva.actual)
        modelo.mostrar(FormularioCuenta.EDICION)
        servicio.falla = http(401)
        modelo.enviar()
        advanceUntilIdle()
        assertNull(SesionActiva.actual)
        assertTrue(SesionActiva.caduco)
        for (estado in FormularioCuenta.entries) {
            for (codigo in listOf(400, 401, 409, 503)) assertTrue(mensajeCuenta(codigo, estado).isNotEmpty())
        }
    }

    @Test
    fun permisos_combinen_propiedad_y_tipo_de_operacion() {
        assertTrue(Rol.PARTICIPANTE.puedeCrear())
        assertTrue(Rol.PARTICIPANTE.puedeEditar(true))
        assertFalse(Rol.PARTICIPANTE.puedeEditar(false))
        assertTrue(Rol.PARTICIPANTE.puedeEliminar(true))
        assertFalse(Rol.PARTICIPANTE.puedeEliminar(false))
        assertTrue(Rol.ASESOR.puedeEditar(false))
        assertFalse(Rol.ASESOR.puedeEliminar(true))
        assertFalse(Rol.AUDITOR.puedeCrear())
        assertFalse(Rol.AUDITOR.puedeEditar(true))
        assertFalse(Rol.AUDITOR.puedeEliminar(true))
        assertTrue(Rol.ADMINISTRADOR.puedeEditar(false))
        assertTrue(Rol.ADMINISTRADOR.puedeEliminar(false))
    }

    @Test
    fun perfil_valida_antes_de_enviar_y_reintenta_sin_perder_campos() = runTest {
        val api = PerfilFalso()
        val modelo = PerfilViewModel(api)
        modelo.guardarEnBackend { error("El formulario vacío debe detener el envío") }
        assertNotNull(modelo.uiState.nombreError)
        assertNotNull(modelo.uiState.nivelError)
        modelo.cambiarNombre("x".repeat(81))
        modelo.cambiarNivel("x".repeat(81))
        assertFalse(modelo.validarFormulario())
        modelo.cambiarNombre(" Perfil QA ")
        modelo.cambiarNivel(" Básico ")
        api.falla = IOException()
        modelo.guardarEnBackend { error("Debe avisar el error de conexión") }
        advanceUntilIdle()
        assertNotNull(modelo.uiState.errorServidor)
        assertEquals(" Perfil QA ", modelo.uiState.nombre)
        api.falla = http(403)
        modelo.guardarEnBackend {}
        advanceUntilIdle()
        assertEquals(mensajeRegistro(403), modelo.uiState.errorServidor)
        api.falla = null
        var continuaciones = 0
        repeat(2) { modelo.guardarEnBackend { continuaciones++ }; advanceUntilIdle() }
        assertEquals(2, continuaciones)
        assertEquals(1, api.creaciones)
        assertEquals("Perfil QA", api.perfil.nombre)
        modelo.reiniciar()
        assertNull(modelo.uiState.perfilId)
    }

    @Test
    fun dispositivo_valida_reintenta_y_reutiliza_id() = runTest {
        val api = DispositivoFalso()
        val modelo = DispositivoViewModel(DispositivoRemoteRepository(api))
        modelo.cambiarNombre("x".repeat(81))
        modelo.cambiarTipo("x".repeat(81))
        modelo.cambiarSistemaOperativo("x".repeat(81))
        assertFalse(modelo.validarFormulario())
        modelo.cambiarNombre(" Teléfono ")
        modelo.cambiarTipo(" Móvil ")
        modelo.cambiarSistemaOperativo(" Android ")
        api.falla = IOException()
        modelo.guardarEnBackend(1) { error("Debe conservar el formulario") }
        advanceUntilIdle()
        assertNotNull(modelo.uiState.errorServidor)
        api.falla = http(404)
        modelo.guardarEnBackend(1) {}
        advanceUntilIdle()
        assertEquals(mensajeRegistro(404), modelo.uiState.errorServidor)
        api.falla = null
        repeat(2) { modelo.guardarEnBackend(1) {}; advanceUntilIdle() }
        assertEquals(1, api.creaciones)
        assertEquals("Android", api.equipo.sistemaOperativo)
        modelo.reiniciar()
        assertNull(modelo.uiState.dispositivoId)
    }

    @Test
    fun evaluacion_crea_y_actualiza_con_el_mismo_cuestionario() = runTest {
        val api = EvaluacionFalsa()
        val modelo = EvaluacionViewModel(EvaluacionRemoteRepository(api))
        modelo.guardarEnBackend(1, 2) { error("Sin respuestas no se debe guardar") }
        repeat(6) { modelo.responder(false); modelo.siguiente() }
        api.falla = IOException()
        modelo.guardarEnBackend(1, 2) {}
        advanceUntilIdle()
        assertNotNull(modelo.uiState.errorServidor)
        api.falla = http(400)
        modelo.guardarEnBackend(1, 2) {}
        advanceUntilIdle()
        assertEquals(mensajeRegistro(400), modelo.uiState.errorServidor)
        api.falla = null
        repeat(2) { modelo.guardarEnBackend(1, 2) {}; advanceUntilIdle() }
        assertEquals(1, api.creaciones)
        assertEquals(0, api.resultado.respuestasSeguras)
        modelo.reiniciar(api.resultado.id)
        repeat(6) { modelo.responder(true); modelo.siguiente() }
        modelo.guardarEnBackend(1, 2) {}
        advanceUntilIdle()
        assertEquals(1, api.creaciones)
        assertEquals(6, api.resultado.respuestasSeguras)
    }

    @Test
    fun registros_editan_crean_borran_y_recargan_desde_repositorios() = runTest {
        val perfiles = PerfilFalso()
        val equipos = DispositivoFalso()
        val pruebas = EvaluacionFalsa()
        val modelo = RegistrosViewModel(perfiles, DispositivoRemoteRepository(equipos), EvaluacionRemoteRepository(pruebas))
        advanceUntilIdle()
        assertEquals(listOf(perfiles.perfil), modelo.uiState.perfiles)
        modelo.cargarPerfil(perfiles.perfil)
        advanceUntilIdle()
        assertEquals(1, modelo.uiState.dispositivos.size)
        assertEquals(1, modelo.uiState.evaluaciones.size)
        modelo.editarPerfil(perfiles.perfil)
        modelo.editarCampo(0, "  ")
        modelo.guardarEdicion()
        assertNotNull(modelo.uiState.editor?.errores?.first())
        modelo.editarCampo(0, "Perfil editado")
        modelo.editarCampo(1, "Avanzado")
        modelo.guardarEdicion()
        advanceUntilIdle()
        assertEquals("Perfil editado", modelo.uiState.seleccionado?.nombre)
        modelo.editarDispositivo(equipos.equipo)
        modelo.editarCampo(2, "Linux")
        modelo.guardarEdicion()
        advanceUntilIdle()
        assertEquals("Linux", equipos.equipo.sistemaOperativo)

        modelo.editarDispositivo(null)
        modelo.guardarEdicion()
        assertTrue(modelo.uiState.editor!!.errores.all { it != null })
        modelo.editarCampo(0, "Portátil")
        modelo.editarCampo(1, "PC")
        modelo.editarCampo(2, "Linux")
        modelo.guardarEdicion()
        advanceUntilIdle()
        assertEquals(1, equipos.creaciones)
        assertNull(modelo.uiState.editor)

        modelo.solicitarEliminar(RegistroObjetivo(TipoRegistro.PERFIL, 1))
        perfiles.falla = http(409)
        modelo.eliminar()
        advanceUntilIdle()
        assertEquals(mensajeRegistro(409), modelo.uiState.error)
        modelo.cancelar()
        assertNull(modelo.uiState.confirmar)
        perfiles.falla = null
        modelo.solicitarEliminar(RegistroObjetivo(TipoRegistro.EVALUACION, 3))
        modelo.eliminar()
        advanceUntilIdle()
        assertTrue(modelo.uiState.evaluaciones.isEmpty())
        modelo.solicitarEliminar(RegistroObjetivo(TipoRegistro.DISPOSITIVO, 2))
        modelo.eliminar()
        advanceUntilIdle()
        assertTrue(modelo.uiState.dispositivos.isEmpty())
        modelo.solicitarEliminar(RegistroObjetivo(TipoRegistro.PERFIL, 1))
        modelo.eliminar()
        advanceUntilIdle()
        assertTrue(modelo.uiState.perfiles.isEmpty())
        perfiles.falla = IOException()
        modelo.recargar()
        advanceUntilIdle()
        assertTrue(modelo.uiState.error.orEmpty().contains("Conexión"))
        assertTrue(mensajeRegistro(503).contains("servidor"))
    }

    @Test
    fun alertas_se_ordenan_y_recuperan_despues_de_un_fallo() = runTest {
        var falla = true
        val api = object : CisaApiService {
            override suspend fun obtenerCatalogo(): KevCatalogResponse {
                if (falla) throw IOException()
                val alertas = (1..12).map { numero ->
                    KevVulnerability("CVE-$numero", "Proveedor", "Producto", "Alerta",
                        "2025-01-${numero.toString().padStart(2, '0')}", "", "Actualizar", "", "", null)
                }
                return KevCatalogResponse("1", "2025-01-30", alertas.size, alertas)
            }
        }
        val modelo = AlertasViewModel(AlertasRepository(api))
        advanceUntilIdle()
        assertTrue(modelo.uiState is AlertasUiState.Error)
        falla = false
        modelo.cargarAlertas()
        advanceUntilIdle()
        val alertas = (modelo.uiState as AlertasUiState.Exito).alertas
        assertEquals(10, alertas.size)
        assertEquals("CVE-12", alertas.first().cveId)
    }

    @Test
    fun historial_inserta_actualiza_y_elimina_en_el_espacio_de_la_cuenta() = runTest {
        val dao = DaoFalso()
        val repositorio = HistorialRepository(dao, "espacio")
        val modelo = HistorialViewModel(repositorio)
        modelo.guardarEvaluacion("Riesgo alto", 1, listOf("Recomendación"), 0, 4)
        advanceUntilIdle()
        assertTrue(modelo.guardado)
        assertEquals("espacio", repositorio.obtenerHistorial().first().single().espacioLocal)
        modelo.guardarEvaluacion("Riesgo bajo", 6, emptyList(), 0, 0)
        modelo.cambiarAvance(1, 1)
        advanceUntilIdle()
        assertEquals(1, dao.datos.value.single().accionesCompletadas)
        modelo.eliminar(2)
        advanceUntilIdle()
        assertNotNull(modelo.error)
        modelo.eliminar(1)
        advanceUntilIdle()
        assertTrue(dao.datos.value.isEmpty())
        modelo.cambiarAvance(1, -1)
        advanceUntilIdle()
        assertNotNull(modelo.error)
    }

    private fun http(codigo: Int) = HttpException(Response.error<Any>(codigo, "".toResponseBody()))

    private open class ServicioFalso {
        var falla: Exception? = null
        fun validar() { falla?.let { throw it } }
    }

    private class CuentaFalsa(private val sesion: Sesion) : ServicioFalso(), CuentaApiService {
        var salio = false
        override suspend fun registrar(datos: RegistroCuenta) = sesion.copy(codigoRecuperacion = CODIGO)
        override suspend fun entrar(datos: EntradaCuenta): Sesion { validar(); return sesion }
        override suspend fun salir(token: String) { validar(); salio = true }
        override suspend fun recuperar(datos: RecuperarCuenta) = CodigoRecuperacion("b".repeat(32))
        override suspend fun editar(datos: EditarCuenta, token: String): Cuenta {
            validar()
            return sesion.cuenta.copy(nombre = datos.nombre)
        }
        companion object { val CODIGO = "a".repeat(32) }
    }

    private class PerfilFalso : ServicioFalso(), PerfilApiService {
        var perfil = PerfilResponse(1, "Perfil original", "Básico", 1)
        var creaciones = 0
        private var eliminado = false
        override suspend fun crearPerfil(perfil: PerfilRequest): PerfilResponse {
            validar()
            creaciones++
            return actualizarPerfil(1, perfil)
        }
        override suspend fun actualizarPerfil(id: Long, datos: PerfilRequest): PerfilResponse {
            validar()
            perfil = perfil.copy(nombre = datos.nombre, nivelExperiencia = datos.nivelExperiencia)
            return perfil
        }
        override suspend fun eliminarPerfil(id: Long) { validar(); eliminado = true }
        override suspend fun listarPerfiles(): List<PerfilResponse> {
            validar()
            return if (eliminado) emptyList() else listOf(perfil)
        }
    }

    private class DispositivoFalso : ServicioFalso(), DispositivoApiService {
        var equipo = DispositivoResponse(2, 1, "Equipo", "Móvil", "Android")
        var creaciones = 0
        private var eliminado = false
        override suspend fun crearDispositivo(dispositivo: DispositivoRequest): DispositivoResponse {
            validar()
            creaciones++
            return actualizar(2, dispositivo)
        }
        override suspend fun actualizar(id: Long, datos: DispositivoRequest): DispositivoResponse {
            validar()
            equipo = equipo.copy(nombre = datos.nombre, tipo = datos.tipo, sistemaOperativo = datos.sistemaOperativo)
            return equipo
        }
        override suspend fun eliminar(id: Long) { validar(); eliminado = true }
        override suspend fun listarPorPerfil(perfilId: Long): List<DispositivoResponse> {
            validar()
            return if (eliminado) emptyList() else listOf(equipo)
        }
    }

    private class EvaluacionFalsa : ServicioFalso(), EvaluacionApiService {
        var resultado = EvaluacionResponse(3, 1, 2, "Riesgo alto", 0, "")
        var creaciones = 0
        private var eliminado = false
        override suspend fun crearEvaluacion(evaluacion: EvaluacionRequest): EvaluacionResponse {
            validar()
            creaciones++
            return actualizar(3, evaluacion)
        }
        override suspend fun actualizar(id: Long, datos: EvaluacionRequest): EvaluacionResponse {
            validar()
            resultado = resultado.copy(respuestasSeguras = datos.respuestasSeguras, recomendaciones = datos.recomendaciones)
            return resultado
        }
        override suspend fun eliminar(id: Long) { validar(); eliminado = true }
        override suspend fun listarPorPerfil(perfilId: Long): List<EvaluacionResponse> {
            validar()
            return if (eliminado) emptyList() else listOf(resultado)
        }
    }

    private class DaoFalso : HistorialEvaluacionDao {
        val datos = MutableStateFlow<List<HistorialEvaluacionEntity>>(emptyList())
        override suspend fun insertar(evaluacion: HistorialEvaluacionEntity) {
            datos.value = listOf(evaluacion.copy(id = 1))
        }
        override fun obtenerTodo(espacio: String) = datos
        override suspend fun cambiarAvance(id: Long, espacio: String, cambio: Int): Int {
            val anterior = datos.value.singleOrNull()?.takeIf { it.id == id && it.espacioLocal == espacio } ?: return 0
            datos.value = listOf(anterior.copy(accionesCompletadas = anterior.accionesCompletadas + cambio))
            return 1
        }
        override suspend fun eliminar(id: Long, espacio: String): Int {
            val anterior = datos.value
            datos.value = anterior.filterNot { it.id == id && it.espacioLocal == espacio }
            return anterior.size - datos.value.size
        }
    }
}
