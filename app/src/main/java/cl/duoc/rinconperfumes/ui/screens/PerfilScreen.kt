package cl.duoc.rinconperfumes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.rinconperfumes.model.Cliente
import cl.duoc.rinconperfumes.model.Usuario
import cl.duoc.rinconperfumes.ui.theme.*

@Composable
fun PerfilScreen(
    usuario: Usuario?,
    cliente: Cliente?,
    onLogout: () -> Unit,
    onEditarPerfil: () -> Unit,
    onAbrirQrScanner: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBackground)
            .verticalScroll(rememberScrollState())
    ) {
        // Header con avatar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavbarBackground)
                .padding(vertical = 32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(GoldPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = usuario?.nombre?.firstOrNull()?.uppercase() ?: "U",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = NavbarBackground
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Nombre
                Text(
                    text = "${cliente?.primerNombre ?: ""} ${cliente?.primerApellido ?: ""}".trim()
                        .ifBlank { usuario?.nombre ?: "Usuario" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                // Email
                Text(
                    text = usuario?.correo ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextLight
                )
            }
        }

        // Contenido
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Card de información
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Información Personal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (cliente != null) {
                        InfoRow(
                            icon = Icons.Default.Badge,
                            label = "RUT",
                            value = cliente.rut ?: "No registrado"
                        )
                        InfoRow(
                            icon = Icons.Default.Phone,
                            label = "Teléfono",
                            value = cliente.telefono ?: "No registrado"
                        )
                        InfoRow(
                            icon = Icons.Default.LocationOn,
                            label = "Dirección",
                            value = cliente.direccion ?: "No registrada"
                        )
                        InfoRow(
                            icon = Icons.Default.Map,
                            label = "Comuna",
                            value = cliente.comuna ?: "No registrada"
                        )
                        InfoRow(
                            icon = Icons.Default.Flag,
                            label = "Región",
                            value = cliente.region ?: "No registrada"
                        )
                    } else {
                        Text(
                            text = "No hay información del cliente",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Opciones
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column {
                    // Editar perfil
                    OptionItem(
                        icon = Icons.Default.Edit,
                        title = "Editar Perfil",
                        subtitle = "Actualiza tu información",
                        onClick = onEditarPerfil
                    )

                    HorizontalDivider(color = BorderLight)

                    // Escanear QR (para empleados)
                    OptionItem(
                        icon = Icons.Default.QrCodeScanner,
                        title = "Validar Retiro (QR)",
                        subtitle = "Escanear código de cliente",
                        onClick = onAbrirQrScanner,
                        iconTint = Info
                    )

                    HorizontalDivider(color = BorderLight)

                    // Cerrar sesión
                    OptionItem(
                        icon = Icons.Default.Logout,
                        title = "Cerrar Sesión",
                        subtitle = "Salir de tu cuenta",
                        onClick = onLogout,
                        iconTint = Error
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Versión
            Text(
                text = "Versión 1.0.0",
                style = MaterialTheme.typography.bodySmall,
                color = TextLight,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = GoldPrimary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun OptionItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    iconTint: Color = GoldPrimary
) {
    Surface(
        onClick = onClick,
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextLight
            )
        }
    }
}