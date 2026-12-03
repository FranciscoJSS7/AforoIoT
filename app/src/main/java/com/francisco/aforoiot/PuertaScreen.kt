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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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

/**
 * MODO PUERTA: pantalla de la entrada, conectada al ESP32 real por MQTT.
 * Muestra el mismo semáforo que los LEDs del prototipo y permite registrar entradas y salidas
 * desde el teléfono (el sensor ultrasónico está en el ESP32): cada una se envía como comando al ESP32,
 * que es quien lleva el conteo, aplica el aforo y el bloqueo, y publica el nuevo estado.
 */
@Composable
fun PuertaScreen(modifier: Modifier = Modifier, onVolver: () -> Unit) {
    val sala = rememberSalaEsp32()
    var mensaje by remember { mutableStateOf("") }

    val registrar: (Boolean) -> Unit = { entrada ->
        val s = sala
        mensaje = when {
            s == null -> "Sin estado del ESP32 todavía"
            entrada && (s.bloqueado || s.llena) -> "Acceso denegado"
            !entrada && s.actual <= 0 -> "No hay personas dentro"
            MqttRepo.esp32Online == false -> "ESP32 desconectado: se enviará al reconectar"
            entrada -> "Entrada enviada al ESP32"
            else -> "Salida enviada al ESP32"
        }
        // Se envía igual cuando hay aforo completo: el ESP32 registra el «rechazado» y pita
        if (s != null && (entrada || s.actual > 0)) {
            if (entrada) MqttRepo.entrada() else MqttRepo.salida()
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onVolver) { Text("← Volver") }
            Spacer(Modifier.weight(1f))
            Text("Modo Puerta", fontWeight = FontWeight.Bold)
        }
        EstadoConexion(Modifier.fillMaxWidth())

        if (sala == null) {
            Spacer(Modifier.height(40.dp))
            Text("Esperando el estado del ESP32...")
            return@Column
        }

        Spacer(Modifier.height(16.dp))

        // Semáforo grande: lo que vería la persona en la entrada
        val color = colorAforo(sala)
        val estado = when {
            sala.bloqueado -> "ACCESO BLOQUEADO"
            sala.llena -> "AFORO COMPLETO\nNO PASAR"
            else -> "PUEDE PASAR"
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(color, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(estado, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Text("${sala.actual} / ${sala.maximo}", color = Color.White, fontSize = 56.sp, fontWeight = FontWeight.Bold)
                Text("personas", color = Color.White)
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(mensaje, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { registrar(true) },
                modifier = Modifier.weight(1f).height(64.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Verde)
            ) { Text("+ Entra", fontSize = 20.sp) }
            Button(
                onClick = { registrar(false) },
                modifier = Modifier.weight(1f).height(64.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Rojo)
            ) { Text("− Sale", fontSize = 20.sp) }
        }

    }
}
