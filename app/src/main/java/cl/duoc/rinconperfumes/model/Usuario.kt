package cl.duoc.rinconperfumes.model

import com.google.gson.annotations.SerializedName

/**
 * Usuario del sistema
 * Corresponde a UsuarioEntidad.java del backend
 */
data class Usuario(
    @SerializedName("idUsuario")
    val idUsuario: Long,
    
    @SerializedName("nombre")
    val nombre: String,
    
    @SerializedName("apellido")
    val apellido: String,
    
    @SerializedName("correo")
    val correo: String,
    
    @SerializedName("contrasena")
    val contrasena: String? = null,  // Solo para enviar, no se recibe
    
    @SerializedName("activo")
    val activo: Boolean = true,
    
    @SerializedName("roles")
    val roles: List<Rol> = emptyList()
) {
    /**
     * Verifica si el usuario tiene rol de administrador
     */
    fun esAdmin(): Boolean {
        return roles.any { it.nombreRol.uppercase() == "ADMIN" || it.nombreRol.uppercase() == "ROLE_ADMIN" }
    }
    
    /**
     * Nombre completo del usuario
     */
    fun nombreCompleto(): String = "$nombre $apellido"
}

/**
 * Request para crear/actualizar usuario (sin ID)
 */
data class UsuarioRequest(
    @SerializedName("nombre")
    val nombre: String,
    
    @SerializedName("apellido")
    val apellido: String,
    
    @SerializedName("correo")
    val correo: String,
    
    @SerializedName("contrasena")
    val contrasena: String,
    
    @SerializedName("activo")
    val activo: Boolean = true
)
