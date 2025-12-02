package cl.duoc.rinconperfumes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import cl.duoc.rinconperfumes.model.Producto
import cl.duoc.rinconperfumes.ui.theme.*

/**
 * Bottom Sheet para mostrar detalle de un producto
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductoDetalleSheet(
    producto: Producto,
    enCarrito: Boolean,
    onAgregarCarrito: () -> Unit,
    onCerrar: () -> Unit
) {
    val scrollState = rememberScrollState()
    var cantidad by remember { mutableIntStateOf(1) }

    ModalBottomSheet(
        onDismissRequest = onCerrar,
        containerColor = Color.White,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(bottom = 32.dp)
        ) {
            // Imagen grande
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(CreamBackground)
            ) {
                AsyncImage(
                    model = producto.imagenUrlSegura(),
                    contentDescription = producto.nombreProducto,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )

                // Badge marca
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(16.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = NavbarBackground
                ) {
                    Text(
                        text = producto.marca.nombreMarca,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = GoldPrimary
                    )
                }

                // Badge sin stock
                if (!producto.tieneStock()) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(16.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = Error
                    ) {
                        Text(
                            text = "Agotado",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                // Nombre del producto
                Text(
                    text = producto.nombreProducto,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Información resumida
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InfoChip(
                        icon = Icons.Default.Person,
                        texto = producto.genero.nombreGenero
                    )
                    InfoChip(
                        icon = Icons.Default.LocalDrink,
                        texto = "${producto.volumenML}ml"
                    )
                    InfoChip(
                        icon = Icons.Default.Category,
                        texto = producto.tipoProducto.nombreTipo
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Descripción
                if (!producto.descripcion.isNullOrBlank()) {
                    Text(
                        text = "Descripción",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = producto.descripcion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Detalles adicionales
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CreamBackground)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        DetalleRow(
                            label = "Categoría",
                            valor = producto.categoria.nombreCategoria
                        )
                        DetalleRow(
                            label = "Marca",
                            valor = producto.marca.nombreMarca
                        )
                        DetalleRow(
                            label = "Stock disponible",
                            valor = "${producto.stock} unidades",
                            valorColor = if (producto.stock <= 5) Warning else TextPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Precio y cantidad
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Precio
                    Column {
                        Text(
                            text = "Precio",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = producto.precioFormateado(),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary
                        )
                    }

                    // Selector de cantidad
                    if (producto.tieneStock() && !enCarrito) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledIconButton(
                                onClick = { if (cantidad > 1) cantidad-- },
                                enabled = cantidad > 1,
                                modifier = Modifier.size(40.dp),
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = GoldPrimary.copy(alpha = 0.1f),
                                    contentColor = GoldPrimary
                                )
                            ) {
                                Icon(Icons.Default.Remove, "Menos")
                            }

                            Text(
                                text = cantidad.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                modifier = Modifier.widthIn(min = 40.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )

                            FilledIconButton(
                                onClick = { if (cantidad < producto.stock) cantidad++ },
                                enabled = cantidad < producto.stock,
                                modifier = Modifier.size(40.dp),
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = GoldPrimary.copy(alpha = 0.1f),
                                    contentColor = GoldPrimary
                                )
                            ) {
                                Icon(Icons.Default.Add, "Más")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Botón agregar al carrito
                Button(
                    onClick = onAgregarCarrito,
                    enabled = producto.tieneStock() && !enCarrito,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (enCarrito) Success else GoldPrimary,
                        contentColor = Color.White,
                        disabledContainerColor = if (!producto.tieneStock()) Error.copy(alpha = 0.5f) else Success.copy(alpha = 0.8f),
                        disabledContentColor = Color.White
                    )
                ) {
                    if (enCarrito) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Ya está en el carrito",
                            fontWeight = FontWeight.Bold
                        )
                    } else if (!producto.tieneStock()) {
                        Icon(
                            imageVector = Icons.Default.RemoveShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Sin stock disponible",
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AddShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Agregar al Carrito",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Chip de información
 */
@Composable
private fun InfoChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    texto: String
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = GoldPrimary.copy(alpha = 0.1f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GoldPrimary,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = texto,
                style = MaterialTheme.typography.labelSmall,
                color = GoldPrimary,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * Fila de detalle
 */
@Composable
private fun DetalleRow(
    label: String,
    valor: String,
    valorColor: Color = TextPrimary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = valorColor
        )
    }
}
