package cl.duoc.rinconperfumes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cl.duoc.rinconperfumes.ui.theme.*
import cl.duoc.rinconperfumes.viewmodel.AuthUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    uiState: AuthUiState,
    onRegistrar: (
        rut: String,
        primerNombre: String,
        primerApellido: String,
        fechaNacimiento: String,
        correo: String,
        contrasena: String,
        telefono: String?,
        direccion: String?,
        comuna: String?,
        region: String?
    ) -> Unit,
    onNavigateBack: () -> Unit,
    onErrorDismiss: () -> Unit,
    onSuccessDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Estados del formulario
    var rut by remember { mutableStateOf("") }
    var primerNombre by remember { mutableStateOf("") }
    var primerApellido by remember { mutableStateOf("") }
    var fechaNacimiento by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var comuna by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("") }
    var mostrarContrasena by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    // Validaciones
    val correoValido = correo.contains("@") && correo.contains(".")
    val contrasenaValida = contrasena.length >= 6
    val rutValido = rut.length >= 8
    val formularioValido = correoValido && contrasenaValida && rutValido && 
        primerNombre.isNotBlank() && primerApellido.isNotBlank() && 
        fechaNacimiento.isNotBlank() && !uiState.isLoading

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = TextPrimary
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
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Título
                Text(
                    text = "Crear Cuenta",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                
                Text(
                    text = "Únete a nuestro club exclusivo de fragancias",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Card del formulario
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // === SECCIÓN: Información Personal ===
                        SectionHeader(title = "Información Personal")

                        // RUT
                        OutlinedTextField(
                            value = rut,
                            onValueChange = { rut = it },
                            label = { Text("RUT") },
                            placeholder = { Text("12345678-9") },
                            leadingIcon = {
                                Icon(Icons.Default.Badge, null, tint = GoldPrimary)
                            },
                            singleLine = true,
                            isError = rut.isNotEmpty() && !rutValido,
                            supportingText = {
                                Text("Sin puntos, con guion")
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            colors = outlinedTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Fecha Nacimiento
                        OutlinedTextField(
                            value = fechaNacimiento,
                            onValueChange = { fechaNacimiento = it },
                            label = { Text("Fecha de Nacimiento") },
                            placeholder = { Text("YYYY-MM-DD") },
                            leadingIcon = {
                                Icon(Icons.Default.CalendarMonth, null, tint = GoldPrimary)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(
                                onNext = { focusManager.moveFocus(FocusDirection.Down) }
                            ),
                            colors = outlinedTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Nombre y Apellido en Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = primerNombre,
                                onValueChange = { primerNombre = it },
                                label = { Text("Nombre") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                colors = outlinedTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = primerApellido,
                                onValueChange = { primerApellido = it },
                                label = { Text("Apellido") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                colors = outlinedTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // === SECCIÓN: Contacto y Envío ===
                        SectionHeader(title = "Contacto y Envío")

                        // Dirección
                        OutlinedTextField(
                            value = direccion,
                            onValueChange = { direccion = it },
                            label = { Text("Dirección") },
                            placeholder = { Text("Calle, número, depto...") },
                            leadingIcon = {
                                Icon(Icons.Default.Home, null, tint = GoldPrimary)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            colors = outlinedTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Comuna y Teléfono
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = comuna,
                                onValueChange = { comuna = it },
                                label = { Text("Comuna") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                colors = outlinedTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = telefono,
                                onValueChange = { telefono = it },
                                label = { Text("Teléfono") },
                                placeholder = { Text("+56 9...") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Phone,
                                    imeAction = ImeAction.Next
                                ),
                                colors = outlinedTextFieldColors(),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // === SECCIÓN: Datos de Acceso ===
                        SectionHeader(title = "Datos de Acceso")

                        // Correo
                        OutlinedTextField(
                            value = correo,
                            onValueChange = { correo = it },
                            label = { Text("Correo Electrónico") },
                            placeholder = { Text("ejemplo@correo.com") },
                            leadingIcon = {
                                Icon(Icons.Default.Email, null, tint = GoldPrimary)
                            },
                            trailingIcon = {
                                if (correo.isNotEmpty()) {
                                    Icon(
                                        imageVector = if (correoValido) Icons.Default.CheckCircle 
                                            else Icons.Default.Error,
                                        contentDescription = null,
                                        tint = if (correoValido) Success else Error
                                    )
                                }
                            },
                            singleLine = true,
                            isError = correo.isNotEmpty() && !correoValido,
                            supportingText = {
                                Text("Usaremos este correo para tus pedidos")
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            ),
                            colors = outlinedTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Contraseña
                        OutlinedTextField(
                            value = contrasena,
                            onValueChange = { contrasena = it },
                            label = { Text("Contraseña") },
                            leadingIcon = {
                                Icon(Icons.Default.Lock, null, tint = GoldPrimary)
                            },
                            trailingIcon = {
                                IconButton(onClick = { mostrarContrasena = !mostrarContrasena }) {
                                    Icon(
                                        imageVector = if (mostrarContrasena) 
                                            Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = null,
                                        tint = TextSecondary
                                    )
                                }
                            },
                            singleLine = true,
                            visualTransformation = if (mostrarContrasena) 
                                VisualTransformation.None else PasswordVisualTransformation(),
                            isError = contrasena.isNotEmpty() && !contrasenaValida,
                            supportingText = {
                                Text(if (contrasena.isNotEmpty() && !contrasenaValida) 
                                    "Mínimo 6 caracteres" else "Mínimo 6 caracteres")
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() }
                            ),
                            colors = outlinedTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Botón Registrar
                        Button(
                            onClick = {
                                onRegistrar(
                                    rut, primerNombre, primerApellido, fechaNacimiento,
                                    correo, contrasena,
                                    telefono.ifBlank { null },
                                    direccion.ifBlank { null },
                                    comuna.ifBlank { null },
                                    region.ifBlank { null }
                                )
                            },
                            enabled = formularioValido,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldPrimary,
                                contentColor = Color.White,
                                disabledContainerColor = GoldPrimary.copy(alpha = 0.5f)
                            )
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "Crear Cuenta",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Link a Login
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "¿Ya tienes cuenta? ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    TextButton(onClick = onNavigateBack) {
                        Text(
                            text = "Inicia sesión aquí",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = GoldPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }

            // Snackbar de Error
            if (uiState.error != null) {
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    action = {
                        TextButton(onClick = onErrorDismiss) {
                            Text("OK", color = Color.White)
                        }
                    },
                    containerColor = Error,
                    contentColor = Color.White
                ) {
                    Text(uiState.error)
                }
            }

            // Snackbar de Éxito
            if (uiState.mensajeExito != null) {
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    action = {
                        TextButton(onClick = {
                            onSuccessDismiss()
                            onNavigateBack()
                        }) {
                            Text("Ir a Login", color = Color.White)
                        }
                    },
                    containerColor = Success,
                    contentColor = Color.White
                ) {
                    Text(uiState.mensajeExito)
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Column {
        HorizontalDivider(color = GoldPrimary.copy(alpha = 0.3f))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = GoldPrimary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun outlinedTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GoldPrimary,
    focusedLabelColor = GoldPrimary,
    cursorColor = GoldPrimary
)
