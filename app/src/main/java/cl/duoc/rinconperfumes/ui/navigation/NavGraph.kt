package cl.duoc.rinconperfumes.ui.navigation

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.duoc.rinconperfumes.ui.components.ProductoDetalleSheet
import cl.duoc.rinconperfumes.ui.screens.*
import cl.duoc.rinconperfumes.ui.theme.*
import cl.duoc.rinconperfumes.viewmodel.AuthViewModel
import cl.duoc.rinconperfumes.viewmodel.CarritoViewModel
import cl.duoc.rinconperfumes.viewmodel.PedidoViewModel
import cl.duoc.rinconperfumes.viewmodel.ProductoViewModel
import cl.duoc.rinconperfumes.viewmodel.QrViewModel
import java.io.OutputStream

/**
 * Guarda un Bitmap en la galería del dispositivo
 */
fun guardarQrEnGaleria(context: Context, bitmap: Bitmap, nombreArchivo: String): Boolean {
    return try {
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "$nombreArchivo.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/RinconPerfumes")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)

        uri?.let {
            val outputStream: OutputStream? = resolver.openOutputStream(it)
            outputStream?.use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(it, contentValues, null, null)
            }
            true
        } ?: false
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

/**
 * Abre WhatsApp con una URL
 */
fun abrirWhatsApp(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show()
    }
}

/**
 * Controlador de navegación principal de la app
 */
