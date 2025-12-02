package cl.duoc.rinconperfumes.ui.navigation

/**
 * Definición de todas las rutas de navegación de la app
 */
sealed class Rutas(val ruta: String) {
    
    // Auth
    object Login : Rutas("login")
    object Registro : Rutas("registro")
    
    // Main
    object Home : Rutas("home")
    object Catalogo : Rutas("catalogo")
    object Carrito : Rutas("carrito")
    object MisPedidos : Rutas("mis_pedidos")
    object Perfil : Rutas("perfil")
    
    // Checkout
    object Checkout : Rutas("checkout")
    object Gracias : Rutas("gracias/{numeroPedido}") {
        fun crearRuta(numeroPedido: Long) = "gracias/$numeroPedido"
    }
    
    // QR Scanner (para empleados)
    object QrScanner : Rutas("qr_scanner")
    
    // Admin
    object AdminProductos : Rutas("admin/productos")
    object AdminUsuarios : Rutas("admin/usuarios")
}

/**
 * Grupos de navegación
 */
object NavGroups {
    val authRoutes = listOf(Rutas.Login.ruta, Rutas.Registro.ruta)
    val mainRoutes = listOf(
        Rutas.Home.ruta, 
        Rutas.Catalogo.ruta, 
        Rutas.Carrito.ruta, 
        Rutas.MisPedidos.ruta,
        Rutas.Perfil.ruta
    )
    val adminRoutes = listOf(Rutas.AdminProductos.ruta, Rutas.AdminUsuarios.ruta)
}
