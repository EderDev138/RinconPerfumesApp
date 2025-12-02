package cl.duoc.rinconperfumes.api

import cl.duoc.rinconperfumes.model.*
import retrofit2.Response
import retrofit2.http.*

/**
 * Servicio API principal
 * Define todos los endpoints del backend Spring Boot
 */
interface ApiService {

    // ============================================
    // AUTENTICACIÓN
    // ============================================
    
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    
    // ============================================
    // USUARIOS
    // ============================================
    
    @GET("usuarios")
    suspend fun obtenerUsuarios(): Response<List<Usuario>>
    
    @GET("usuarios/{id}")
    suspend fun obtenerUsuarioPorId(@Path("id") id: Long): Response<Usuario>
    
    @POST("usuarios")
    suspend fun crearUsuario(@Body usuario: UsuarioRequest): Response<Usuario>
    
    @PUT("usuarios/{id}")
    suspend fun actualizarUsuario(
        @Path("id") id: Long,
        @Body usuario: Usuario
    ): Response<Usuario>
    
    @DELETE("usuarios/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Long): Response<Unit>
    
    // ============================================
    // CLIENTES
    // ============================================
    
    @GET("clientes")
    suspend fun obtenerClientes(): Response<List<Cliente>>
    
    @GET("clientes/{id}")
    suspend fun obtenerClientePorId(@Path("id") id: Long): Response<Cliente>
    
    @POST("clientes")
    suspend fun registrarCliente(@Body cliente: ClienteRegistroRequest): Response<Cliente>
    
    @PUT("clientes/{id}")
    suspend fun actualizarCliente(
        @Path("id") id: Long,
        @Body cliente: Cliente
    ): Response<Cliente>
    
    @DELETE("clientes/{id}")
    suspend fun eliminarCliente(@Path("id") id: Long): Response<Unit>
    
    // ============================================
    // PRODUCTOS
    // ============================================
    
    @GET("productos")
    suspend fun obtenerProductos(): Response<List<Producto>>
    
    @GET("productos/{id}")
    suspend fun obtenerProductoPorId(@Path("id") id: Long): Response<Producto>
    
    @POST("productos")
    suspend fun crearProducto(@Body producto: ProductoRequest): Response<Producto>
    
    @PUT("productos/{id}")
    suspend fun actualizarProducto(
        @Path("id") id: Long,
        @Body producto: Producto
    ): Response<Producto>
    
    @DELETE("productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Long): Response<Unit>
    
    // ============================================
    // CATÁLOGOS (Marca, Categoría, Género, TipoProducto)
    // ============================================
    
    @GET("marcas")
    suspend fun obtenerMarcas(): Response<List<Marca>>
    
    @GET("categorias")
    suspend fun obtenerCategorias(): Response<List<Categoria>>
    
    @GET("generos")
    suspend fun obtenerGeneros(): Response<List<Genero>>
    
    @GET("tipos-producto")
    suspend fun obtenerTiposProducto(): Response<List<TipoProducto>>
    
    // ============================================
    // CARRITO
    // ============================================
    
    @GET("carrito/cliente/{clienteId}")
    suspend fun obtenerCarritoPorCliente(
        @Path("clienteId") clienteId: Long
    ): Response<List<CarritoItem>>
    
    @POST("carrito")
    suspend fun agregarAlCarrito(@Body request: CarritoRequest): Response<CarritoItem>
    
    @DELETE("carrito/{id}")
    suspend fun eliminarDelCarrito(@Path("id") id: Long): Response<Unit>
    
    @DELETE("carrito/vaciar/{clienteId}")
    suspend fun vaciarCarrito(@Path("clienteId") clienteId: Long): Response<Unit>
    
    // ============================================
    // PEDIDOS
    // ============================================
    
    @GET("pedidos")
    suspend fun obtenerPedidos(): Response<List<Pedido>>
    
    @GET("pedidos/{id}")
    suspend fun obtenerPedidoPorId(@Path("id") id: Long): Response<Pedido>
    
    @GET("pedidos/cliente/{clienteId}")
    suspend fun obtenerPedidosPorCliente(
        @Path("clienteId") clienteId: Long
    ): Response<List<Pedido>>
    
    @POST("pedidos")
    suspend fun crearPedido(@Body pedido: PedidoRequest): Response<Pedido>
    
    @PUT("pedidos/{id}")
    suspend fun actualizarPedido(
        @Path("id") id: Long,
        @Body pedido: Pedido
    ): Response<Pedido>
    
    @DELETE("pedidos/{id}")
    suspend fun eliminarPedido(@Path("id") id: Long): Response<Unit>
    
    // ============================================
    // DETALLES DE PEDIDO
    // ============================================
    
    @GET("detalles-pedido/pedido/{pedidoId}")
    suspend fun obtenerDetallesPorPedido(
        @Path("pedidoId") pedidoId: Long
    ): Response<List<DetallePedido>>
    
    @POST("detalles-pedido")
    suspend fun crearDetallePedido(
        @Body detalle: DetallePedidoRequest
    ): Response<DetallePedido>

    // ============================================
    // QR - SISTEMA DE RETIRO
    // ============================================
    
    /**
     * Genera QR para un pedido
     */
    @POST("qr/generar/{pedidoId}")
    suspend fun generarQr(@Path("pedidoId") pedidoId: Long): Response<QrResponse>
    
    /**
     * Obtiene el QR de un pedido
     */
    @GET("qr/pedido/{pedidoId}")
    suspend fun obtenerQrPedido(@Path("pedidoId") pedidoId: Long): Response<QrResponse>
    
    /**
     * Valida código de retiro (para empleados)
     */
    @POST("qr/validar")
    suspend fun validarCodigoRetiro(@Body request: ValidarQrRequest): Response<QrResponse>
    
    /**
     * Valida QR escaneado (datos JSON del QR)
     */
    @POST("qr/validar-scan")
    suspend fun validarQrEscaneado(@Body qrData: QrScanData): Response<QrResponse>
    
    /**
     * Reenvía QR por email
     */
    @POST("qr/reenviar/{pedidoId}")
    suspend fun reenviarQr(@Path("pedidoId") pedidoId: Long): Response<QrResponse>
    
    /**
     * Obtiene URL de WhatsApp para compartir
     */
    @GET("qr/whatsapp/{pedidoId}")
    suspend fun obtenerUrlWhatsApp(@Path("pedidoId") pedidoId: Long): Response<WhatsAppUrlResponse>
    
    /**
     * Obtiene estado del QR de un pedido
     */
    @GET("qr/estado/{pedidoId}")
    suspend fun obtenerEstadoQr(@Path("pedidoId") pedidoId: Long): Response<QrEstado>
}
