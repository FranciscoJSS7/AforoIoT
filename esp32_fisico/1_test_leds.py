# Prueba 1: semaforo de LEDs (GPIO25 verde, GPIO26 amarillo, GPIO27 rojo)
# En Thonny: abrir este archivo y presionar F5. No hace falta guardarlo en el ESP32.
from machine import Pin
import time

leds = [("verde", Pin(25, Pin.OUT)), ("amarillo", Pin(26, Pin.OUT)), ("rojo", Pin(27, Pin.OUT))]

for vuelta in range(3):
    for nombre, led in leds:
        print("Encendiendo LED", nombre)
        led.on()
        time.sleep(0.7)
        led.off()

print("Listo. Si un LED no encendio: dalo vuelta (pata larga = +, hacia la resistencia).")
