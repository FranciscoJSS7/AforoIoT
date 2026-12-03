# Prueba 3: buzzer activo con transistor 2N2222 (base por 1 kOhm a GPIO14)
from machine import Pin
import time

buzzer = Pin(14, Pin.OUT)
for i in range(3):
    print("Pitido", i + 1)
    buzzer.on()
    time.sleep_ms(150)
    buzzer.off()
    time.sleep_ms(200)

print("Si no suena: revisa la orientacion del transistor y que el + del buzzer vaya a 5 V (VIN).")
