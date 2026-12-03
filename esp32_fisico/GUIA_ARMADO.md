# Guía de armado del prototipo AforoIoT

Arma el circuito **por etapas** y prueba cada etapa antes de seguir. Si algo falla, sabrás que el problema está en lo último que conectaste.

> **Regla de oro:** desconecta el cable USB cada vez que agregues o cambies cables. Conéctalo solo para probar.

## Materiales

ESP32 DevKit V1 · HC-SR04 · pulsador · 3 LEDs (verde, amarillo, rojo) · 3 resistencias de 220 Ω · 2 de 1 kΩ · 1 de 2 kΩ (o 2,2 kΩ) · transistor 2N2222 · buzzer activo · condensador de 470 µF · protoboard · cables dupont · cable USB **de datos** · notebook con Thonny.

**Colores de las resistencias:** 220 Ω = rojo-rojo-café · 1 kΩ = café-negro-rojo · 2 kΩ = rojo-negro-rojo · 2,2 kΩ = rojo-rojo-rojo. Si tienes dudas, mídelas con el multímetro en Ω.

---

## Etapa 0. Preparar el ESP32 (sin cables)

1. Instala **Thonny** (thonny.org).
2. Conecta el ESP32 al notebook con el cable USB.
   - Si Windows no lo detecta, instala el driver: **CP210x** (Silicon Labs) o **CH340**, según el chip que diga la placa junto al conector USB.
   - Si aun así no aparece, prueba otro cable: muchos cables solo cargan.
3. En Thonny: **Herramientas → Opciones → Intérprete**
   - Intérprete: **MicroPython (ESP32)**.
   - Puerto: el COM que apareció al conectar la placa.
   - Clic en **«Instalar o actualizar MicroPython (esptool)»** → variante **Espressif · ESP32 / WROOM** → versión más reciente → **Instalar**.
   - Si dice *«Failed to connect»*, mantén presionado el botón **BOOT** de la placa mientras empieza la instalación.
4. Al terminar, en la consola de Thonny (Shell) debe aparecer `>>>`. Escribe `print("hola")` y presiona Enter para comprobarlo.

## Etapa 1. Ubicar el ESP32 y la alimentación

1. Inserta el ESP32 en la protoboard cruzando el canal central. Si no te quedan agujeros libres a los lados (el ESP32 es ancho), usa **dos protoboards juntas**, con una fila de pines en cada una.
2. Conecta el pin **VIN** del ESP32 a la **línea roja (+)** del costado de la protoboard. Esta será la línea de **5 V**.
3. Conecta un pin **GND** del ESP32 a la **línea azul (−)**. Esta será la línea de **GND**.
4. **Condensador de 470 µF:** la pata **larga (+)** a la **línea roja (5 V)** y la pata del lado de la **franja blanca (−)** a la **línea azul (GND)**. ⚠ Si lo pones al revés puede dañarse.

> **Tu protoboard:** el ESP32 quedó con la fila A libre solo en el lado de arriba (VIN, GND, D13…D25). Por eso **todo se conecta a ese lado** y el sensor y el pulsador usan D33, D32 y D13 en vez de D5, D18 y D4 (el código ya está cambiado).

> Los pines pueden estar marcados como **D25** o como **GPIO25**: es lo mismo.

## Etapa 2. Semáforo de LEDs

En cada LED, la pata **larga** es el **+ (ánodo)** y la pata corta es el **− (cátodo)**.

| LED | Conexión |
|---|---|
| Verde | GPIO25 → resistencia 220 Ω → pata larga del LED; pata corta → GND |
| Amarillo | GPIO26 → resistencia 220 Ω → pata larga; pata corta → GND |
| Rojo | GPIO27 → resistencia 220 Ω → pata larga; pata corta → GND |

**Prueba:** abre `1_test_leds.py` en Thonny y presiona **F5**. Cada LED debe encenderse por turno. Si uno no enciende, dalo vuelta.

## Etapa 3. Pulsador de salida

1. Coloca el pulsador cruzando el canal central de la protoboard.
2. Conecta una pata a **GPIO13 (D13)** y la pata del **lado opuesto** (en diagonal) a **GND**. No hace falta resistencia: el ESP32 usa su pull-up interno.

**Prueba:** `2_test_boton.py` → F5 → presiona el botón varias veces. Debe contar una pulsación por cada vez que lo presionas.

## Etapa 4. Buzzer con transistor

**Patas del 2N2222** (encapsulado plástico negro): con la **cara plana mirando hacia ti** y las patas hacia abajo, de izquierda a derecha son **E – B – C** (emisor, base, colector).

> ⚠ Si te entregaron un **BC547**, el orden es al revés: **C – B – E**. Revisa el nombre impreso en el transistor.

| Desde | Hasta |
|---|---|
| GPIO14 | resistencia de 1 kΩ → **B** (base) del transistor |
| **E** (emisor) | GND |
| **C** (colector) | pata **−** del buzzer |
| Pata **+** del buzzer (la más larga o la marcada con «+») | línea de **5 V** (VIN) |

**Prueba:** `3_test_buzzer.py` → F5 → deben sonar 3 pitidos.

## Etapa 5. Sensor ultrasónico HC-SR04 con divisor de voltaje

