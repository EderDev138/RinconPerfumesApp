package cl.duoc.rinconperfumes.model

import com.google.gson.annotations.SerializedName

/**
 * Modelos auxiliares para las relaciones del Producto
 * Corresponden a las entidades del backend Spring Boot
 */

data class Marca(
    @SerializedName("idMarca")
    val idMarca: Long,
    
    @SerializedName("nombreMarca")
    val nombreMarca: String,
    
    @SerializedName("descripcion")
    val descripcion: String? = null,
    
    @SerializedName("paisOrigen")
    val paisOrigen: String? = null
)

data class Categoria(
    @SerializedName("idCategoria")
    val idCategoria: Long,
    
    @SerializedName("nombreCategoria")
    val nombreCategoria: String,
    
    @SerializedName("descripcion")
    val descripcion: String? = null
)

data class TipoProducto(
    @SerializedName("idTipoProducto")
    val idTipoProducto: Long,
    
    @SerializedName("nombreTipo")
    val nombreTipo: String,
    
    @SerializedName("descripcion")
    val descripcion: String? = null
)

data class Genero(
    @SerializedName("idGenero")
    val idGenero: Long,
    
    @SerializedName("nombreGenero")
    val nombreGenero: String
)

data class Rol(
    @SerializedName("idRol")
    val idRol: Long,
    
    @SerializedName("nombreRol")
    val nombreRol: String,
    
    @SerializedName("descripcionRol")
    val descripcionRol: String? = null
)
