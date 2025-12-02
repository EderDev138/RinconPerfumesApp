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

/**
 * Estado de la UI para productos
 */
data class ProductoUiState(
    val isLoading: Boolean = false,
    val productos: List<Producto> = emptyList(),
    val productosFiltrados: List<Producto> = emptyList(),
    val productosDestacados: List<Producto> = emptyList(),
    val productoSeleccionado: Producto? = null,
    
    // Catálogos para filtros
    val marcas: List<Marca> = emptyList(),
    val categorias: List<Categoria> = emptyList(),
    val generos: List<Genero> = emptyList(),
    val tiposProducto: List<TipoProducto> = emptyList(),
    
    // Filtros activos
    val filtroMarca: Marca? = null,
    val filtroCategoria: Categoria? = null,
    val filtroGenero: Genero? = null,
    val filtroBusqueda: String = "",
    
    // Paginación
    val paginaActual: Int = 1,
    val productosPorPagina: Int = 8,
    val totalPaginas: Int = 1,
    
    // Estados
    val error: String? = null,
    val catalogosCargados: Boolean = false
)

/**
 * ViewModel para manejar productos y catálogos
 */
class ProductoViewModel(application: Application) : AndroidViewModel(application) {

    private val api: ApiService = RetrofitProvider.create()

    private val _uiState = MutableStateFlow(ProductoUiState())
    val uiState: StateFlow<ProductoUiState> = _uiState.asStateFlow()

    init {
        cargarDatosIniciales()
    }

    /**
     * Carga productos y catálogos al iniciar
     */
    private fun cargarDatosIniciales() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            // Cargar catálogos en paralelo
            launch { cargarMarcas() }
            launch { cargarCategorias() }
            launch { cargarGeneros() }
            launch { cargarTiposProducto() }
            
            // Cargar productos
            cargarProductos()
        }
    }

    /**
     * Carga todos los productos
     */
    fun cargarProductos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val result = safeApiCall { api.obtenerProductos() }

            result.onSuccess { productos ->
                val productosActivos = productos.filter { it.activo }
                val destacados = productosActivos.shuffled().take(6)
                
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        productos = productosActivos,
                        productosDestacados = destacados,
                        catalogosCargados = true
                    )
                }
                aplicarFiltros()
            }.onError { msg ->
                _uiState.update { it.copy(isLoading = false, error = msg) }
            }
        }
    }

    /**
     * Carga las marcas
     */
    private suspend fun cargarMarcas() {
        val result = safeApiCall { api.obtenerMarcas() }
        result.onSuccess { marcas ->
            _uiState.update { it.copy(marcas = marcas) }
        }
    }

    /**
     * Carga las categorías
     */
    private suspend fun cargarCategorias() {
        val result = safeApiCall { api.obtenerCategorias() }
        result.onSuccess { categorias ->
            _uiState.update { it.copy(categorias = categorias) }
        }
    }

    /**
     * Carga los géneros
     */
    private suspend fun cargarGeneros() {
        val result = safeApiCall { api.obtenerGeneros() }
        result.onSuccess { generos ->
            _uiState.update { it.copy(generos = generos) }
        }
    }

    /**
     * Carga los tipos de producto
     */
    private suspend fun cargarTiposProducto() {
        val result = safeApiCall { api.obtenerTiposProducto() }
        result.onSuccess { tipos ->
            _uiState.update { it.copy(tiposProducto = tipos) }
        }
    }

    /**
     * Aplica los filtros actuales a la lista de productos
     */
    private fun aplicarFiltros() {
        val state = _uiState.value
        var filtrados = state.productos

        // Filtrar por marca
        state.filtroMarca?.let { marca ->
            filtrados = filtrados.filter { it.marca.idMarca == marca.idMarca }
        }

        // Filtrar por categoría
        state.filtroCategoria?.let { categoria ->
            filtrados = filtrados.filter { it.categoria.idCategoria == categoria.idCategoria }
        }

        // Filtrar por género
        state.filtroGenero?.let { genero ->
            filtrados = filtrados.filter { it.genero.idGenero == genero.idGenero }
        }

        // Filtrar por búsqueda
        if (state.filtroBusqueda.isNotBlank()) {
            val busqueda = state.filtroBusqueda.lowercase()
            filtrados = filtrados.filter { producto ->
                producto.nombreProducto.lowercase().contains(busqueda) ||
                producto.marca.nombreMarca.lowercase().contains(busqueda) ||
                producto.descripcion?.lowercase()?.contains(busqueda) == true
            }
        }

        // Calcular paginación
        val totalPaginas = maxOf(1, (filtrados.size + state.productosPorPagina - 1) / state.productosPorPagina)
        val paginaActual = minOf(state.paginaActual, totalPaginas)

        // Aplicar paginación
        val inicio = (paginaActual - 1) * state.productosPorPagina
        val fin = minOf(inicio + state.productosPorPagina, filtrados.size)
        val productosPaginados = if (filtrados.isNotEmpty() && inicio < filtrados.size) {
            filtrados.subList(inicio, fin)
        } else {
            emptyList()
        }

        _uiState.update {
            it.copy(
                productosFiltrados = productosPaginados,
                totalPaginas = totalPaginas,
                paginaActual = paginaActual
            )
        }
    }

    /**
     * Filtra por marca
     */
    fun filtrarPorMarca(marca: Marca?) {
        _uiState.update { it.copy(filtroMarca = marca, paginaActual = 1) }
        aplicarFiltros()
    }

    /**
     * Filtra por categoría
     */
    fun filtrarPorCategoria(categoria: Categoria?) {
        _uiState.update { it.copy(filtroCategoria = categoria, paginaActual = 1) }
        aplicarFiltros()
    }

    /**
     * Filtra por género
     */
    fun filtrarPorGenero(genero: Genero?) {
        _uiState.update { it.copy(filtroGenero = genero, paginaActual = 1) }
        aplicarFiltros()
    }

    /**
     * Busca productos por texto
     */
    fun buscar(texto: String) {
        _uiState.update { it.copy(filtroBusqueda = texto, paginaActual = 1) }
        aplicarFiltros()
    }

    /**
     * Limpia todos los filtros
     */
    fun limpiarFiltros() {
        _uiState.update {
            it.copy(
                filtroMarca = null,
                filtroCategoria = null,
                filtroGenero = null,
                filtroBusqueda = "",
                paginaActual = 1
            )
        }
        aplicarFiltros()
    }

    /**
     * Cambia de página
     */
    fun irAPagina(pagina: Int) {
        val totalPaginas = _uiState.value.totalPaginas
        if (pagina in 1..totalPaginas) {
            _uiState.update { it.copy(paginaActual = pagina) }
            aplicarFiltros()
        }
    }

    /**
     * Página siguiente
     */
    fun paginaSiguiente() {
        irAPagina(_uiState.value.paginaActual + 1)
    }

    /**
     * Página anterior
     */
    fun paginaAnterior() {
        irAPagina(_uiState.value.paginaActual - 1)
    }

    /**
     * Selecciona un producto para ver detalle
     */
    fun seleccionarProducto(producto: Producto) {
        _uiState.update { it.copy(productoSeleccionado = producto) }
    }

    /**
     * Cierra el detalle del producto
     */
    fun cerrarDetalle() {
        _uiState.update { it.copy(productoSeleccionado = null) }
    }

    /**
     * Limpia el error
     */
    fun limpiarError() {
        _uiState.update { it.copy(error = null) }
    }

    /**
     * Refresca los productos
     */
    fun refrescar() {
        cargarDatosIniciales()
    }
}
