package cl.duoc.rinconperfumes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.rinconperfumes.model.Producto
import cl.duoc.rinconperfumes.ui.components.LoadingIndicator
import cl.duoc.rinconperfumes.ui.components.ProductCardCompact
import cl.duoc.rinconperfumes.ui.theme.*
import cl.duoc.rinconperfumes.viewmodel.ProductoUiState

@Composable
fun HomeScreen(
    productoState: ProductoUiState,
    nombreUsuario: String?,
    onProductoClick: (Producto) -> Unit,
    onVerCatalogo: () -> Unit,
    onAgregarCarrito: (Producto) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground)
    ) {
        if (productoState.isLoading && productoState.productos.isEmpty()) {
            LoadingIndicator(mensaje = "Cargando productos...")
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // Hero Banner
                HeroBanner(
                    nombreUsuario = nombreUsuario,
                    onVerCatalogo = onVerCatalogo
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Sección: Productos Destacados
                SeccionProductos(
                    titulo = "Productos Destacados",
                    subtitulo = "Los favoritos de nuestros clientes",
                    productos = productoState.productosDestacados,
                    onProductoClick = onProductoClick,
                    onVerTodos = onVerCatalogo
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Sección: Características
                SeccionCaracteristicas()

                Spacer(modifier = Modifier.height(24.dp))

                // Sección: Marcas destacadas
                if (productoState.marcas.isNotEmpty()) {
                    SeccionMarcas(
                        marcas = productoState.marcas.take(6).map { it.nombreMarca }
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }

        // Error Snackbar
        if (productoState.error != null) {
            Snackbar(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                containerColor = Error,
                contentColor = Color.White
            ) {
                Text(productoState.error)
            }
        }
    }
}

/**
 * Banner principal con gradiente dorado
 */
@Composable
private fun HeroBanner(
    nombreUsuario: String?,
    onVerCatalogo: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        NavbarBackground,
                        NavbarBackground.copy(alpha = 0.95f)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            // Saludo personalizado
            if (nombreUsuario != null) {
                Text(
                    text = "¡Hola, $nombreUsuario!",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = "Rincón Perfumes",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Descubre fragancias exclusivas\nque definen tu esencia",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onVerCatalogo,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldPrimary,
                    contentColor = NavbarBackground
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Ver Catálogo",
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Decoración dorada
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(120.dp)
                .offset(x = 30.dp, y = 30.dp)
                .background(
                    color = GoldPrimary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(100)
                )
        )
    }
}

/**
 * Sección de productos con scroll horizontal
 */
@Composable
private fun SeccionProductos(
    titulo: String,
    subtitulo: String,
    productos: List<Producto>,
    onProductoClick: (Producto) -> Unit,
    onVerTodos: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = subtitulo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            TextButton(onClick = onVerTodos) {
                Text(
                    text = "Ver todos",
                    color = GoldPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = GoldPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Lista horizontal de productos
        if (productos.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay productos disponibles",
                    color = TextSecondary
                )
            }
        } else {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(productos) { producto ->
                    ProductCardCompact(
                        producto = producto,
                        onProductoClick = onProductoClick
                    )
                }
            }
        }
    }
}

/**
 * Sección de características del negocio
 */
@Composable
private fun SeccionCaracteristicas() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "¿Por qué elegirnos?",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CaracteristicaCard(
                icon = Icons.Default.LocalShipping,
                titulo = "Envío Gratis",
                descripcion = "En compras sobre $50.000",
                modifier = Modifier.weight(1f)
            )
            CaracteristicaCard(
                icon = Icons.Default.Verified,
                titulo = "100% Original",
                descripcion = "Productos garantizados",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CaracteristicaCard(
                icon = Icons.Default.Security,
                titulo = "Pago Seguro",
                descripcion = "Transacciones protegidas",
                modifier = Modifier.weight(1f)
            )
            CaracteristicaCard(
                icon = Icons.Default.Support,
                titulo = "Soporte 24/7",
                descripcion = "Atención personalizada",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun CaracteristicaCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    titulo: String,
    descripcion: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GoldPrimary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Sección de marcas
 */
@Composable
private fun SeccionMarcas(marcas: List<String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "Nuestras Marcas",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(marcas) { marca ->
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = marca,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = NavbarBackground
                    )
                }
            }
        }
    }
}
