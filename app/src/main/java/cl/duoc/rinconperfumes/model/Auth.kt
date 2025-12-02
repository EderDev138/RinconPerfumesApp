package cl.duoc.rinconperfumes.model

import com.google.gson.annotations.SerializedName

/**
 * Request para iniciar sesión
 * Corresponde a LoginRequest.java del backend
 */
data class LoginRequest(
    @SerializedName("correo")
    val correo: String,
    
    @SerializedName("contrasena")
    val contrasena: String
)

/**
 * Response del login
 * Corresponde a LoginResponse.java del backend
 */
data class LoginResponse(
    @SerializedName("mensaje")
    val mensaje: String,
    
    @SerializedName("nombreUsuario")
    val nombreUsuario: String,
    
    @SerializedName("autenticado")
    val autenticado: Boolean,
    
    @SerializedName("token")
    val token: String?
) {
    /**
     * Verifica si el login fue exitoso
     */
    fun esExitoso(): Boolean = autenticado && !token.isNullOrBlank()
}

/**
 * Datos de sesión almacenados localmente
 */
data class SesionUsuario(
    val usuario: Usuario,
    val cliente: Cliente?,
    val token: String,
    val esAdmin: Boolean = false
) {
    companion object {
        /**
         * Crea una sesión vacía (no autenticado)
         */
        fun vacia(): SesionUsuario? = null
    }
}

/**
 * Estado de autenticación para la UI
 */
sealed class AuthState {
    object Loading : AuthState()
    object NoAutenticado : AuthState()
    data class Autenticado(val sesion: SesionUsuario) : AuthState()
    data class Error(val mensaje: String) : AuthState()
}
