package cl.duoc.rinconperfumes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.rinconperfumes.model.*
import cl.duoc.rinconperfumes.ui.components.EmptyState
import cl.duoc.rinconperfumes.ui.components.LoadingIndicator
import cl.duoc.rinconperfumes.ui.components.ProductCard
import cl.duoc.rinconperfumes.ui.theme.*
import cl.duoc.rinconperfumes.viewmodel.ProductoUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogoScreen(
    productoState: ProductoUiState,
    productosEnCarrito: List<Long>,
    onProductoClick: (Producto) -> Unit,
    onAgregarCarrito: (Producto) -> Unit,
    onBuscar: (String) -> Unit,
    onFiltrarMarca: (Marca?) -> Unit,
    onFiltrarCategoria: (Categoria?) -> Unit,
    onFiltrarGenero: (Genero?) -> Unit,
    onLimpiarFiltros: () -> Unit,
    onPaginaAnterior: () -> Unit,
    onPaginaSiguiente: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mostrarFiltros by remember { mutableStateOf(false) }
    var textoBusqueda by remember { mutableStateOf(productoState.filtroBusqueda) }

    // Bottom Sheet para filtros
    val sheetState = rememberModalBottomSheetState()

    Scaffold(
        topBar = {
            // Barra de búsqueda
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = CreamBackground,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    // Título
                    Text(
                        text = "Catálogo",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Barra de búsqueda
                    OutlinedTextField(
                        value = textoBusqueda,
                        onValueChange = {
                            textoBusqueda = it
                            onBuscar(it)
                        },
                        placeholder = { Text("Buscar perfumes...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = GoldPrimary
                            )
                        },
                        trailingIcon = {
                            if (textoBusqueda.isNotEmpty()) {
                                IconButton(onClick = {
                                    textoBusqueda = ""
                                    onBuscar("")
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Limpiar",
                                        tint = TextSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = BorderLight,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Chips de filtro y botón
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Contador de resultados
                        Text(
                            text = "${productoState.productos.size} productos",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        // Botón de filtros
                        FilledTonalButton(
                            onClick = { mostrarFiltros = true },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = if (hayFiltrosActivos(productoState)) 
                                    GoldPrimary.copy(alpha = 0.2f) else Color.White
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterList,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Filtros",
                                color = GoldPrimary
                            )
                            if (hayFiltrosActivos(productoState)) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Badge(
                                    containerColor = GoldPrimary
                                ) {
                                    Text(
                                        text = contarFiltrosActivos(productoState).toString(),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Chips de filtros activos
                    if (hayFiltrosActivos(productoState)) {
                        Spacer(modifier = Modifier.height(8.dp))
                        FiltrosActivosChips(
                            productoState = productoState,
                            onRemoveMarca = { onFiltrarMarca(null) },
                            onRemoveCategoria = { onFiltrarCategoria(null) },
                            onRemoveGenero = { onFiltrarGenero(null) },
                            onLimpiarTodos = onLimpiarFiltros
                        )
                    }
                }
            }
        },
        containerColor = CreamBackground
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                productoState.isLoading -> {
                    LoadingIndicator(mensaje = "Cargando productos...")
                }
                productoState.productosFiltrados.isEmpty() -> {
                    EmptyState(
                        icon = Icons.Default.SearchOff,
                        titulo = "No se encontraron productos",
                        mensaje = "Intenta con otros filtros o términos de búsqueda",
                        accionTexto = "Limpiar filtros",
                        onAccion = onLimpiarFiltros
                    )
                }
                else -> {
                    Column(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Grid de productos
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(productoState.productosFiltrados) { producto ->
                                ProductCard(
                                    producto = producto,
                                    onProductoClick = onProductoClick,
                                    onAgregarCarrito = onAgregarCarrito,
                                    enCarrito = productosEnCarrito.contains(producto.idProducto)
                                )
                            }
                        }

                        // Paginación
                        if (productoState.totalPaginas > 1) {
                            PaginacionBar(
                                paginaActual = productoState.paginaActual,
                                totalPaginas = productoState.totalPaginas,
                                onAnterior = onPaginaAnterior,
                                onSiguiente = onPaginaSiguiente
                            )
                        }
                    }
                }
            }
        }
    }

    // Bottom Sheet de Filtros
    if (mostrarFiltros) {
        ModalBottomSheet(
            onDismissRequest = { mostrarFiltros = false },
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            FiltrosContent(
                productoState = productoState,
                onFiltrarMarca = {
                    onFiltrarMarca(it)
                    mostrarFiltros = false
                },
                onFiltrarCategoria = {
                    onFiltrarCategoria(it)
                    mostrarFiltros = false
                },
                onFiltrarGenero = {
                    onFiltrarGenero(it)
                    mostrarFiltros = false
                },
                onLimpiarFiltros = {
                    onLimpiarFiltros()
                    mostrarFiltros = false
                }
            )
        }
    }
}

/**
 * Contenido del Bottom Sheet de filtros
 */
@Composable
private fun FiltrosContent(
    productoState: ProductoUiState,
    onFiltrarMarca: (Marca?) -> Unit,
    onFiltrarCategoria: (Categoria?) -> Unit,
    onFiltrarGenero: (Genero?) -> Unit,
    onLimpiarFiltros: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Filtros",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            TextButton(onClick = onLimpiarFiltros) {
                Text("Limpiar todo", color = Error)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Filtro por Marca
        FiltroSeccion(
            titulo = "Marca",
            opciones = productoState.marcas.map { it.nombreMarca },
            seleccionado = productoState.filtroMarca?.nombreMarca,
            onSeleccionar = { nombre ->
                val marca = if (nombre == null) null 
                    else productoState.marcas.find { it.nombreMarca == nombre }
                onFiltrarMarca(marca)
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Filtro por Categoría
        FiltroSeccion(
            titulo = "Categoría",
            opciones = productoState.categorias.map { it.nombreCategoria },
            seleccionado = productoState.filtroCategoria?.nombreCategoria,
            onSeleccionar = { nombre ->
                val categoria = if (nombre == null) null 
                    else productoState.categorias.find { it.nombreCategoria == nombre }
                onFiltrarCategoria(categoria)
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Filtro por Género
        FiltroSeccion(
            titulo = "Género",
            opciones = productoState.generos.map { it.nombreGenero },
            seleccionado = productoState.filtroGenero?.nombreGenero,
            onSeleccionar = { nombre ->
                val genero = if (nombre == null) null 
                    else productoState.generos.find { it.nombreGenero == nombre }
                onFiltrarGenero(genero)
            }
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

/**
 * Sección de filtro con chips
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FiltroSeccion(
    titulo: String,
    opciones: List<String>,
    seleccionado: String?,
    onSeleccionar: (String?) -> Unit
) {
    Column {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            opciones.forEach { opcion ->
                FilterChip(
                    selected = opcion == seleccionado,
                    onClick = {
                        onSeleccionar(if (opcion == seleccionado) null else opcion)
                    },
                    label = { Text(opcion) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GoldPrimary,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
    }
}

/**
 * Chips de filtros activos
 */
@Composable
private fun FiltrosActivosChips(
    productoState: ProductoUiState,
    onRemoveMarca: () -> Unit,
    onRemoveCategoria: () -> Unit,
    onRemoveGenero: () -> Unit,
    onLimpiarTodos: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        productoState.filtroMarca?.let { marca ->
            InputChip(
                selected = true,
                onClick = onRemoveMarca,
                label = { Text(marca.nombreMarca) },
                trailingIcon = {
                    Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                },
                colors = InputChipDefaults.inputChipColors(
                    selectedContainerColor = GoldPrimary.copy(alpha = 0.2f)
                )
            )
        }
        productoState.filtroCategoria?.let { categoria ->
            InputChip(
                selected = true,
                onClick = onRemoveCategoria,
                label = { Text(categoria.nombreCategoria) },
                trailingIcon = {
                    Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                },
                colors = InputChipDefaults.inputChipColors(
                    selectedContainerColor = GoldPrimary.copy(alpha = 0.2f)
                )
            )
        }
        productoState.filtroGenero?.let { genero ->
            InputChip(
                selected = true,
                onClick = onRemoveGenero,
                label = { Text(genero.nombreGenero) },
                trailingIcon = {
                    Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp))
                },
                colors = InputChipDefaults.inputChipColors(
                    selectedContainerColor = GoldPrimary.copy(alpha = 0.2f)
                )
            )
        }
    }
}

/**
 * Barra de paginación
 */
@Composable
private fun PaginacionBar(
    paginaActual: Int,
    totalPaginas: Int,
    onAnterior: () -> Unit,
    onSiguiente: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onAnterior,
                enabled = paginaActual > 1
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Anterior",
                    tint = if (paginaActual > 1) GoldPrimary else TextLight
                )
            }

            Text(
                text = "Página $paginaActual de $totalPaginas",
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            IconButton(
                onClick = onSiguiente,
                enabled = paginaActual < totalPaginas
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Siguiente",
                    tint = if (paginaActual < totalPaginas) GoldPrimary else TextLight
                )
            }
        }
    }
}

// Helpers
private fun hayFiltrosActivos(state: ProductoUiState): Boolean {
    return state.filtroMarca != null || 
           state.filtroCategoria != null || 
           state.filtroGenero != null
}

private fun contarFiltrosActivos(state: ProductoUiState): Int {
    var count = 0
    if (state.filtroMarca != null) count++
    if (state.filtroCategoria != null) count++
    if (state.filtroGenero != null) count++
    return count
}
