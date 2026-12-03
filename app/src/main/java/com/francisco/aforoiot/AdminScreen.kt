package com.francisco.aforoiot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * MODO ADMINISTRADOR (antes también "Dispositivo ESP32"): monitorea el aforo real del ESP32 y lo CONTROLA por MQTT
 * (aforo máximo, bloqueo del acceso y reinicio del conteo). El historial viene de Firestore,
 * donde la app guarda cada evento que publica el ESP32; marca los alterados (⚠, suma chk) y los pendientes (☁).
 */
@Composable
fun AdminScreen(modifier: Modifier = Modifier, onVolver: () -> Unit) {
    val sala = rememberSalaEsp32()

    // Historial: últimos eventos guardados en Firestore (con caché sin conexión)
    var eventos by remember { mutableStateOf(listOf<EventoGuardado>()) }
    var desdeCache by remember { mutableStateOf(false) }
    DisposableEffect(Unit) {
        val reg = HistorialRepo.escuchar { lista, cache -> eventos = lista; desdeCache = cache }
        onDispose { reg.remove() }
    }

    Column(modifier = modifier.fillMaxSize().padding(20.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onVolver) { Text("← Volver") }
            Spacer(Modifier.weight(1f))
            Text("Administrador", fontWeight = FontWeight.Bold)
        }
        EstadoConexion(Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        if (sala == null) {
            Text("Esperando el estado del ESP32...")
        } else {
            // Alerta
            val color = colorAforo(sala)
            val alerta = when {
                sala.bloqueado -> "Acceso bloqueado manualmente"
                sala.porcentaje >= 1f -> "⚠ ALERTA: aforo máximo alcanzado"
                sala.porcentaje >= 0.8f -> "Atención: sobre el 80% del aforo"
                else -> null
            }
            alerta?.let {
                Box(
                    Modifier.fillMaxWidth().background(color, RoundedCornerShape(12.dp)).padding(12.dp)
                ) { Text(it, color = Color.White, fontWeight = FontWeight.Bold) }
                Spacer(Modifier.height(12.dp))
            }

            // Monitoreo
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(sala.nombre, style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text("${sala.actual}", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = color)
                        Text(" / ${sala.maximo} personas", modifier = Modifier.padding(bottom = 10.dp))
                    }
                    LinearProgressIndicator(
                        progress = { sala.porcentaje.coerceIn(0f, 1f) },
                        color = color,
                        modifier = Modifier.fillMaxWidth().height(10.dp)
                    )
                    Text("${(sala.porcentaje * 100).toInt()}% de ocupación", style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Control (comandos MQTT al ESP32)
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Aforo máximo", modifier = Modifier.weight(1f))
                        OutlinedButton(onClick = { MqttRepo.cambiarMaximo(sala.maximo.toInt() - 1) }) { Text("−") }
                        Text("  ${sala.maximo}  ", fontWeight = FontWeight.Bold)
                        OutlinedButton(onClick = { MqttRepo.cambiarMaximo(sala.maximo.toInt() + 1) }) { Text("+") }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Bloquear acceso", modifier = Modifier.weight(1f))
                        Switch(checked = sala.bloqueado, onCheckedChange = { MqttRepo.bloquear(it) })
                    }
                    TextButton(onClick = { MqttRepo.reiniciar() }) { Text("Reiniciar conteo a 0") }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text("Historial", style = MaterialTheme.typography.titleMedium)
        val pendientes = eventos.count { it.pendiente }
        Text(
            when {
                pendientes > 0 -> "☁ $pendientes pendiente(s) de sincronizar"
                desdeCache -> "Mostrando datos guardados en el teléfono (sin conexión)"
                else -> "Sincronizado · ${MqttRepo.BASE}"
            },
            style = MaterialTheme.typography.bodySmall
        )

        val formato = remember { SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault()) }
        LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
            items(eventos) { ev ->
                val (icono, texto) = when (ev.evento) {
                    "entrada" -> "🟢" to "Entrada"
                    "salida" -> "🔴" to "Salida"
                    "rechazado" -> "⛔" to "Entrada rechazada"
                    else -> "⚙" to "Ajuste"
                }
                val hora = if (ev.ts > 0) formato.format(Date(ev.ts * 1000)) else "--"
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("$icono $texto  (${ev.actual}/${ev.maximo})${if (ev.integro) "" else "  ⚠ datos alterados"}${if (ev.pendiente) "  ☁" else ""}")
                    Text(hora, style = MaterialTheme.typography.bodySmall)
                }
                HorizontalDivider()
            }
        }
    }
}
