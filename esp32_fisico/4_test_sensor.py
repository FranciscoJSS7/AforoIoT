# Prueba 4: sensor HC-SR04 (TRIG GPIO33, ECHO por divisor a GPIO32)
# Pon la mano frente al sensor a distintas distancias durante 30 segundos.
from machine import Pin, time_pulse_us
import time

trig = Pin(33, Pin.OUT)
echo = Pin(32, Pin.IN)


def distancia_cm():
    # Espera a que ECHO termine el pulso anterior (algunos sensores lo dejan alto mucho rato)
    t0 = time.ticks_ms()
    while echo.value() == 1:
        if time.ticks_diff(time.ticks_ms(), t0) > 60:
            return -1
    trig.off()
    time.sleep_us(2)
    trig.on()
    time.sleep_us(10)
    trig.off()
    us = time_pulse_us(echo, 1, 30000)
    if us <= 0:
        return -1
    d = us * 0.0343 / 2
    return d if d >= 2 else -1   # menos de 2 cm = lectura falsa


fin = time.ticks_add(time.ticks_ms(), 30000)
while time.ticks_diff(fin, time.ticks_ms()) > 0:
    d = distancia_cm()
    if d < 0:
        print("Sin lectura (-1): revisa TRIG (D33), ECHO (D32), VCC a 5 V y GND")
    else:
        print("Distancia: %.1f cm %s" % (d, "<-- CERCA (contaria una entrada)" if d < 50 else ""))
    time.sleep_ms(500)