⚠ **Importante:** el pin ECHO entrega 5 V y el ESP32 solo soporta 3,3 V. **No conectes ECHO directo al ESP32**: usa el divisor.

| Pin del HC-SR04 | Conexión |
|---|---|
| VCC | línea de **5 V** (VIN) |
| GND | línea de GND |
| TRIG | **GPIO33 (D33)** directo |
| ECHO | resistencia **1 kΩ** → una fila libre de la protoboard (el **nodo**) |
| Nodo | cable a **GPIO32 (D32)** y resistencia **2 kΩ** a GND |

Es decir: `ECHO —[1 kΩ]— nodo —[2 kΩ]— GND`, y del nodo sale un cable a GPIO32 (D32).

**Verificación del divisor (para la prueba P2 del informe):** antes de conectar el sensor, pon el extremo libre de la resistencia de 1 kΩ en la línea de 5 V y mide con el multímetro (V DC) entre el nodo y GND. Debe dar entre **3,2 y 3,4 V**. Después vuelve a conectarlo a ECHO.

**Prueba:** `4_test_sensor.py` → F5 → acerca y aleja la mano. Anota las distancias medidas a 20, 50 y 100 cm usando una huincha (prueba P1 del informe).

## Etapa 6. Conexión WiFi

El ESP32 solo funciona con WiFi de **2,4 GHz** y **no** puede usar redes con página de inicio de sesión (como la WiFi de INACAP). Usa la **zona WiFi de tu celular** configurada en 2,4 GHz.

**Prueba:** en `5_test_wifi.py`, cambia `SSID` y `CLAVE` → F5. Debe mostrar una IP y un RSSI de −70 dBm o mejor (prueba V4 del informe).

## Etapa 7. Programa final con AWS IoT Core

1. **secrets.py (certificados):**
   - Si ya lo tienes del proyecto de Wokwi, cópialo a esta carpeta.
   - Si no, ejecuta en el PC, con los 3 archivos que te entregó AWS:
     `python crear_secrets.py AmazonRootCA1.pem xxxx-certificate.pem.crt xxxx-private.pem.key`
2. En `main.py` de esta carpeta, cambia `WIFI_SSID` y `WIFI_PASS` por los de tu zona WiFi.
3. Copia ambos archivos al ESP32: en Thonny, abre cada uno → **Archivo → Guardar como… → Dispositivo MicroPython** con el **mismo nombre** (`main.py` y `secrets.py`).
4. Presiona el botón **EN/RST** de la placa. En el Shell debe aparecer:
   `[mqtt] conectando...` → `[mqtt] conectado`
5. Pasa la mano frente al sensor: se imprime un evento JSON de `entrada` y el LED cambia según la ocupación.
6. Abre la app → inicia sesión como admin → **Dispositivo ESP32**: el contador debe cambiar en vivo (prueba A5). Prueba también Bloquear, + / − del aforo y Reiniciar (prueba A6).

> Si aparece `[ntp] sin hora todavia` muchas veces, la red no tiene salida a Internet. Si aparece un error de TLS o de conexión rechazada, revisa que `secrets.py` corresponda a un certificado **activo** en AWS.

## Etapa 8. Medir el consumo (Tabla 21 del informe)

No se puede intercalar el multímetro en el cable USB, así que se alimenta la placa por VIN:

1. Desconecta el USB.
2. Usa la **fuente de laboratorio** a **5 V** (o un cargador con cables). Conecta el **−** de la fuente a GND.
3. Multímetro en **corriente DC (mA)**, con la punta roja en el conector **mA**. Conéctalo **en serie**: **+ de la fuente → punta roja; punta negra → VIN**.
4. Espera 1 minuto a que se conecte y anota la corriente promedio. Si la fuente muestra la corriente, puedes leerla directo ahí.
5. **Para el escenario «sin optimizar»:** en `main.py` comenta estas dos líneas con `#`, guarda en el dispositivo y repite la medición:
   - `machine.freq(80000000)`
   - `wlan.config(pm=network.WLAN.PM_POWERSAVE)`

   Al terminar, quita los `#` y vuelve a guardar.
6. Mide también con el aforo completo (LED rojo encendido y buzzer sonando).

---

## Si algo no funciona

| Síntoma | Revisa |
|---|---|
| Thonny no ve el puerto | Cable de datos, driver CP210x/CH340, otro puerto USB |
| El ESP32 se reinicia solo | Condensador de 470 µF, cable USB corto, cargador de al menos 1 A |
| El sensor siempre da −1 | VCC a 5 V (no a 3V3), TRIG en D33, ECHO por el divisor a D32 |
| El sensor cuenta dos veces | Mantén la mano quieta; el programa espera 1,5 s entre entradas |
| El buzzer suena siempre | Patas del transistor invertidas (revisa E-B-C) |
| No conecta a WiFi | Red de 2,4 GHz, nombre y clave exactos, sin portal de inicio de sesión |

## Fotos y videos para el informe

- **Foto del circuito completo** (Figura 3 del informe).
- **Capturas del Shell de Thonny** con las pruebas (P1–P10).
- **Video:** muestra la protoboard y la app en el mismo cuadro, haz entradas y salidas, bloquea desde la app y muestra el aforo completo.
