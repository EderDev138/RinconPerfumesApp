package cl.duoc.rinconperfumes.viewmodel

import android.graphics.Bitmap
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.rinconperfumes.api.RetrofitProvider
import cl.duoc.rinconperfumes.model.QrResponse
import cl.duoc.rinconperfumes.model.QrScanData
import cl.duoc.rinconperfumes.model.ValidarQrRequest
import com.google.gson.Gson
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import cl.duoc.rinconperfumes.api.ApiService

/**
 * Estado de la UI del QR
 */
data class QrUiState(
    val isLoading: Boolean = false,
    val qrResponse: QrResponse? = null,
    val qrBitmap: Bitmap? = null,
    val validacionResultado: ValidacionResultado? = null,
    val error: String? = null,
    val mensajeExito: String? = null,
    // Para el escáner
    val escaneando: Boolean = false,
    val codigoEscaneado: String? = null
)

/**
 * Resultado de validación de QR
 */
data class ValidacionResultado(
    val esValido: Boolean,
    val mensaje: String,
    val pedidoId: Long? = null,
    val nombreCliente: String? = null,
    val yaRetirado: Boolean = false
)

/**
 * ViewModel para gestión de códigos QR
 */
class QrViewModel : ViewModel() {

    private val api: ApiService = RetrofitProvider.create()
    private val gson = Gson()
    
    private val _uiState = MutableStateFlow(QrUiState())
    val uiState: StateFlow<QrUiState> = _uiState.asStateFlow()
    
    /**
     * Genera QR para un pedido (llama al backend)
     */
    fun generarQrParaPedido(pedidoId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val response = api.generarQr(pedidoId)
                
                if (response.isSuccessful && response.body() != null) {
                    val qrResponse = response.body()!!
                    val bitmap = qrResponse.qrCodeBase64?.let { decodificarBase64ABitmap(it) }
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        qrResponse = qrResponse,
                        qrBitmap = bitmap,
                        mensajeExito = "QR generado correctamente"
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Error al generar QR: ${response.message()}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error de conexión: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Obtiene QR existente de un pedido
     */
    fun obtenerQrPedido(pedidoId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val response = api.obtenerQrPedido(pedidoId)
                
                if (response.isSuccessful && response.body() != null) {
                    val qrResponse = response.body()!!
                    val bitmap = qrResponse.qrCodeBase64?.let { decodificarBase64ABitmap(it) }
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        qrResponse = qrResponse,
                        qrBitmap = bitmap
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "QR no encontrado"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Valida código de retiro (entrada manual o escaneado)
     */
    fun validarCodigoRetiro(codigo: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true, 
                error = null,
                validacionResultado = null
            )
            
            try {
                val response = api.validarCodigoRetiro(ValidarQrRequest(codigo))
                
                if (response.isSuccessful && response.body() != null) {
                    val qrResponse = response.body()!!
                    
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        qrResponse = qrResponse,
                        validacionResultado = ValidacionResultado(
                            esValido = true,
                            mensaje = qrResponse.mensaje ?: "Código válido",
                            pedidoId = qrResponse.pedidoId,
                            nombreCliente = qrResponse.nombreCliente,
                            yaRetirado = qrResponse.retirado
                        )
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        validacionResultado = ValidacionResultado(
                            esValido = false,
                            mensaje = "Código inválido o no encontrado"
                        )
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    validacionResultado = ValidacionResultado(
                        esValido = false,
                        mensaje = "Error: ${e.message}"
                    )
                )
            }
        }
    }
    
    /**
     * Procesa el contenido escaneado del QR
     */
    fun procesarQrEscaneado(contenidoQr: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                escaneando = false,
                codigoEscaneado = contenidoQr,
                isLoading = true
            )
            
            try {
                // Intentar parsear como JSON
                val qrData = gson.fromJson(contenidoQr, QrScanData::class.java)
                
                if (qrData.tipo == "RETIRO_RINCON_PERFUMES" && qrData.codigo != null) {
                    // Es un QR válido de Rincón Perfumes
                    val response = api.validarQrEscaneado(qrData)
                    
                    if (response.isSuccessful && response.body() != null) {
                        val qrResponse = response.body()!!
                        
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            qrResponse = qrResponse,
                            validacionResultado = ValidacionResultado(
                                esValido = true,
                                mensaje = qrResponse.mensaje ?: "QR validado correctamente",
                                pedidoId = qrResponse.pedidoId,
                                nombreCliente = qrResponse.nombreCliente,
                                yaRetirado = qrResponse.retirado
                            )
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            validacionResultado = ValidacionResultado(
                                esValido = false,
                                mensaje = "Error al validar QR"
                            )
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        validacionResultado = ValidacionResultado(
                            esValido = false,
                            mensaje = "Este QR no es de Rincón Perfumes"
                        )
                    )
                }
            } catch (e: Exception) {
                // Si falla el parseo JSON, intentar como código directo
                if (contenidoQr.startsWith("RP-")) {
                    validarCodigoRetiro(contenidoQr)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        validacionResultado = ValidacionResultado(
                            esValido = false,
                            mensaje = "QR no reconocido"
                        )
                    )
                }
            }
        }
    }
    
    /**
     * Reenvía el QR por email
     */
    fun reenviarQrPorEmail(pedidoId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val response = api.reenviarQr(pedidoId)
                
                if (response.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        mensajeExito = "QR enviado a tu correo electrónico"
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Error al enviar correo"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Error: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Obtiene URL de WhatsApp
     */
    fun obtenerUrlWhatsApp(pedidoId: Long, onSuccess: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val response = api.obtenerUrlWhatsApp(pedidoId)
                
                if (response.isSuccessful && response.body() != null) {
                    response.body()!!.whatsappUrl?.let { url ->
                        onSuccess(url)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Error al generar link de WhatsApp"
                )
            }
        }
    }
    
    /**
     * Genera QR localmente (sin backend) para mostrar rápido
     */
    fun generarQrLocal(contenido: String, ancho: Int = 300, alto: Int = 300): Bitmap? {
        return try {
            val hints = mapOf(
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.MARGIN to 2
            )
            
            val bitMatrix = QRCodeWriter().encode(
                contenido,
                BarcodeFormat.QR_CODE,
                ancho,
                alto,
                hints
            )
            
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
            
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(
                        x, y,
                        if (bitMatrix[x, y]) android.graphics.Color.BLACK 
                        else android.graphics.Color.WHITE
                    )
                }
            }
            
            bitmap
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Decodifica Base64 a Bitmap
     */
    private fun decodificarBase64ABitmap(base64: String): Bitmap? {
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Inicia modo escaneo
     */
    fun iniciarEscaneo() {
        _uiState.value = _uiState.value.copy(
            escaneando = true,
            validacionResultado = null,
            codigoEscaneado = null
        )
    }
    
    /**
     * Detiene modo escaneo
     */
    fun detenerEscaneo() {
        _uiState.value = _uiState.value.copy(escaneando = false)
    }
    
    /**
     * Limpia mensajes
     */
    fun limpiarMensajes() {
        _uiState.value = _uiState.value.copy(
            error = null,
            mensajeExito = null
        )
    }
    
    /**
     * Limpia resultado de validación
     */
    fun limpiarValidacion() {
        _uiState.value = _uiState.value.copy(
            validacionResultado = null,
            codigoEscaneado = null
        )
    }
    
    /**
     * Reset completo
     */
    fun resetear() {
        _uiState.value = QrUiState()
    }
}
