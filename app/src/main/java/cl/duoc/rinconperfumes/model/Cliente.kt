package cl.duoc.rinconperfumes.model

import com.google.gson.annotations.SerializedName

/**
 * Cliente del sistema (perfil extendido del usuario)
 * Corresponde a ClienteEntidad.java del backend
 */
data class Cliente(
    @SerializedName("id")
    val id: Long,
    
    @SerializedName("usuario")
    val usuario: Usuario,
    
    @SerializedName("rut")
    val rut: String,
    
    @SerializedName("primerNombre")
    val primerNombre: String,
    
    @SerializedName("segundoNombre")
    val segundoNombre: String? = null,
    
    @SerializedName("primerApellido")
    val primerApellido: String,
    
    @SerializedName("segundoApellido")
    val segundoApellido: String? = null,
    
    @SerializedName("fechaNacimiento")
    val fechaNacimiento: String,  // Formato: "YYYY-MM-DD"
    
    @SerializedName("direccion")
    val direccion: String? = null,
    
    @SerializedName("comuna")
    val comuna: String? = null,
    
    @SerializedName("region")
    val region: String? = null,
    
    @SerializedName("telefono")
    val telefono: String? = null,
    
    @SerializedName("fechaCreacion")
    val fechaCreacion: String? = null
) {
    /**
     * Nombre completo del cliente
     */
    fun nombreCompleto(): String {
        val nombres = listOfNotNull(primerNombre, segundoNombre).joinToString(" ")
        val apellidos = listOfNotNull(primerApellido, segundoApellido).joinToString(" ")
        return "$nombres $apellidos".trim()
    }
    
    /**
     * Dirección completa para envío
     */
    fun direccionCompleta(): String {
        return listOfNotNull(direccion, comuna, region)
            .filter { it.isNotBlank() }
            .joinToString(", ")
    }
}

/**
 * Request para registrar nuevo cliente
 * Incluye los datos del usuario anidados
 */
data class ClienteRegistroRequest(
    @SerializedName("rut")
    val rut: String,
    
    @SerializedName("primerNombre")
    val primerNombre: String,
    
    @SerializedName("segundoNombre")
    val segundoNombre: String? = null,
    
    @SerializedName("primerApellido")
    val primerApellido: String,
    
    @SerializedName("segundoApellido")
    val segundoApellido: String? = null,
    
    @SerializedName("fechaNacimiento")
    val fechaNacimiento: String,
    
    @SerializedName("telefono")
    val telefono: String? = null,
    
    @SerializedName("direccion")
    val direccion: String? = null,
    
    @SerializedName("comuna")
    val comuna: String? = null,
    
    @SerializedName("region")
    val region: String? = null,
    
    @SerializedName("usuario")
    val usuario: UsuarioRequest
)
