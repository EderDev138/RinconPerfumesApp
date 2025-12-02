package cl.duoc.rinconperfumes.model

import com.google.gson.annotations.SerializedName
import java.text.NumberFormat
import java.util.Locale

/**
 * Producto del catálogo
 * Corresponde a ProductoEntidad.java del backend
 */
data class Producto(
    @SerializedName("idProducto")
    val idProducto: Long,
    
    @SerializedName("nombreProducto")
    val nombreProducto: String,
    
    @SerializedName("descripcion")
    val descripcion: String? = null,
    
    @SerializedName("precio")
    val precio: Double,
    
    @SerializedName("volumenML")
    val volumenML: Int,
    
    @SerializedName("stock")
    val stock: Int = 0,
    
    @SerializedName("imagenUrl")
    val imagenUrl: String? = null,
    
    @SerializedName("activo")
    val activo: Boolean = true,
    
    @SerializedName("aroma")
    val aroma: String? = null,
    
    @SerializedName("familiaOlfativa")
    val familiaOlfativa: String? = null,
    
    // Relaciones
    @SerializedName("marca")
    val marca: Marca,
    
    @SerializedName("categoria")
    val categoria: Categoria,
    
    @SerializedName("tipoProducto")
    val tipoProducto: TipoProducto,
    
    @SerializedName("genero")
    val genero: Genero,
    
    // Timestamps
    @SerializedName("fechaCreacion")
    val fechaCreacion: String? = null,
    
    @SerializedName("fechaActualizacion")
    val fechaActualizacion: String? = null
) {
    /**
     * Verifica si hay stock disponible
     */
    fun tieneStock(): Boolean = stock > 0
    
    /**
     * Precio formateado en pesos chilenos
     */
    fun precioFormateado(): String {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        return formato.format(precio)
    }
    
    /**
     * Información resumida del producto
     */
    fun infoResumida(): String {
        return "${genero.nombreGenero} • ${volumenML}ml • ${tipoProducto.nombreTipo}"
    }
    
    /**
     * URL de imagen con fallback
     */
    fun imagenUrlSegura(): String {
        return if (imagenUrl.isNullOrBlank()) {
            "https://placehold.co/400x400?text=Sin+Imagen"
        } else {
            imagenUrl
        }
    }
}

/**
 * Request para crear/actualizar producto
 */
data class ProductoRequest(
    @SerializedName("nombreProducto")
    val nombreProducto: String,
    
    @SerializedName("descripcion")
    val descripcion: String? = null,
    
    @SerializedName("precio")
    val precio: Double,
    
    @SerializedName("volumenML")
    val volumenML: Int,
    
    @SerializedName("stock")
    val stock: Int = 0,
    
    @SerializedName("imagenUrl")
    val imagenUrl: String? = null,
    
    @SerializedName("activo")
    val activo: Boolean = true,
    
    @SerializedName("aroma")
    val aroma: String? = null,
    
    @SerializedName("familiaOlfativa")
    val familiaOlfativa: String? = null,
    
    @SerializedName("marca")
    val marca: IdWrapper,
    
    @SerializedName("categoria")
    val categoria: IdWrapper,
    
    @SerializedName("tipoProducto")
    val tipoProducto: IdWrapper,
    
    @SerializedName("genero")
    val genero: IdWrapper
)

/**
 * Wrapper para enviar solo el ID en relaciones
 */
data class IdWrapper(
    @SerializedName("idMarca")
    val idMarca: Long? = null,
    
    @SerializedName("idCategoria")
    val idCategoria: Long? = null,
    
    @SerializedName("idTipoProducto")
    val idTipoProducto: Long? = null,
    
    @SerializedName("idGenero")
    val idGenero: Long? = null
)
