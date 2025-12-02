package cl.duoc.rinconperfumes.model

import com.google.gson.annotations.SerializedName
import java.text.NumberFormat
import java.util.Locale

/**
 * Item del carrito de compras
 * Corresponde a CarritoEntidad.java del backend
 */
data class CarritoItem(
    @SerializedName("id")
    val id: Long,
    
    @SerializedName("cliente")
    val cliente: ClienteRef? = null,
    
    @SerializedName("producto")
    val producto: Producto,
    
    @SerializedName("cantidad")
    val cantidad: Int = 1,
    
    @SerializedName("fechaAgregado")
    val fechaAgregado: String? = null,
    
    @SerializedName("fechaActualizacion")
    val fechaActualizacion: String? = null,
    
    @SerializedName("activo")
    val activo: Boolean = true
) {
    /**
     * Calcula el subtotal del item
     */
    fun subtotal(): Double = producto.precio * cantidad
    
    /**
     * Subtotal formateado en pesos chilenos
     */
    fun subtotalFormateado(): String {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        return formato.format(subtotal())
    }
}

/**
 * Referencia simple al cliente (solo ID)
 */
data class ClienteRef(
    @SerializedName("id")
    val id: Long
)

/**
 * Referencia simple al producto (solo ID)
 */
data class ProductoRef(
    @SerializedName("idProducto")
    val idProducto: Long
)

/**
 * Request para agregar producto al carrito
 */
data class CarritoRequest(
    @SerializedName("cliente")
    val cliente: ClienteRef,
    
    @SerializedName("producto")
    val producto: ProductoRef,
    
    @SerializedName("cantidad")
    val cantidad: Int = 1
)

/**
 * Carrito local para usuarios no autenticados
 * Se guarda en Room/DataStore
 */
data class CarritoLocal(
    val items: List<CarritoItemLocal> = emptyList()
) {
    fun total(): Double = items.sumOf { it.subtotal() }
    fun cantidadTotal(): Int = items.sumOf { it.cantidad }
    fun estaVacio(): Boolean = items.isEmpty()
}

/**
 * Item del carrito local
 */
data class CarritoItemLocal(
    val id: Long = System.currentTimeMillis(),  // ID temporal
    val producto: Producto,
    val cantidad: Int = 1
) {
    fun subtotal(): Double = producto.precio * cantidad
}
