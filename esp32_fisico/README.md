# ESP32 físico (Unidad 4)

Versión del dispositivo de puerta armada en una protoboard real, con el mismo programa que la simulación de Wokwi (`wokwi_py/`), pero con los pines y las protecciones eléctricas del circuito físico.

## Pines

| Pieza | Pin ESP32 | Notas |
|---|---|---|
| LED verde / amarillo / rojo | D25 / D26 / D27 | resistencia de 220 Ω cada uno |
| Botón (salidas) | D13 | pull-up interno; el otro lado a GND |
| HC-SR04 TRIG | D33 | directo |
| HC-SR04 ECHO | D32 | **por divisor 1 kΩ / 2 kΩ** (5 V → 3,3 V) |
| Buzzer | D14 | por transistor 2N2222 (base con 1 kΩ) |
| Alimentación | VIN / GND | condensador cerámico 0,47 µF entre + y − |
| D12 | — | queda libre (pin de arranque del ESP32) |

Plantilla de armado: [`plantilla_armado_v2.png`](plantilla_armado_v2.png) y [`PLANTILLA_ARMADO.md`](PLANTILLA_ARMADO.md). Guía paso a paso: [`GUIA_ARMADO.md`](GUIA_ARMADO.md). Diagrama equivalente para Wokwi: [`diagram_wokwi.json`](diagram_wokwi.json).

## Archivos

| Archivo | Uso |
|---|---|
| `main.py` | Programa final (MQTT con AWS IoT Core, cola sin conexión, semáforo, comandos) |
| `1_test_leds.py` … `5_test_wifi.py` | Pruebas de cada parte por separado (se corren con F5 en Thonny) |
| `crear_secrets.py` | Convierte los certificados de AWS (PEM) en `secrets.py` |

## Cómo cargarlo

1. Instalar MicroPython en el ESP32 (Thonny → Herramientas → Opciones → Intérprete → Instalar MicroPython, variante ESP32/WROOM).
2. En `main.py`, poner `WIFI_SSID` y `WIFI_PASS` de una red de 2,4 GHz sin portal de inicio de sesión.
3. Generar `secrets.py` con los certificados de AWS:
   `python crear_secrets.py AmazonRootCA1.pem xxxx-certificate.pem.crt xxxx-private.pem.key`
4. Copiar `main.py` y `secrets.py` al ESP32 (Thonny → Guardar como → Dispositivo MicroPython, o `mpremote cp main.py :main.py + cp secrets.py :secrets.py`).
5. Presionar EN: debe aparecer `[mqtt] conectado`.

`secrets.py`, los certificados y las claves están en `.gitignore`: **no se suben al repositorio**.

## Cambios respecto de la versión de Wokwi

- Pines del sensor y del botón: TRIG D5→D33, ECHO D18→D32, botón D4→D13 (lado de la placa con espacio libre en la protoboard).
- Lectura del HC-SR04 más robusta: espera a que termine el eco anterior y descarta lecturas menores a 2 cm.
- Reconexión WiFi corregida: no reintenta mientras un intento sigue en curso (evitaba `Wifi Internal State Error`).