@Composable
fun RinconPerfumesNavHost(
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
    productoViewModel: ProductoViewModel = viewModel(),
    carritoViewModel: CarritoViewModel = viewModel(),
    pedidoViewModel: PedidoViewModel = viewModel(),
    qrViewModel: QrViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val authState by authViewModel.uiState.collectAsState()
    val productoState by productoViewModel.uiState.collectAsState()
    val carritoState by carritoViewModel.uiState.collectAsState()
    val pedidoState by pedidoViewModel.uiState.collectAsState()
    val checkoutForm by pedidoViewModel.checkoutForm.collectAsState()
    val productosEnCarrito by carritoViewModel.productosEnCarrito.collectAsState()
    val qrState by qrViewModel.uiState.collectAsState()

    // Cargar carrito cuando cambie el estado de autenticación
    LaunchedEffect(authState.isLoggedIn, authState.clienteId) {
        carritoViewModel.cargarCarrito(authState.clienteId)

        if (authState.isLoggedIn && authState.clienteId != null) {
            carritoViewModel.sincronizarCarritoConBackend(authState.clienteId!!)
            pedidoViewModel.cargarPedidos(authState.clienteId!!)
            pedidoViewModel.inicializarFormConCliente(authState.cliente)
        }
    }

    // Mostrar detalle de producto (global para todas las pantallas)
    if (productoState.productoSeleccionado != null) {
        ProductoDetalleSheet(
            producto = productoState.productoSeleccionado!!,
            enCarrito = productosEnCarrito.contains(productoState.productoSeleccionado!!.idProducto),
            onAgregarCarrito = {
                carritoViewModel.agregarProducto(
                    productoState.productoSeleccionado!!,
                    authState.clienteId
                )
                productoViewModel.cerrarDetalle()
            },
            onCerrar = {
                productoViewModel.cerrarDetalle()
            }
        )
    }

    NavHost(
        navController = navController,
        startDestination = Rutas.Login.ruta,
        modifier = modifier
    ) {
        // ============================================
        // PANTALLAS DE AUTENTICACIÓN
        // ============================================

        composable(Rutas.Login.ruta) {
            LaunchedEffect(authState.isLoggedIn) {
                if (authState.isLoggedIn) {
                    navController.navigate(Rutas.Home.ruta) {
                        popUpTo(Rutas.Login.ruta) { inclusive = true }
                    }
                }
            }

            LoginScreen(
                uiState = authState,
                onLogin = { correo, contrasena ->
                    authViewModel.login(correo, contrasena)
                },
                onNavigateToRegistro = {
                    navController.navigate(Rutas.Registro.ruta)
                },
                onErrorDismiss = {
                    authViewModel.limpiarError()
                }
            )
        }

        composable(Rutas.Registro.ruta) {
            RegistroScreen(
                uiState = authState,
                onRegistrar = { rut, nombre, apellido, fecha, correo, pass, tel, dir, com, reg ->
                    authViewModel.registrar(
                        rut = rut,
                        primerNombre = nombre,
                        primerApellido = apellido,
                        fechaNacimiento = fecha,
                        correo = correo,
                        contrasena = pass,
                        telefono = tel,
                        direccion = dir,
                        comuna = com,
                        region = reg
                    )
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onErrorDismiss = {
                    authViewModel.limpiarError()
                },
                onSuccessDismiss = {
                    authViewModel.limpiarMensajeExito()
                }
            )
        }

        // ============================================
        // PANTALLAS PRINCIPALES
        // ============================================

        composable(Rutas.Home.ruta) {
            MainScaffold(
                navController = navController,
                cantidadCarrito = carritoState.cantidadTotal,
                currentRoute = Rutas.Home.ruta
            ) {
                HomeScreen(
                    productoState = productoState,
                    nombreUsuario = authState.usuario?.nombre,
                    onProductoClick = { producto ->
                        productoViewModel.seleccionarProducto(producto)
                    },
                    onVerCatalogo = {
                        navController.navigate(Rutas.Catalogo.ruta)
                    },
                    onAgregarCarrito = { producto ->
                        carritoViewModel.agregarProducto(producto, authState.clienteId)
                    }
                )
            }
        }

        composable(Rutas.Catalogo.ruta) {
            MainScaffold(
                navController = navController,
                cantidadCarrito = carritoState.cantidadTotal,
                currentRoute = Rutas.Catalogo.ruta
            ) {
                CatalogoScreen(
                    productoState = productoState,
                    productosEnCarrito = productosEnCarrito,
                    onProductoClick = { producto ->
                        productoViewModel.seleccionarProducto(producto)
                    },
                    onAgregarCarrito = { producto ->
                        carritoViewModel.agregarProducto(producto, authState.clienteId)
                    },
                    onBuscar = { texto ->
                        productoViewModel.buscar(texto)
                    },
                    onFiltrarMarca = { marca ->
                        productoViewModel.filtrarPorMarca(marca)
                    },
                    onFiltrarCategoria = { categoria ->
                        productoViewModel.filtrarPorCategoria(categoria)
                    },
                    onFiltrarGenero = { genero ->
                        productoViewModel.filtrarPorGenero(genero)
                    },
                    onLimpiarFiltros = {
                        productoViewModel.limpiarFiltros()
                    },
                    onPaginaAnterior = {
                        productoViewModel.paginaAnterior()
                    },
                    onPaginaSiguiente = {
                        productoViewModel.paginaSiguiente()
                    }
                )
            }
        }

        composable(Rutas.Carrito.ruta) {
            MainScaffold(
                navController = navController,
                cantidadCarrito = carritoState.cantidadTotal,
                currentRoute = Rutas.Carrito.ruta
            ) {
                // [CORRECCIÓN] Actualizado para coincidir con CarritoScreen.kt
                CarritoScreen(
                    carritoState = carritoState,
                    isLoggedIn = authState.isLoggedIn, // Se agregó este parámetro obligatorio
                    onNavigateBack = {
                        navController.popBackStack()
                    },
                    onActualizarCantidad = { id, cantidad ->
                        // Debes implementar esta función en tu ViewModel si no existe
                        // o usar lógica para aumentar/disminuir según la diferencia
                        carritoViewModel.actualizarCantidad(id, cantidad, authState.clienteId)
                    },
                    onEliminarItem = { id ->
                        carritoViewModel.eliminarItem(id, authState.clienteId)
                    },
                    onVaciarCarrito = {
                        authState.clienteId?.let { carritoViewModel.vaciarCarrito(it) }
                    },
                    onIrACatalogo = { // Antes era onSeguirComprando
                        navController.navigate(Rutas.Catalogo.ruta)
                    },
                    onProcederCheckout = { // Antes era onIrACheckout
                        navController.navigate(Rutas.Checkout.ruta)
                    },
                    onIrALogin = {
                        navController.navigate(Rutas.Login.ruta)
                    },
                    formatearPrecio = { valor ->
                        pedidoViewModel.formatearPrecio(valor)
                    }
                )
            }
        }

        composable(Rutas.Checkout.ruta) {
            CheckoutScreen(
                carritoState = carritoState,
                pedidoState = pedidoState,
                formState = checkoutForm,
                cliente = authState.cliente,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onActualizarForm = { dir, com, reg, notas, usarPerfil ->
                    pedidoViewModel.actualizarFormCheckout(dir, com, reg, notas, usarPerfil)
                },
                onConfirmarPedido = {
                    authState.clienteId?.let { clienteId ->
                        pedidoViewModel.realizarCheckout(
                            clienteId = clienteId,
                            items = carritoState.items,
                            subtotal = carritoState.subtotal,
                            iva = carritoState.iva,
                            total = carritoState.total
                        ) { pedidoId ->
                            carritoViewModel.vaciarCarrito(clienteId)
                            navController.navigate(Rutas.Gracias.crearRuta(pedidoId)) {
                                popUpTo(Rutas.Home.ruta)
                            }
                        }
                    }
                },
                formatearPrecio = { valor ->
                    pedidoViewModel.formatearPrecio(valor)
                }
            )
        }

        composable(
            route = Rutas.Gracias.ruta,
            arguments = listOf(navArgument("numeroPedido") { type = NavType.LongType })
        ) { backStackEntry ->
            val numeroPedido = backStackEntry.arguments?.getLong("numeroPedido") ?: 0L

            // Generar QR automáticamente al entrar
            LaunchedEffect(numeroPedido) {
                if (numeroPedido > 0) {
                    qrViewModel.generarQrParaPedido(numeroPedido)
                }
            }

            GraciasScreen(
                numeroPedido = numeroPedido,
                qrBitmap = qrState.qrBitmap,
                codigoRetiro = qrState.qrResponse?.codigoRetiro,
                isLoadingQr = qrState.isLoading,
                onVolverInicio = {
                    pedidoViewModel.resetearCheckout()
                    qrViewModel.resetear()
                    navController.navigate(Rutas.Home.ruta) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onVerMisPedidos = {
                    pedidoViewModel.resetearCheckout()
                    qrViewModel.resetear()
                    authState.clienteId?.let { pedidoViewModel.cargarPedidos(it) }
                    navController.navigate(Rutas.MisPedidos.ruta) {
                        popUpTo(Rutas.Home.ruta)
                    }
                },
                onDescargarQr = {
                    qrState.qrBitmap?.let { bitmap ->
                        val guardado = guardarQrEnGaleria(
                            context = context,
                            bitmap = bitmap,
                            nombreArchivo = "QR_Pedido_$numeroPedido"
                        )
                        if (guardado) {
                            Toast.makeText(context, "QR guardado en galería", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Error al guardar QR", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onCompartirWhatsApp = {
                    qrViewModel.obtenerUrlWhatsApp(numeroPedido) { url ->
                        abrirWhatsApp(context, url)
                    }
                },
                onEnviarCorreo = {
                    qrViewModel.reenviarQrPorEmail(numeroPedido)
                    Toast.makeText(context, "QR enviado a tu correo", Toast.LENGTH_SHORT).show()
                }
            )
        }

        composable(Rutas.MisPedidos.ruta) {
            MainScaffold(
                navController = navController,
                cantidadCarrito = carritoState.cantidadTotal,
                currentRoute = Rutas.MisPedidos.ruta
            ) {
                MisPedidosScreen(
                    pedidoState = pedidoState,
                    onRefrescar = {
                        authState.clienteId?.let { pedidoViewModel.cargarPedidos(it) }
                    },
                    onVerDetalle = { pedido ->
                        pedidoViewModel.cargarDetallesPedido(pedido)
                    },
                    onCerrarDetalle = {
                        pedidoViewModel.cerrarDetallePedido()
                    },
                    formatearPrecio = { valor ->
                        pedidoViewModel.formatearPrecio(valor)
                    },
                    formatearFecha = { fecha ->
                        pedidoViewModel.formatearFecha(fecha)
                    },
                    obtenerColorEstado = { estado ->
                        pedidoViewModel.obtenerColorEstado(estado)
                    }
                )
            }
        }

        composable(Rutas.Perfil.ruta) {
            MainScaffold(
                navController = navController,
                cantidadCarrito = carritoState.cantidadTotal,
                currentRoute = Rutas.Perfil.ruta
            ) {
                PerfilScreen(
                    usuario = authState.usuario,
                    cliente = authState.cliente,
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(Rutas.Login.ruta) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onEditarPerfil = {
                        // TODO: Implementar edición de perfil
                    },
                    onAbrirQrScanner = {
                        navController.navigate(Rutas.QrScanner.ruta)
                    }
                )
            }
        }

        // Pantalla de escaneo QR (para empleados)
        composable(Rutas.QrScanner.ruta) {
            QrScannerScreen(
                qrState = qrState,
                onQrScanned = { contenidoQr ->
                    qrViewModel.procesarQrEscaneado(contenidoQr)
                },
                onValidarManual = { codigo ->
                    qrViewModel.validarCodigoRetiro(codigo)
                },
                onLimpiarValidacion = {
                    qrViewModel.limpiarValidacion()
                },
                onClose = {
                    qrViewModel.resetear()
                    navController.popBackStack()
                }
            )
        }
    }
}

/**
 * Scaffold principal con BottomNavigation
 */
@Composable
private fun MainScaffold(
    navController: NavHostController,
    cantidadCarrito: Int,
    currentRoute: String,
    content: @Composable () -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = NavbarBackground,
                contentColor = GoldPrimary
            ) {
                BottomNavItem.entries.forEach { item ->
                    val selected = currentRoute == item.ruta

                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (currentRoute != item.ruta) {
                                navController.navigate(item.ruta) {
                                    popUpTo(Rutas.Home.ruta) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            if (item == BottomNavItem.CARRITO && cantidadCarrito > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = GoldPrimary) {
                                            Text(
                                                text = cantidadCarrito.toString(),
                                                color = NavbarBackground
                                            )
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.titulo
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.titulo
                                )
                            }
                        },
                        label = { Text(item.titulo) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GoldPrimary,
                            selectedTextColor = GoldPrimary,
                            unselectedIconColor = TextLight,
                            unselectedTextColor = TextLight,
                            indicatorColor = GoldPrimary.copy(alpha = 0.2f)
                        )
                    )
                }
            }
        },
        containerColor = CreamBackground
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            content()
        }
    }
}

/**
 * Items del Bottom Navigation (5 tabs)
 */
private enum class BottomNavItem(
    val titulo: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val ruta: String
) {
    HOME("Inicio", Icons.Default.Home, Rutas.Home.ruta),
    CATALOGO("Catálogo", Icons.Default.Search, Rutas.Catalogo.ruta),
    CARRITO("Carrito", Icons.Default.ShoppingCart, Rutas.Carrito.ruta),
    PEDIDOS("Pedidos", Icons.Default.Receipt, Rutas.MisPedidos.ruta),
    PERFIL("Perfil", Icons.Default.Person, Rutas.Perfil.ruta)
}