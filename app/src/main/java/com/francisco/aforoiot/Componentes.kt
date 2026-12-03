package com.francisco.aforoiot

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp

val Verde = Color(0xFF2E7D32)
val Amarillo = Color(0xFFF9A825)
val Rojo = Color(0xFFC62828)
val Gris = Color(0xFF616161)

/** Color según qué tan llena está la sala */
fun colorAforo(sala: Sala): Color = when {
    sala.bloqueado -> Gris
    sala.porcentaje >= 1f -> Rojo
    sala.porcentaje >= 0.8f -> Amarillo
    else -> Verde
}

/**
 * Estado de la sala según el ESP32 (MQTT). Las pantallas Puerta y Administrador usan esta
 * misma fuente que la pantalla Dispositivo ESP32, así las tres muestran el aforo real del prototipo.
 */
@Composable
fun rememberSalaEsp32(): Sala? {
    val contexto = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.LaunchedEffect(Unit) { MqttRepo.conectar(contexto) }
    val d = MqttRepo.dispositivo ?: return null
    return Sala("Sala 1 · ESP32", d.actual.toLong(), d.maximo.toLong(), d.bloqueado)
}

/** Barra pequeña con el estado de la conexión: broker y ESP32. */
@Composable
fun EstadoConexion(modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    val (texto, color) = when {
        MqttRepo.conexion != "Conectado" -> "Broker: ${MqttRepo.conexion}" to Amarillo
        MqttRepo.esp32Online == true -> "● ESP32 en línea" to Verde
        MqttRepo.esp32Online == false -> "● ESP32 desconectado (los comandos se envían al reconectar)" to Rojo
        else -> "Esperando al ESP32..." to Gris
    }
    androidx.compose.material3.Text(
        texto, color = color, modifier = modifier,
        style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
    )
}

@androidx.compose.runtime.Composable
fun CargandoScreen(modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier) {
    androidx.compose.foundation.layout.Box(
        modifier.then(androidx.compose.ui.Modifier.fillMaxSize()),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) { androidx.compose.material3.CircularProgressIndicator() }
}

/** Usuario autenticado pero sin rol: no puede hacer nada hasta que un administrador le asigne uno. */
@androidx.compose.runtime.Composable
fun SinRolScreen(modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier, onCerrarSesion: () -> Unit) {
    androidx.compose.foundation.layout.Column(
        modifier.then(androidx.compose.ui.Modifier.fillMaxSize().padding(24.dp)),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
    ) {
        androidx.compose.material3.Text("Usuario sin rol asignado")
        androidx.compose.material3.Text("Pide a un administrador que te asigne el rol \"admin\" o \"puerta\".")
        androidx.compose.material3.OutlinedButton(onClick = onCerrarSesion) { androidx.compose.material3.Text("Cerrar sesión") }
    }
}
