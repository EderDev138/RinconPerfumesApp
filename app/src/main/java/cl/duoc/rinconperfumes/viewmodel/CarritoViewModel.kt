package cl.duoc.rinconperfumes.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.rinconperfumes.api.ApiService
import cl.duoc.rinconperfumes.api.RetrofitProvider
import cl.duoc.rinconperfumes.api.safeApiCall
import cl.duoc.rinconperfumes.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

/**
 * Estado de la UI para el carrito
 */
data class CarritoUiState(
    val isLoading: Boolean = false,
    val items: List<CarritoItemUI> = emptyList(),
    val subtotal: Double = 0.0,
    val iva: Double = 0.0,
    val total: Double = 0.0,
    val cantidadTotal: Int = 0,
    val estaVacio: Boolean = true,
    val error: String? = null,
    val mensajeExito: String? = null,
    val checkoutEnProceso: Boolean = false
)

/**
 * Representación unificada de item de carrito para la UI
 */
data class CarritoItemUI(
    val id: Long,
    val producto: Producto,
    val cantidad: Int,
    val subtotal: Double
) {
    fun subtotalFormateado(): String {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        return formato.format(subtotal)
    }
}

/**
 * ViewModel para manejar el carrito de compras
 * Implementa lógica híbrida: local para invitados, backend para usuarios logueados
 */
class CarritoViewModel(application: Application) : AndroidViewModel(application) {

    private val api: ApiService = RetrofitProvider.create()
    private val gson = Gson()
    
    // SharedPreferences para carrito local (invitados)
    private val prefs = application.getSharedPreferences("carrito_local", Context.MODE_PRIVATE)
    private val CARRITO_KEY = "guest_cart"

    private val _uiState = MutableStateFlow(CarritoUiState())
    val uiState: StateFlow<CarritoUiState> = _uiState.asStateFlow()

    // IDs de productos en el carrito (para marcar en catálogo)
    val productosEnCarrito: StateFlow<List<Long>> = _uiState.map { state ->
        state.items.map { it.producto.idProducto }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    /**
     * Carga el carrito según el estado de autenticación
     */
    fun cargarCarrito(clienteId: Long?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            if (clienteId != null) {
                // Usuario logueado: cargar del backend
                cargarCarritoBackend(clienteId)
            } else {
                // Invitado: cargar del almacenamiento local
                cargarCarritoLocal()
            }
        }
    }

    /**
     * Carga el carrito desde el backend
     */
    private suspend fun cargarCarritoBackend(clienteId: Long) {
        val result = safeApiCall { api.obtenerCarritoPorCliente(clienteId) }

        result.onSuccess { items ->
            val itemsUI = items.filter { it.activo }.map { item ->
                CarritoItemUI(
                    id = item.id,
                    producto = item.producto,
                    cantidad = item.cantidad,
                    subtotal = item.subtotal()
                )
            }
            actualizarEstado(itemsUI)
        }.onError { msg ->
            _uiState.update { it.copy(isLoading = false, error = msg) }
        }
    }

    /**
     * Carga el carrito desde almacenamiento local
     */
    private fun cargarCarritoLocal() {
        try {
            val json = prefs.getString(CARRITO_KEY, null)
            if (json != null) {
                val type = object : TypeToken<List<CarritoItemLocal>>() {}.type
                val itemsLocal: List<CarritoItemLocal> = gson.fromJson(json, type)
                
                val itemsUI = itemsLocal.map { item ->
                    CarritoItemUI(
                        id = item.id,
                        producto = item.producto,
                        cantidad = item.cantidad,
                        subtotal = item.subtotal()
                    )
                }
                actualizarEstado(itemsUI)
            } else {
                actualizarEstado(emptyList())
            }
        } catch (e: Exception) {
            actualizarEstado(emptyList())
        }
    }

    /**
     * Guarda el carrito local
     */
    private fun guardarCarritoLocal(items: List<CarritoItemUI>) {
        val itemsLocal = items.map { item ->
            CarritoItemLocal(
                id = item.id,
                producto = item.producto,
                cantidad = item.cantidad
            )
        }
        val json = gson.toJson(itemsLocal)
        prefs.edit().putString(CARRITO_KEY, json).apply()
    }

    /**
     * Actualiza el estado del carrito con cálculos
     */
    private fun actualizarEstado(items: List<CarritoItemUI>) {
        val subtotal = items.sumOf { it.subtotal }
        val iva = subtotal * 0.19
        val total = subtotal + iva
        val cantidad = items.sumOf { it.cantidad }

        _uiState.update {
            it.copy(
                isLoading = false,
                items = items,
                subtotal = subtotal,
                iva = iva,
                total = total,
                cantidadTotal = cantidad,
                estaVacio = items.isEmpty()
            )
        }
    }

