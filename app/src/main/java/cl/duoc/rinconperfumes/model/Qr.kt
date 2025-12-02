package cl.duoc.rinconperfumes.model

import com.google.gson.annotations.SerializedName

/**
 * Respuesta del endpoint de QR
 */
data class QrResponse(
    @SerializedName("pedidoId")
    val pedidoId: Long = 0,
    
    @SerializedName("codigoRetiro")
    val codigoRetiro: String? = null,
    
    @SerializedName("qrCodeBase64")
    val qrCodeBase64: String? = null,
    
    @SerializedName("estado")
    val estado: String? = null,
    
    @SerializedName("fechaPedido")
    val fechaPedido: String? = null,
    
    @SerializedName("nombreCliente")
    val nombreCliente: String? = null,
    
    @SerializedName("correoCliente")
    val correoCliente: String? = null,
    
    @SerializedName("telefonoCliente")
    val telefonoCliente: String? = null,
    
    @SerializedName("enviado")
    val enviado: Boolean = false,
    
    @SerializedName("retirado")
    val retirado: Boolean = false,
    
    @SerializedName("mensaje")
    val mensaje: String? = null,
    
    @SerializedName("whatsappUrl")
    val whatsappUrl: String? = null,
    
    @SerializedName("detalleUrl")
    val detalleUrl: String? = null
)

/**
 * Request para validar código de retiro
 */
data class ValidarQrRequest(
    @SerializedName("codigoRetiro")
    val codigoRetiro: String
)

/**
 * Datos extraídos del QR escaneado
 */
data class QrScanData(
    @SerializedName("tipo")
    val tipo: String? = null,
    
    @SerializedName("pedidoId")
    val pedidoId: Long = 0,
    
    @SerializedName("codigo")
    val codigo: String? = null,
    
    @SerializedName("fecha")
    val fecha: String? = null,
    
    @SerializedName("total")
    val total: Double = 0.0
)

/**
 * Estado del QR de un pedido
 */
data class QrEstado(
    @SerializedName("pedidoId")
    val pedidoId: Long = 0,
    
    @SerializedName("tieneQr")
    val tieneQr: Boolean = false,
    
    @SerializedName("enviado")
    val enviado: Boolean = false,
    
    @SerializedName("retirado")
    val retirado: Boolean = false,
    
    @SerializedName("codigoRetiro")
    val codigoRetiro: String? = null
)

/**
 * Respuesta de URL de WhatsApp
 */
data class WhatsAppUrlResponse(
    @SerializedName("whatsappUrl")
    val whatsappUrl: String? = null,
    
    @SerializedName("mensaje")
    val mensaje: String? = null
)
