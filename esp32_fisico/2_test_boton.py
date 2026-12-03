# Prueba 2: pulsador de salida (GPIO13 a GND, pull-up interno)
# Presiona el boton varias veces durante 20 segundos.
from machine import Pin
import time

btn = Pin(13, Pin.IN, Pin.PULL_UP)
contador = 0
anterior = 1
ultimo = 0
fin = time.ticks_add(time.ticks_ms(), 20000)

print("Presiona el boton (20 s)...")
while time.ticks_diff(fin, time.ticks_ms()) > 0:
    v = btn.value()
    ahora = time.ticks_ms()
    if v == 0 and anterior == 1 and time.ticks_diff(ahora, ultimo) > 250:
        ultimo = ahora
        contador += 1
        print("Pulsacion", contador)
    anterior = v
    time.sleep_ms(10)

print("Total de pulsaciones:", contador)
print("Si cuenta sin presionar o nunca cuenta: el boton debe ir entre GPIO13 y GND, en patas de lados opuestos.")
