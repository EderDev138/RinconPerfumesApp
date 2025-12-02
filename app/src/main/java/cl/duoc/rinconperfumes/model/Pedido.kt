package cl.duoc.rinconperfumes.model

import com.google.gson.annotations.SerializedName
import java.text.NumberFormat
import java.util.Locale

/**
 * Pedido realizado por un cliente
 * Corresponde a PedidoEntidad.java del backend
 */
data class Pedido(
    @SerializedName("id")
    val id: Long,
    
    @SerializedName("cliente")
    val cliente: Cliente,
    
    @SerializedName("fechaPedido")
    val fechaPedido: String,
    
    @SerializedName("subtotal")
    val subtotal: Double,
    
    @SerializedName("descuento")
    val descuento: Double = 0.0,
    
    @SerializedName("iva")
    val iva: Double,
    
    @SerializedName("total")
    val total: Double,
    
    @SerializedName("estado")
    val estado: String,  // PENDIENTE, PAGADO, ENVIADO, ENTREGADO
    
    @SerializedName("direccionEnvio")
    val direccionEnvio: String? = null,
    
    @SerializedName("comunaEnvio")
    val comunaEnvio: String? = null,
    
    @SerializedName("regionEnvio")
    val regionEnvio: String? = null,
    
    @SerializedName("numeroSeguimiento")
    val numeroSeguimiento: String? = null,
    
    @SerializedName("fechaActualizacion")
    val fechaActualizacion: String? = null
) {
    /**
     * Total formateado en pesos chilenos
     */
    fun totalFormateado(): String {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        return formato.format(total)
    }
    
    /**
     * Subtotal formateado
     */
    fun subtotalFormateado(): String {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        return formato.format(subtotal)
    }
    
    /**
     * IVA formateado
     */
    fun ivaFormateado(): String {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        return formato.format(iva)
    }
    
    /**
     * Descuento formateado
     */
    fun descuentoFormateado(): String {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        return formato.format(descuento)
    }
    
    /**
     * Tiene descuento aplicado
     */
    fun tieneDescuento(): Boolean = descuento > 0
    
    /**
     * Dirección de envío completa
     */
    fun direccionEnvioCompleta(): String {
        return listOfNotNull(direccionEnvio, comunaEnvio, regionEnvio)
            .filter { it.isNotBlank() }
            .joinToString(", ")
    }
}

/**
 * Detalle de un pedido (productos incluidos)
 * Corresponde a DetallePedidoEntidad.java
 */
data class DetallePedido(
    @SerializedName("id")
    val id: Long,
    
    @SerializedName("pedido")
    val pedido: PedidoRef? = null,
    
    @SerializedName("producto")
    val producto: Producto,
    
    @SerializedName("cantidad")
    val cantidad: Int,
    
    @SerializedName("precioUnitario")
    val precioUnitario: Double,
    
    @SerializedName("subtotal")
    val subtotal: Double,
    
    @SerializedName("descuentoAplicado")
    val descuentoAplicado: Double = 0.0
) {
    /**
     * Subtotal formateado
     */
    fun subtotalFormateado(): String {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        return formato.format(subtotal)
    }
    
    /**
     * Precio unitario formateado
     */
    fun precioUnitarioFormateado(): String {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        return formato.format(precioUnitario)
    }
}

/**
 * Referencia simple al pedido (solo ID)
 */
data class PedidoRef(
    @SerializedName("id")
    val id: Long
)

/**
 * Request para crear un nuevo pedido
 */
data class PedidoRequest(
    @SerializedName("cliente")
    val cliente: ClienteRef,
    
    @SerializedName("fechaPedido")
    val fechaPedido: String,
    
    @SerializedName("subtotal")
    val subtotal: Double,
    
    @SerializedName("descuento")
    val descuento: Double = 0.0,
    
    @SerializedName("iva")
    val iva: Double,
    
    @SerializedName("total")
    val total: Double,
    
    @SerializedName("estado")
    val estado: String = "PENDIENTE",
    
    @SerializedName("direccionEnvio")
    val direccionEnvio: String,
    
    @SerializedName("comunaEnvio")
    val comunaEnvio: String? = null,
    
    @SerializedName("regionEnvio")
    val regionEnvio: String? = null,
    
    @SerializedName("numeroSeguimiento")
    val numeroSeguimiento: String = ""
)

/**
 * Request para crear un detalle de pedido
 */
data class DetallePedidoRequest(
    @SerializedName("pedido")
    val pedido: PedidoRef,
    
    @SerializedName("producto")
    val producto: ProductoRef,
    
    @SerializedName("cantidad")
    val cantidad: Int,
    
    @SerializedName("precioUnitario")
    val precioUnitario: Double,
    
    @SerializedName("subtotal")
    val subtotal: Double,
    
    @SerializedName("descuentoAplicado")
    val descuentoAplicado: Double = 0.0
)

/**
 * Estados posibles de un pedido
 */
object EstadoPedido {
    const val PENDIENTE = "PENDIENTE"
    const val PAGADO = "PAGADO"
    const val ENVIADO = "ENVIADO"
    const val ENTREGADO = "ENTREGADO"
    const val CANCELADO = "CANCELADO"
}
