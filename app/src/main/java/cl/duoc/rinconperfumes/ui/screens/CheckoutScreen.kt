package cl.duoc.rinconperfumes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import cl.duoc.rinconperfumes.model.Cliente
import cl.duoc.rinconperfumes.ui.theme.*
import cl.duoc.rinconperfumes.viewmodel.CarritoItemUI
import cl.duoc.rinconperfumes.viewmodel.CarritoUiState
import cl.duoc.rinconperfumes.viewmodel.CheckoutFormState
import cl.duoc.rinconperfumes.viewmodel.PedidoUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    carritoState: CarritoUiState,
    pedidoState: PedidoUiState,
    formState: CheckoutFormState,
    cliente: Cliente?,
    onNavigateBack: () -> Unit,
    onActualizarForm: (String?, String?, String?, String?, Boolean?) -> Unit,
    onConfirmarPedido: () -> Unit,
    formatearPrecio: (Double) -> String,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Confirmar Pedido", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CreamBackground
                )
            )
        },
        bottomBar = {
            ConfirmarPedidoBar(
                total = formatearPrecio(carritoState.total),
                isLoading = pedidoState.checkoutEnProceso,
                enabled = formState.direccion.isNotBlank(),
                onConfirmar = onConfirmarPedido
            )
        },
        containerColor = CreamBackground
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sección: Dirección de envío
            DireccionEnvioSection(
                formState = formState,
                cliente = cliente,
                onActualizarForm = onActualizarForm
            )

            // Sección: Resumen de productos
            ResumenProductosSection(
                items = carritoState.items,
                formatearPrecio = formatearPrecio
            )

            // Sección: Resumen de pago
            ResumenPagoSection(
                subtotal = formatearPrecio(carritoState.subtotal),
                iva = formatearPrecio(carritoState.iva),
                total = formatearPrecio(carritoState.total)
            )

            // Espacio para el bottom bar
            Spacer(modifier = Modifier.height(80.dp))
        }

        // Error
        if (pedidoState.error != null) {
            Box(modifier = Modifier.fillMaxSize()) {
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
}

/**
 * Sección de dirección de envío
 */
@Composable
private fun DireccionEnvioSection(
    formState: CheckoutFormState,
    cliente: Cliente?,
    onActualizarForm: (String?, String?, String?, String?, Boolean?) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocalShipping,
                    contentDescription = null,
                    tint = GoldPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Dirección de Envío",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            // Checkbox usar dirección del perfil
            if (cliente?.direccion != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = formState.usarDireccionPerfil,
                        onCheckedChange = { checked ->
                            onActualizarForm(
                                if (checked) cliente.direccion else "",
                                if (checked) cliente.comuna else "",
                                if (checked) cliente.region else "",
                                null,
                                checked
                            )
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = GoldPrimary
                        )
                    )
                    Text(
                        text = "Usar dirección de mi perfil",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }

            // Campos de dirección
            OutlinedTextField(
                value = formState.direccion,
                onValueChange = { onActualizarForm(it, null, null, null, false) },
                label = { Text("Dirección") },
                placeholder = { Text("Calle, número, depto...") },
                leadingIcon = {
                    Icon(Icons.Default.Home, null, tint = GoldPrimary)
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoldPrimary,
                    focusedLabelColor = GoldPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = formState.comuna,
                    onValueChange = { onActualizarForm(null, it, null, null, null) },
                    label = { Text("Comuna") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        focusedLabelColor = GoldPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = formState.region,
                    onValueChange = { onActualizarForm(null, null, it, null, null) },
                    label = { Text("Región") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldPrimary,
                        focusedLabelColor = GoldPrimary
                    ),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Sección de resumen de productos
 */
@Composable
private fun ResumenProductosSection(
    items: List<CarritoItemUI>,
    formatearPrecio: (Double) -> String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ShoppingBag,
                    contentDescription = null,
                    tint = GoldPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Productos (${items.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            items.forEach { item ->
                CheckoutProductItem(
                    item = item,
                    formatearPrecio = formatearPrecio
                )
            }
        }
    }
}

@Composable
private fun CheckoutProductItem(
    item: CarritoItemUI,
    formatearPrecio: (Double) -> String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Imagen pequeña
        AsyncImage(
            model = item.producto.imagenUrlSegura(),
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
                text = item.producto.nombreProducto,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${item.cantidad} x ${item.producto.precioFormateado()}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        // Subtotal
        Text(
            text = formatearPrecio(item.subtotal),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}

/**
 * Sección de resumen de pago
 */
@Composable
private fun ResumenPagoSection(
    subtotal: String,
    iva: String,
    total: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Receipt,
                    contentDescription = null,
                    tint = GoldPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Resumen de Pago",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Subtotal", color = TextSecondary)
                Text(subtotal, color = TextPrimary)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("IVA (19%)", color = TextSecondary)
                Text(iva, color = TextPrimary)
            }

            HorizontalDivider(color = BorderLight)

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
        }
    }
}

/**
 * Barra inferior para confirmar pedido
 */
@Composable
private fun ConfirmarPedidoBar(
    total: String,
    isLoading: Boolean,
    enabled: Boolean,
    onConfirmar: () -> Unit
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Total a pagar",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = total,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = GoldPrimary
                    )
                }

                Button(
                    onClick = onConfirmar,
                    enabled = enabled && !isLoading,
                    modifier = Modifier.height(52.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = GoldPrimary.copy(alpha = 0.5f)
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Confirmar Pedido",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
