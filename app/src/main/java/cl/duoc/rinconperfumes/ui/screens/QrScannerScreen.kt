package cl.duoc.rinconperfumes.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import cl.duoc.rinconperfumes.ui.components.CameraPreview
import cl.duoc.rinconperfumes.ui.theme.*
import cl.duoc.rinconperfumes.viewmodel.QrUiState
import cl.duoc.rinconperfumes.viewmodel.ValidacionResultado
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.barcode.BarcodeScanning

/**
 * Pantalla de escaneo de QR para empleados
 * Permite validar códigos de retiro escaneando QR o ingresando manualmente
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrScannerScreen(
    qrState: QrUiState,
    onQrScanned: (String) -> Unit,
    onValidarManual: (String) -> Unit,
    onLimpiarValidacion: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current


    val galleryLauncher = rememberLauncherForActivityResult(
        contract = PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                // Crear imagen para ML Kit desde la URI seleccionada
                val image = InputImage.fromFilePath(context, uri)
                val scanner = BarcodeScanning.getClient()

                // Procesar la imagen estática
                scanner.process(image)
                    .addOnSuccessListener { barcodes ->
                        val qrCode = barcodes.firstOrNull()?.rawValue
                        if (qrCode != null) {
                            onQrScanned(qrCode) // <--- Llamamos a tu función de éxito
                        } else {
                            // Opcional: Mostrar Toast "No se encontró QR"
                        }
                    }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


    // Estado del permiso de cámara
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    
    // Launcher para solicitar permiso
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }
    
    // Solicitar permiso al iniciar
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }
    
    // Estado para entrada manual
    var codigoManual by remember { mutableStateOf("") }
    var modoManual by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Validar Retiro",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavbarBackground,
                    titleContentColor = GoldPrimary,
                    navigationIconContentColor = GoldPrimary
                ),
                actions = {
                    IconButton(onClick = {
                    galleryLauncher.launch(
                        PickVisualMediaRequest(PickVisualMedia.ImageOnly)
                    )
                }) {
                    Icon(
                        imageVector = Icons.Default.Image, // Asegúrate de tener este icono o usa otro
                        contentDescription = "Cargar de Galería",
                        tint = GoldPrimary
                    )
                }
                    // Botón para alternar entre modos
                    IconButton(
                        onClick = { 
                            modoManual = !modoManual
                            onLimpiarValidacion()
                        }
                    ) {
                        Icon(
                            imageVector = if (modoManual) Icons.Default.QrCodeScanner else Icons.Default.Keyboard,
                            contentDescription = if (modoManual) "Escanear QR" else "Ingresar manual",
                            tint = GoldPrimary
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (qrState.validacionResultado != null) {
                // Mostrar resultado de validación
                ResultadoValidacion(
                    resultado = qrState.validacionResultado,
                    onNuevaValidacion = {
                        onLimpiarValidacion()
                        codigoManual = ""
                    }
                )
            } else if (modoManual) {
                // Modo entrada manual
                EntradaManual(
                    codigo = codigoManual,
                    onCodigoChange = { codigoManual = it },
                    onValidar = { onValidarManual(codigoManual) },
                    isLoading = qrState.isLoading
                )
            } else {
                // Modo escaneo
                if (hasCameraPermission) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Preview de cámara
                        CameraPreview(
                            onQrScanned = onQrScanned,
                            modifier = Modifier.fillMaxSize()
                        )
                        
                        // Overlay con marco de escaneo
                        ScanOverlay()
                        
                        // Loading indicator
                        if (qrState.isLoading) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = CreamBackground
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CircularProgressIndicator(color = GoldPrimary)
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text("Validando código...")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Sin permiso de cámara
                    SinPermisoCamara(
                        onSolicitarPermiso = {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        },
                        onUsarManual = { modoManual = true }
                    )
                }
            }
        }
    }
}

/**
 * Overlay de escaneo con marco visual
 */
