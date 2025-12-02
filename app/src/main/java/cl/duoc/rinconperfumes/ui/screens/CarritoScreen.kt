package cl.duoc.rinconperfumes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import cl.duoc.rinconperfumes.ui.components.EmptyState
import cl.duoc.rinconperfumes.ui.components.LoadingIndicator
import cl.duoc.rinconperfumes.ui.theme.*
import cl.duoc.rinconperfumes.viewmodel.CarritoItemUI
import cl.duoc.rinconperfumes.viewmodel.CarritoUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarritoScreen(
    carritoState: CarritoUiState,
    isLoggedIn: Boolean,
    onNavigateBack: () -> Unit,
    onActualizarCantidad: (Long, Int) -> Unit,
    onEliminarItem: (Long) -> Unit,
    onVaciarCarrito: () -> Unit,
    onIrACatalogo: () -> Unit,
    onProcederCheckout: () -> Unit,
    onIrALogin: () -> Unit,
    formatearPrecio: (Double) -> String,
    modifier: Modifier = Modifier
) {
    var mostrarDialogoVaciar by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Mi Carrito",
                            fontWeight = FontWeight.Bold
                        )
                        if (carritoState.cantidadTotal > 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Badge(containerColor = GoldPrimary) {
                                Text(
                                    text = carritoState.cantidadTotal.toString(),
                                    color = Color.White
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                actions = {
                    if (!carritoState.estaVacio) {
                        IconButton(onClick = { mostrarDialogoVaciar = true }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Vaciar carrito",
                                tint = Error
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CreamBackground
                )
            )
        },
        bottomBar = {
            if (!carritoState.estaVacio) {
                ResumenCompraBar(
                    subtotal = formatearPrecio(carritoState.subtotal),
                    iva = formatearPrecio(carritoState.iva),
                    total = formatearPrecio(carritoState.total),
                    isLoggedIn = isLoggedIn,
                    onProcederCheckout = onProcederCheckout,
                    onIrALogin = onIrALogin
                )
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
                carritoState.isLoading -> {
                    LoadingIndicator(mensaje = "Cargando carrito...")
                }
                carritoState.estaVacio -> {
                    EmptyState(
                        icon = Icons.Default.ShoppingCart,
                        titulo = "Tu carrito está vacío",
                        mensaje = "Explora nuestro catálogo y encuentra tu fragancia perfecta",
                        accionTexto = "Ver Catálogo",
                        onAccion = onIrACatalogo
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = carritoState.items,
                            key = { it.id }
                        ) { item ->
                            CarritoItemCard(
                                item = item,
                                onActualizarCantidad = { nuevaCantidad ->
                                    onActualizarCantidad(item.id, nuevaCantidad)
                                },
                                onEliminar = { onEliminarItem(item.id) }
                            )
                        }

                        // Espacio para el resumen
                        item {
                            Spacer(modifier = Modifier.height(100.dp))
                        }
                    }
                }
            }

            // Snackbar de error
            if (carritoState.error != null) {
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    containerColor = Error,
                    contentColor = Color.White
                ) {
                    Text(carritoState.error)
                }
            }

            // Snackbar de éxito
            if (carritoState.mensajeExito != null) {
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    containerColor = Success,
                    contentColor = Color.White
                ) {
                    Text(carritoState.mensajeExito)
                }
            }
        }
    }

    // Diálogo confirmar vaciar carrito
    if (mostrarDialogoVaciar) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoVaciar = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = Warning
                )
            },
            title = { Text("¿Vaciar carrito?") },
            text = { Text("Se eliminarán todos los productos del carrito. Esta acción no se puede deshacer.") },
            confirmButton = {
                Button(
                    onClick = {
                        onVaciarCarrito()
                        mostrarDialogoVaciar = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Error)
                ) {
                    Text("Vaciar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoVaciar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

/**
 * Card de item del carrito
 */
@Composable
private fun CarritoItemCard(
    item: CarritoItemUI,
    onActualizarCantidad: (Int) -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Imagen del producto
            AsyncImage(
                model = item.producto.imagenUrlSegura(),
                contentDescription = item.producto.nombreProducto,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CreamBackground),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Información del producto
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Nombre y botón eliminar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.producto.nombreProducto,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = item.producto.marca.nombreMarca,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = onEliminar,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Eliminar",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Precio unitario
                Text(
                    text = item.producto.precioFormateado(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Cantidad y subtotal
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Selector de cantidad
                    CantidadSelector(
                        cantidad = item.cantidad,
                        onCambiar = onActualizarCantidad,
                        maxStock = item.producto.stock
                    )

                    // Subtotal
                    Text(
                        text = item.subtotalFormateado(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                }
            }
        }
    }
}

/**
 * Selector de cantidad con botones +/-
 */
@Composable
private fun CantidadSelector(
    cantidad: Int,
    onCambiar: (Int) -> Unit,
    maxStock: Int
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Botón menos
        FilledIconButton(
            onClick = { if (cantidad > 1) onCambiar(cantidad - 1) },
            enabled = cantidad > 1,
            modifier = Modifier.size(32.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = GoldPrimary.copy(alpha = 0.1f),
                contentColor = GoldPrimary,
                disabledContainerColor = BorderLight,
                disabledContentColor = TextLight
            )
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "Disminuir",
                modifier = Modifier.size(16.dp)
            )
        }

        // Cantidad
        Text(
            text = cantidad.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary,
            modifier = Modifier.widthIn(min = 32.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        // Botón más
        FilledIconButton(
            onClick = { if (cantidad < maxStock) onCambiar(cantidad + 1) },
            enabled = cantidad < maxStock,
            modifier = Modifier.size(32.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = GoldPrimary.copy(alpha = 0.1f),
                contentColor = GoldPrimary,
                disabledContainerColor = BorderLight,
                disabledContentColor = TextLight
            )
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Aumentar",
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Barra inferior con resumen de compra
 */
@Composable
private fun ResumenCompraBar(
    subtotal: String,
    iva: String,
    total: String,
    isLoggedIn: Boolean,
    onProcederCheckout: () -> Unit,
    onIrALogin: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shadowElevation = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Detalles del resumen
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Subtotal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = subtotal,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "IVA (19%)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = iva,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            HorizontalDivider(color = BorderLight)

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = total,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = GoldPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botón de checkout
            if (isLoggedIn) {
                Button(
                    onClick = onProcederCheckout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.ShoppingCartCheckout,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Proceder al Pago",
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                // Mensaje para iniciar sesión
                OutlinedButton(
                    onClick = onIrALogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = GoldPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Login,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Inicia sesión para comprar",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