    /**
     * Agrega un producto al carrito
     */
    fun agregarProducto(producto: Producto, clienteId: Long?, cantidad: Int = 1) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            if (clienteId != null) {
                // Usuario logueado: agregar via API
                agregarProductoBackend(producto, clienteId, cantidad)
            } else {
                // Invitado: agregar localmente
                agregarProductoLocal(producto, cantidad)
            }
        }
    }

    /**
     * Agrega producto via backend
     */
    private suspend fun agregarProductoBackend(producto: Producto, clienteId: Long, cantidad: Int) {
        val request = CarritoRequest(
            cliente = ClienteRef(clienteId),
            producto = ProductoRef(producto.idProducto),
            cantidad = cantidad
        )

        val result = safeApiCall { api.agregarAlCarrito(request) }

        result.onSuccess {
            _uiState.update { it.copy(mensajeExito = "Producto agregado al carrito") }
            cargarCarritoBackend(clienteId)
        }.onError { msg ->
            _uiState.update { it.copy(isLoading = false, error = msg) }
        }
    }

    /**
     * Agrega producto localmente
     */
    private fun agregarProductoLocal(producto: Producto, cantidad: Int) {
        val itemsActuales = _uiState.value.items.toMutableList()
        
        // Buscar si ya existe
        val indiceExistente = itemsActuales.indexOfFirst { 
            it.producto.idProducto == producto.idProducto 
        }

        if (indiceExistente >= 0) {
            // Actualizar cantidad
            val itemExistente = itemsActuales[indiceExistente]
            val nuevaCantidad = itemExistente.cantidad + cantidad
            itemsActuales[indiceExistente] = itemExistente.copy(
                cantidad = nuevaCantidad,
                subtotal = producto.precio * nuevaCantidad
            )
        } else {
            // Agregar nuevo
            val nuevoItem = CarritoItemUI(
                id = System.currentTimeMillis(),
                producto = producto,
                cantidad = cantidad,
                subtotal = producto.precio * cantidad
            )
            itemsActuales.add(nuevoItem)
        }

        guardarCarritoLocal(itemsActuales)
        actualizarEstado(itemsActuales)
        _uiState.update { it.copy(mensajeExito = "Producto agregado al carrito") }
    }

    /**
     * Actualiza la cantidad de un item
     */
    fun actualizarCantidad(itemId: Long, nuevaCantidad: Int, clienteId: Long?) {
        if (nuevaCantidad <= 0) {
            eliminarItem(itemId, clienteId)
            return
        }

        viewModelScope.launch {
            if (clienteId != null) {
                // Para backend, eliminar y volver a agregar (simplificado)
                // En producción se usaría un endpoint PUT
                cargarCarritoBackend(clienteId)
            } else {
                // Local
                val itemsActuales = _uiState.value.items.toMutableList()
                val indice = itemsActuales.indexOfFirst { it.id == itemId }
                
                if (indice >= 0) {
                    val item = itemsActuales[indice]
                    itemsActuales[indice] = item.copy(
                        cantidad = nuevaCantidad,
                        subtotal = item.producto.precio * nuevaCantidad
                    )
                    guardarCarritoLocal(itemsActuales)
                    actualizarEstado(itemsActuales)
                }
            }
        }
    }

    /**
     * Elimina un item del carrito
     */
    fun eliminarItem(itemId: Long, clienteId: Long?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            if (clienteId != null) {
                // Backend
                val result = safeApiCall { api.eliminarDelCarrito(itemId) }
                result.onSuccess {
                    cargarCarritoBackend(clienteId)
                }.onError { msg ->
                    _uiState.update { it.copy(isLoading = false, error = msg) }
                }
            } else {
                // Local
                val itemsActuales = _uiState.value.items.filter { it.id != itemId }
                guardarCarritoLocal(itemsActuales)
                actualizarEstado(itemsActuales)
            }
        }
    }

    /**
     * Vacía el carrito
     */
    fun vaciarCarrito(clienteId: Long?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            if (clienteId != null) {
                // Backend
                val result = safeApiCall { api.vaciarCarrito(clienteId) }
                result.onSuccess {
                    actualizarEstado(emptyList())
                }.onError { msg ->
                    _uiState.update { it.copy(isLoading = false, error = msg) }
                }
            } else {
                // Local
                prefs.edit().remove(CARRITO_KEY).apply()
                actualizarEstado(emptyList())
            }
        }
    }

    /**
     * Sincroniza el carrito local con el backend después del login
     */
    fun sincronizarCarritoConBackend(clienteId: Long) {
        viewModelScope.launch {
            val itemsLocales = _uiState.value.items
            
            if (itemsLocales.isNotEmpty()) {
                // Migrar items locales al backend
                for (item in itemsLocales) {
                    val request = CarritoRequest(
                        cliente = ClienteRef(clienteId),
                        producto = ProductoRef(item.producto.idProducto),
                        cantidad = item.cantidad
                    )
                    safeApiCall { api.agregarAlCarrito(request) }
                }
                
                // Limpiar carrito local
                prefs.edit().remove(CARRITO_KEY).apply()
            }
            
            // Cargar carrito del backend
            cargarCarritoBackend(clienteId)
        }
    }

    /**
     * Limpia el mensaje de error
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
     * Formatea un valor como moneda chilena
     */
    fun formatearPrecio(valor: Double): String {
        val formato = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        return formato.format(valor)
    }
}
