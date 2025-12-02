package cl.duoc.rinconperfumes.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.rinconperfumes.api.ApiService
import cl.duoc.rinconperfumes.api.RetrofitProvider
import cl.duoc.rinconperfumes.api.safeApiCall
import cl.duoc.rinconperfumes.model.*
import cl.duoc.rinconperfumes.repository.SessionManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * Estado de la UI para autenticación
 */
data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val usuario: Usuario? = null,
    val cliente: Cliente? = null,
    val clienteId: Long? = null,
    val esAdmin: Boolean = false,
    val error: String? = null,
    val mensajeExito: String? = null
)

/**
 * ViewModel para manejar autenticación
 */
class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager.getInstance(application)
    private val api: ApiService = RetrofitProvider.create()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        // Restaurar sesión guardada al iniciar
        viewModelScope.launch {
            cargarSesionGuardada()
        }
    }

    /**
     * Carga la sesión guardada en DataStore
     */
    private suspend fun cargarSesionGuardada() {
        sessionManager.estaLogueado.collect { logueado ->
            if (logueado) {
                // Combinar los flows de sesión
                combine(
                    sessionManager.usuario,
                    sessionManager.cliente,
                    sessionManager.clienteId,
                    sessionManager.esAdmin,
                    sessionManager.token
                ) { usuario, cliente, clienteId, esAdmin, token ->
                    if (usuario != null && token != null) {
                        RetrofitProvider.setToken(token)
                        _uiState.update {
                            it.copy(
                                isLoggedIn = true,
                                usuario = usuario,
                                cliente = cliente,
                                clienteId = clienteId,
                                esAdmin = esAdmin
                            )
                        }
                    }
                }.collect()
            }
        }
    }

    /**
     * Inicia sesión con correo y contraseña
     */
    fun login(correo: String, contrasena: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                // 1. Llamar a /auth/login
                val loginResult = safeApiCall {
                    api.login(LoginRequest(correo, contrasena))
                }

                loginResult.onSuccess { loginResponse ->
                    if (loginResponse.esExitoso()) {
                        val token = loginResponse.token!!
                        RetrofitProvider.setToken(token)

                        // 2. Buscar datos completos del usuario
                        val usuariosResult = safeApiCall { api.obtenerUsuarios() }
                        
                        usuariosResult.onSuccess { usuarios ->
                            val usuario = usuarios.find { it.correo == correo }
                            
                            if (usuario != null) {
                                // 3. Buscar perfil de cliente
                                val clientesResult = safeApiCall { api.obtenerClientes() }
                                var cliente: Cliente? = null
                                
                                clientesResult.onSuccess { clientes ->
                                    cliente = clientes.find { it.usuario.idUsuario == usuario.idUsuario }
                                }

                                // 4. Determinar si es admin
                                val esAdmin = usuario.correo == "admin@test.cl" || usuario.esAdmin()

                                // 5. Guardar sesión
                                val sesion = SesionUsuario(
                                    usuario = usuario,
                                    cliente = cliente,
                                    token = token,
                                    esAdmin = esAdmin
                                )
                                sessionManager.guardarSesion(sesion)

                                // 6. Actualizar UI
                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        isLoggedIn = true,
                                        usuario = usuario,
                                        cliente = cliente,
                                        clienteId = cliente?.id,
                                        esAdmin = esAdmin,
                                        mensajeExito = "¡Bienvenido ${usuario.nombre}!"
                                    )
                                }
                            } else {
                                _uiState.update {
                                    it.copy(
                                        isLoading = false,
                                        error = "No se encontraron datos del usuario"
                                    )
                                }
                            }
                        }.onError { msg ->
                            _uiState.update { it.copy(isLoading = false, error = msg) }
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = loginResponse.mensaje
                            )
                        }
                    }
                }.onError { msg ->
                    _uiState.update { it.copy(isLoading = false, error = msg) }
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error desconocido"
                    )
                }
            }
        }
    }

    /**
     * Registra un nuevo cliente
     */
    fun registrar(
        rut: String,
        primerNombre: String,
        primerApellido: String,
        fechaNacimiento: String,
        correo: String,
        contrasena: String,
        telefono: String? = null,
        direccion: String? = null,
        comuna: String? = null,
        region: String? = null
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            try {
                val request = ClienteRegistroRequest(
                    rut = rut,
                    primerNombre = primerNombre,
                    primerApellido = primerApellido,
                    fechaNacimiento = fechaNacimiento,
                    telefono = telefono,
                    direccion = direccion,
                    comuna = comuna,
                    region = region,
                    usuario = UsuarioRequest(
                        nombre = primerNombre,
                        apellido = primerApellido,
                        correo = correo,
                        contrasena = contrasena,
                        activo = true
                    )
                )

                val result = safeApiCall { api.registrarCliente(request) }

                result.onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            mensajeExito = "¡Registro exitoso! Ahora puedes iniciar sesión."
                        )
                    }
                }.onError { msg ->
                    _uiState.update { it.copy(isLoading = false, error = msg) }
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Error al registrar"
                    )
                }
            }
        }
    }

    /**
     * Cierra la sesión
     */
    fun logout() {
        viewModelScope.launch {
            sessionManager.cerrarSesion()
            _uiState.update {
                AuthUiState() // Reset al estado inicial
            }
        }
    }

    /**
     * Limpia el mensaje de error
     */
    fun limpiarError() {
        _uiState.update { it.copy(error = null) }
    }

    /**
     * Limpia el mensaje de éxito
     */
    fun limpiarMensajeExito() {
        _uiState.update { it.copy(mensajeExito = null) }
    }
}
