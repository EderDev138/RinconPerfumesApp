package cl.duoc.rinconperfumes.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.rinconperfumes.api.ApiService
import cl.duoc.rinconperfumes.api.RetrofitProvider
import cl.duoc.rinconperfumes.api.safeApiCall
import cl.duoc.rinconperfumes.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

/**
 * Estado de la UI para pedidos
 */
data class PedidoUiState(
    val isLoading: Boolean = false,
    val pedidos: List<Pedido> = emptyList(),
    val pedidoSeleccionado: Pedido? = null,
    val detallesPedido: List<DetallePedido> = emptyList(),
    val error: String? = null,
    val mensajeExito: String? = null,
    
    // Checkout
    val checkoutEnProceso: Boolean = false,
    val pedidoCreado: Pedido? = null,
    val checkoutCompletado: Boolean = false
)

/**
 * Estado del formulario de checkout
 */
data class CheckoutFormState(
    val direccion: String = "",
    val comuna: String = "",
    val region: String = "",
    val notas: String = "",
    val usarDireccionPerfil: Boolean = true
)

/**
 * ViewModel para manejar pedidos y checkout
 */
class PedidoViewModel(application: Application) : AndroidViewModel(application) {

    private val api: ApiService = RetrofitProvider.create()

    private val _uiState = MutableStateFlow(PedidoUiState())
    val uiState: StateFlow<PedidoUiState> = _uiState.asStateFlow()

    private val _checkoutForm = MutableStateFlow(CheckoutFormState())
    val checkoutForm: StateFlow<CheckoutFormState> = _checkoutForm.asStateFlow()

