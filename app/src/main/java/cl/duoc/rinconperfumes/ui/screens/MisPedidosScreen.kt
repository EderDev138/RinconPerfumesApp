package cl.duoc.rinconperfumes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import cl.duoc.rinconperfumes.model.DetallePedido
import cl.duoc.rinconperfumes.model.Pedido
import cl.duoc.rinconperfumes.ui.components.EmptyState
import cl.duoc.rinconperfumes.ui.components.LoadingIndicator
import cl.duoc.rinconperfumes.ui.theme.*
import cl.duoc.rinconperfumes.viewmodel.EstadoInfo
import cl.duoc.rinconperfumes.viewmodel.EstadoTipo
import cl.duoc.rinconperfumes.viewmodel.PedidoUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisPedidosScreen(
    pedidoState: PedidoUiState,
    onRefrescar: () -> Unit,
    onVerDetalle: (Pedido) -> Unit,
    onCerrarDetalle: () -> Unit,
    formatearPrecio: (Double) -> String,
    formatearFecha: (String) -> String,
    obtenerColorEstado: (String) -> EstadoInfo,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mis Pedidos", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onRefrescar) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar",
                            tint = GoldPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CreamBackground
                )
            )
        },
        containerColor = CreamBackground
    ) { paddingValues ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                pedidoState.isLoading && pedidoState.pedidos.isEmpty() -> {
                    LoadingIndicator(mensaje = "Cargando pedidos...")
                }
                pedidoState.pedidos.isEmpty() -> {
                    EmptyState(
                        icon = Icons.Default.Receipt,
                        titulo = "No tienes pedidos",
                        mensaje = "Cuando realices tu primera compra, aparecerá aquí"
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = pedidoState.pedidos,
                            key = { it.id }
                        ) { pedido ->
                            PedidoCard(
                                pedido = pedido,
                                formatearPrecio = formatearPrecio,
                                formatearFecha = formatearFecha,
                                obtenerColorEstado = obtenerColorEstado,
                                onClick = { onVerDetalle(pedido) }
                            )
                        }
                    }
                }
            }

            // Error
            if (pedidoState.error != null) {
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    containerColor = Error,
                    contentColor = Color.White
                ) {
                    Text(pedidoState.error)
                }
            }
        }
    }

    // Bottom Sheet con detalle del pedido
    if (pedidoState.pedidoSeleccionado != null) {
        ModalBottomSheet(
            onDismissRequest = onCerrarDetalle,
            sheetState = sheetState,
            containerColor = Color.White
        ) {
            DetallePedidoContent(
                pedido = pedidoState.pedidoSeleccionado,
                detalles = pedidoState.detallesPedido,
                isLoading = pedidoState.isLoading,
                formatearPrecio = formatearPrecio,
                formatearFecha = formatearFecha,
                obtenerColorEstado = obtenerColorEstado
            )
        }
    }
}

/**
 * Card de pedido
 */
@Composable
private fun PedidoCard(
    pedido: Pedido,
    formatearPrecio: (Double) -> String,
    formatearFecha: (String) -> String,
    obtenerColorEstado: (String) -> EstadoInfo,
    onClick: () -> Unit
) {
    val estadoInfo = obtenerColorEstado(pedido.estado)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header: número y estado
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Receipt,
                        contentDescription = null,
                        tint = GoldPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pedido #${pedido.id}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                EstadoBadge(estadoInfo = estadoInfo)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Fecha
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = formatearFecha(pedido.fechaPedido),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            // Dirección
            if (!pedido.direccionEnvio.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = pedido.direccionEnvioCompleta(),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = BorderLight)
            Spacer(modifier = Modifier.height(12.dp))

            // Total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = formatearPrecio(pedido.total),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = GoldPrimary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Botón ver detalle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onClick) {
                    Text("Ver detalle", color = GoldPrimary)
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = GoldPrimary
                    )
                }
            }
        }
    }
}

/**
 * Badge de estado del pedido
 */
@Composable
private fun EstadoBadge(estadoInfo: EstadoInfo) {
    val (backgroundColor, textColor) = when (estadoInfo.tipo) {
        EstadoTipo.SUCCESS -> Pair(SuccessLight, Success)
        EstadoTipo.ERROR -> Pair(ErrorLight, Error)
        EstadoTipo.WARNING -> Pair(WarningLight, Warning)
        EstadoTipo.INFO -> Pair(InfoLight, Info)
        EstadoTipo.DEFAULT -> Pair(BorderLight, TextSecondary)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor
    ) {
        Text(
            text = estadoInfo.texto,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
    }
}

/**
 * Contenido del detalle del pedido (Bottom Sheet)
 */
@Composable
private fun DetallePedidoContent(
    pedido: Pedido,
    detalles: List<DetallePedido>,
    isLoading: Boolean,
    formatearPrecio: (Double) -> String,
    formatearFecha: (String) -> String,
    obtenerColorEstado: (String) -> EstadoInfo
) {
    val estadoInfo = obtenerColorEstado(pedido.estado)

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
                text = "Pedido #${pedido.id}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            EstadoBadge(estadoInfo = estadoInfo)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = formatearFecha(pedido.fechaPedido),
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Dirección
        if (!pedido.direccionEnvio.isNullOrBlank()) {
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = GoldPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Dirección de envío",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = pedido.direccionEnvioCompleta(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        HorizontalDivider(color = BorderLight)

        Spacer(modifier = Modifier.height(16.dp))

        // Productos
        Text(
            text = "Productos",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                color = GoldPrimary
            )
        } else if (detalles.isEmpty()) {
            Text(
                text = "Cargando productos...",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        } else {
            detalles.forEach { detalle ->
                DetalleProductoItem(
                    detalle = detalle,
                    formatearPrecio = formatearPrecio
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(color = BorderLight)
        Spacer(modifier = Modifier.height(16.dp))

        // Resumen de pago
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Subtotal", color = TextSecondary)
            Text(formatearPrecio(pedido.subtotal), color = TextPrimary)
        }

        if (pedido.tieneDescuento()) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Descuento", color = Success)
                Text("-${formatearPrecio(pedido.descuento)}", color = Success)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("IVA (19%)", color = TextSecondary)
            Text(formatearPrecio(pedido.iva), color = TextPrimary)
        }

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
                text = formatearPrecio(pedido.total),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = GoldPrimary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

/**
 * Item de producto en el detalle
 */
@Composable
private fun DetalleProductoItem(
    detalle: DetallePedido,
    formatearPrecio: (Double) -> String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Imagen
        AsyncImage(
            model = detalle.producto.imagenUrlSegura(),
            contentDescription = null,
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(CreamBackground),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.width(12.dp))

        // Info
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = detalle.producto.nombreProducto,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${detalle.cantidad} x ${formatearPrecio(detalle.precioUnitario)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        // Subtotal
        Text(
            text = formatearPrecio(detalle.subtotal),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}