@Composable
private fun ScanOverlay() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Instrucciones arriba
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 32.dp)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = 0.6f)
            ) {
                Text(
                    text = "Apunta la cámara al código QR del cliente",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
        
        // Marco de escaneo
        Box(
            modifier = Modifier
                .size(250.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Transparent)
        ) {
            // Esquinas del marco
            val cornerSize = 40.dp
            val cornerWidth = 4.dp
            
            // Esquina superior izquierda
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(cornerSize)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(cornerWidth)
                        .background(GoldPrimary)
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(cornerWidth)
                        .background(GoldPrimary)
                )
            }
            
            // Esquina superior derecha
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(cornerSize)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(cornerWidth)
                        .background(GoldPrimary)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .fillMaxHeight()
                        .width(cornerWidth)
                        .background(GoldPrimary)
                )
            }
            
            // Esquina inferior izquierda
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(cornerSize)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .height(cornerWidth)
                        .background(GoldPrimary)
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(cornerWidth)
                        .background(GoldPrimary)
                )
            }
            
            // Esquina inferior derecha
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(cornerSize)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .fillMaxWidth()
                        .height(cornerWidth)
                        .background(GoldPrimary)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .fillMaxHeight()
                        .width(cornerWidth)
                        .background(GoldPrimary)
                )
            }
        }
    }
}

/**
 * Modo de entrada manual
 */
@Composable
private fun EntradaManual(
    codigo: String,
    onCodigoChange: (String) -> Unit,
    onValidar: () -> Unit,
    isLoading: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Keyboard,
            contentDescription = null,
            tint = GoldPrimary,
            modifier = Modifier.size(64.dp)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Ingresa el código de retiro",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "El código tiene el formato RP-XXX-XXXXXXXX-XXXX",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        OutlinedTextField(
            value = codigo,
            onValueChange = onCodigoChange,
            label = { Text("Código de retiro") },
            placeholder = { Text("RP-1-A1B2C3D4-5678") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onValidar() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GoldPrimary,
                focusedLabelColor = GoldPrimary,
                cursorColor = GoldPrimary
            ),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.QrCode,
                    contentDescription = null,
                    tint = GoldPrimary
                )
            }
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onValidar,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = codigo.isNotBlank() && !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldPrimary,
                contentColor = NavbarBackground
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = NavbarBackground,
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Validar Código",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Resultado de validación
 */
@Composable
private fun ResultadoValidacion(
    resultado: ValidacionResultado,
    onNuevaValidacion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icono de resultado
        val (icon, iconColor, bgColor) = if (resultado.esValido && !resultado.yaRetirado) {
            Triple(Icons.Default.CheckCircle, Success, SuccessLight)
        } else if (resultado.yaRetirado) {
            Triple(Icons.Default.Warning, Warning, WarningLight)
        } else {
            Triple(Icons.Default.Cancel, Error, ErrorLight)
        }
        
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(60.dp))
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(64.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Título
        Text(
            text = if (resultado.esValido && !resultado.yaRetirado) {
                "¡Código Válido!"
            } else if (resultado.yaRetirado) {
                "Ya fue retirado"
            } else {
                "Código Inválido"
            },
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = iconColor
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Mensaje
        Text(
            text = resultado.mensaje,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )
        
        // Información del pedido si es válido
        if (resultado.esValido && resultado.pedidoId != null) {
            Spacer(modifier = Modifier.height(24.dp))
            
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    InfoRow("Pedido", "#${resultado.pedidoId}")
                    if (!resultado.nombreCliente.isNullOrBlank()) {
                        InfoRow("Cliente", resultado.nombreCliente)
                    }
                    if (resultado.esValido && !resultado.yaRetirado) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            color = SuccessLight
                        ) {
                            Text(
                                text = "✓ Entregar productos al cliente",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = Success,
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Botón para nueva validación
        Button(
            onClick = onNuevaValidacion,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldPrimary,
                contentColor = NavbarBackground
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.QrCodeScanner,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Escanear otro código",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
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
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
}

/**
 * Pantalla cuando no hay permiso de cámara
 */
@Composable
private fun SinPermisoCamara(
    onSolicitarPermiso: () -> Unit,
    onUsarManual: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.CameraAlt,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(64.dp)
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Permiso de cámara requerido",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Para escanear códigos QR necesitamos acceso a la cámara",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = onSolicitarPermiso,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldPrimary,
                contentColor = NavbarBackground
            )
        ) {
            Icon(Icons.Default.Camera, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Permitir acceso a cámara")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        OutlinedButton(
            onClick = onUsarManual,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = GoldPrimary
            )
        ) {
            Icon(Icons.Default.Keyboard, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Ingresar código manualmente")
        }
    }
}