    /**
     * Carga los pedidos del cliente
     */
    fun cargarPedidos(clienteId: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val result = safeApiCall { api.obtenerPedidosPorCliente(clienteId) }

            result.onSuccess { pedidos ->
                // Ordenar por fecha descendente
                val pedidosOrdenados = pedidos.sortedByDescending { it.fechaPedido }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        pedidos = pedidosOrdenados
                    )
                }
            }.onError { msg ->
                _uiState.update { it.copy(isLoading = false, error = msg) }
            }
        }
    }

    /**
     * Carga los detalles de un pedido específico
     */
    fun cargarDetallesPedido(pedido: Pedido) {
        viewModelScope.launch {
            _uiState.update { 
                it.copy(
                    isLoading = true, 
                    pedidoSeleccionado = pedido,
                    detallesPedido = emptyList()
                ) 
            }

            val result = safeApiCall { api.obtenerDetallesPorPedido(pedido.id) }

            result.onSuccess { detalles ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        detallesPedido = detalles
                    )
                }
            }.onError { msg ->
                _uiState.update { it.copy(isLoading = false, error = msg) }
            }
        }
    }

    /**
     * Cierra el detalle del pedido
     */
    fun cerrarDetallePedido() {
        _uiState.update { 
            it.copy(
                pedidoSeleccionado = null,
                detallesPedido = emptyList()
            )
        }
    }

    /**
     * Actualiza el formulario de checkout
     */
    fun actualizarFormCheckout(
        direccion: String? = null,
        comuna: String? = null,
        region: String? = null,
        notas: String? = null,
        usarDireccionPerfil: Boolean? = null
    ) {
        _checkoutForm.update { form ->
            form.copy(
                direccion = direccion ?: form.direccion,
                comuna = comuna ?: form.comuna,
                region = region ?: form.region,
                notas = notas ?: form.notas,
                usarDireccionPerfil = usarDireccionPerfil ?: form.usarDireccionPerfil
            )
        }
    }

    /**
     * Inicializa el formulario con datos del cliente
     */
    fun inicializarFormConCliente(cliente: Cliente?) {
        cliente?.let {
            _checkoutForm.update { form ->
                form.copy(
                    direccion = it.direccion ?: "",
                    comuna = it.comuna ?: "",
                    region = it.region ?: ""
                )
            }
        }
    }

    /**
     * Realiza el checkout creando el pedido y sus detalles
     */
    fun realizarCheckout(
        clienteId: Long,
        items: List<CarritoItemUI>,
        subtotal: Double,
        iva: Double,
        total: Double,
        onSuccess: (Long) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(checkoutEnProceso = true, error = null) }

            try {
                val form = _checkoutForm.value
                val fechaActual = obtenerFechaActual()

                // 1. Crear el pedido
                val pedidoRequest = PedidoRequest(
                    cliente = ClienteRef(clienteId),
                    fechaPedido = fechaActual,
                    subtotal = subtotal,
                    descuento = 0.0,
                    iva = iva,
                    total = total,
                    estado = EstadoPedido.PENDIENTE,
                    direccionEnvio = form.direccion,
                    comunaEnvio = form.comuna,
                    regionEnvio = form.region,
                    numeroSeguimiento = ""
                )

                val pedidoResult = safeApiCall { api.crearPedido(pedidoRequest) }

                pedidoResult.onSuccess { pedidoCreado ->
                    // 2. Crear los detalles del pedido
                    var todosExitosos = true
                    
                    for (item in items) {
                        val detalleRequest = DetallePedidoRequest(
                            pedido = PedidoRef(pedidoCreado.id),
                            producto = ProductoRef(item.producto.idProducto),
                            cantidad = item.cantidad,
                            precioUnitario = item.producto.precio,
                            subtotal = item.subtotal,
                            descuentoAplicado = 0.0
                        )

                        val detalleResult = safeApiCall { api.crearDetallePedido(detalleRequest) }
                        
                        if (detalleResult.isError) {
                            todosExitosos = false
                        }
                    }

                    if (todosExitosos) {
                        _uiState.update {
                            it.copy(
                                checkoutEnProceso = false,
                                pedidoCreado = pedidoCreado,
                                checkoutCompletado = true,
                                mensajeExito = "¡Pedido #${pedidoCreado.id} creado exitosamente!"
                            )
                        }
                        onSuccess(pedidoCreado.id)
                    } else {
                        _uiState.update {
                            it.copy(
                                checkoutEnProceso = false,
                                error = "Error al crear algunos detalles del pedido"
                            )
                        }
                    }
                }.onError { msg ->
                    _uiState.update {
                        it.copy(
                            checkoutEnProceso = false,
                            error = "Error al crear el pedido: $msg"
                        )
                    }
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        checkoutEnProceso = false,
                        error = e.message ?: "Error desconocido"
                    )
                }
            }
        }
    }

    /**
     * Resetea el estado del checkout
     */
    fun resetearCheckout() {
        _uiState.update {
            it.copy(
                checkoutEnProceso = false,
                pedidoCreado = null,
                checkoutCompletado = false
            )
        }
        _checkoutForm.value = CheckoutFormState()
    }

    /**
     * Limpia el error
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

    /**
     * Obtiene la fecha actual en formato ISO
     */
    private fun obtenerFechaActual(): String {
        val formato = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        return formato.format(Date())
    }

    /**
     * Formatea un valor como moneda chilena
     */
    fun formatearPrecio(valor: Double): String {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        return formato.format(valor)
    }

    /**
     * Formatea fecha para mostrar
     */
    fun formatearFecha(fechaISO: String): String {
        return try {
            val formatoEntrada = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val formatoSalida = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val fecha = formatoEntrada.parse(fechaISO)
            formatoSalida.format(fecha!!)
        } catch (e: Exception) {
            fechaISO.take(10)
        }
    }

    /**
     * Obtiene el color del estado del pedido
     */
    fun obtenerColorEstado(estado: String): EstadoInfo {
        return when (estado.uppercase()) {
            EstadoPedido.PENDIENTE -> EstadoInfo("Pendiente", EstadoTipo.WARNING)
            EstadoPedido.PAGADO -> EstadoInfo("Pagado", EstadoTipo.INFO)
            EstadoPedido.ENVIADO -> EstadoInfo("Enviado", EstadoTipo.INFO)
            EstadoPedido.ENTREGADO -> EstadoInfo("Entregado", EstadoTipo.SUCCESS)
            EstadoPedido.CANCELADO -> EstadoInfo("Cancelado", EstadoTipo.ERROR)
            else -> EstadoInfo(estado, EstadoTipo.DEFAULT)
        }
    }
}

/**
 * Información del estado para la UI
 */
data class EstadoInfo(
    val texto: String,
    val tipo: EstadoTipo
)

enum class EstadoTipo {
    SUCCESS, ERROR, WARNING, INFO, DEFAULT
}
