# Prueba 5: conexion WiFi y calidad de senal (RSSI)
# Cambia SSID y CLAVE por tu red de 2,4 GHz (por ejemplo, la zona WiFi del celular).
import network
import time

SSID = "NOMBRE_DE_TU_RED"
CLAVE = "CLAVE_DE_TU_RED"

wlan = network.WLAN(network.STA_IF)
wlan.active(True)
if not wlan.isconnected():
    print("Conectando a", SSID, "...")
    wlan.connect(SSID, CLAVE)
    for _ in range(20):
        if wlan.isconnected():
            break
        time.sleep(1)

if not wlan.isconnected():
    print("No se pudo conectar. Revisa nombre, clave y que la red sea de 2,4 GHz.")
else:
    print("Conectado. IP:", wlan.ifconfig()[0])
    for _ in range(10):
        rssi = wlan.status("rssi")
        print("RSSI:", rssi, "dBm", "(bueno)" if rssi >= -70 else "(debil: acerca el ESP32 al router)")
        time.sleep(2)
