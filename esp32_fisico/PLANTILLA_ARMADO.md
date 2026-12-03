# Plantilla de armado AforoIoT (desde cero)

Mira el dibujo **`plantilla_armado_v2.png`** mientras armas: cada cable tiene un código (P1, L1, S3…) en sus dos puntas.

## Lista rápida de cables (marca cada uno al ponerlo)

| ✔ | Cable | Desde | Hasta |
|---|---|---|---|
| ☐ | **P1** | pin VIN | raya + |
| ☐ | **P2** | pin GND | raya − |
| ☐ | **P3** | raya + en el 29 | raya + en el 31 |
| ☐ | **P4** | raya − en el 29 | raya − en el 31 |
| ☐ | **L1** | pin D25 | 20 H |
| ☐ | **L2** | pin D26 | 32 H |
| ☐ | **L3** | pin D27 | 40 H |
| ☐ | **B1** | pin D13 | 50 H |
| ☐ | **B2** | 52 A | raya − en el 55 |
| ☐ | **S1** | 18 B (VCC del sensor) | raya + en el 14 |
| ☐ | **S2** | 21 B (GND del sensor) | raya − en el 17 |
| ☐ | **S3** | pin D33 | 19 C (TRIG) |
| ☐ | **S4** | pin D32 | 24 E (nodo R4/R5) |
| ☐ | **S5** | 28 E | raya − en el 27 |
| ☐ | Z1 *(opc.)* | pin D14 | 30 E |
| ☐ | Z2 *(opc.)* | 33 E (emisor) | raya − |
| ☐ | Z3 *(opc.)* | 35 A (colector) | 38 A (− del buzzer) |
| ☐ | Z4 *(opc.)* | 41 A (+ del buzzer) | raya + en el 43 |

"Pin X" = el agujero libre justo encima de ese pin del ESP32. **D12 queda libre.**

## Antes de empezar: cómo leer la plantilla

- **Número** = los números impresos **ARRIBA de la tira del ESP32** (0, 5, 10, 15…). **Ignora los números de abajo**, que van al revés.
- **Zona de arriba** = las 5 filas entre la raya azul y la ranura (J, I, H, G, F).
- **Zona de abajo** = las 5 filas bajo la ranura (E, D, C, B, A).
- Los 5 agujeros con el **mismo número** dentro de una zona están **unidos**. Las 2 patas de una pieza van siempre en **números distintos**.
- **Raya + (roja)** y **raya − (azul)** = las dos filas largas pegadas a la tira del ESP32, arriba.
- **"Pin X"** = el agujero libre que queda justo **encima** de ese pin del ESP32.
- **USB desconectado** mientras pones piezas. Solo se conecta para probar.

Orden de los pines de arriba del ESP32 (de izquierda a derecha):
`VIN · GND · D13 · D12 · D14 · D27 · D26 · D25 · D33 · D32 · D35 · D34 · VN · VP · EN`

---

## Paso 1. Alimentación (siempre primero)

| ✔ | Pieza | Desde | Hasta |
|---|---|---|---|
| ☐ | Cable rojo | pin **VIN** | **raya +** |
| ☐ | Cable negro | pin **GND** | **raya −** |
| ☐ | Condensador (café) | **raya +** | **raya −** (al lado) |
| ☐ | Cable puente rojo | **raya +** número 29 | **raya +** número 31 |
| ☐ | Cable puente negro | **raya −** número 29 | **raya −** número 31 |

Los puentes existen porque las rayas están **cortadas en el 30**. Así funcionan en todo el largo.

**Prueba:** USB conectado, multímetro en 20 V⎓ entre la raya + y la raya −. Debe dar **≈ 5 V**.

## Paso 2. Semáforo (zona de arriba)

| ✔ | Pieza | Posición |
|---|---|---|
| ☐ | Cable **pin D25** | → número **20** |
| ☐ | Resistencia 220 Ω | número **20** → número **24** (acostada) |
| ☐ | LED **verde** | pata larga en número **24**, pata corta en **raya −** |
| ☐ | Cable **pin D26** | → número **32** |
| ☐ | Resistencia 220 Ω | número **32** → número **36** |
| ☐ | LED **amarillo** | pata larga en número **36**, pata corta en **raya −** |
| ☐ | Cable **pin D27** | → número **40** |
| ☐ | Resistencia 220 Ω | número **40** → número **44** |
| ☐ | LED **rojo** | pata larga en número **44**, pata corta en **raya −** |

**Prueba:** `1_test_leds.py` → F5. Verde → amarillo → rojo.

## Paso 3. Botón (cruza la ranura)

| ✔ | Pieza | Posición |
|---|---|---|
| ☐ | Botón | **cruzando la ranura**, números **50 a 52** (2 patas arriba y 2 abajo) |
| ☐ | Cable **pin D13** | → número **50**, **zona de arriba** |
| ☐ | Cable negro | número **52**, **zona de abajo** → **raya −** |

**Prueba:** el programa de los 1 y 0 (suelto = 1, apretado = 0) o `2_test_boton.py`. Si siempre da 0, **gira el botón un cuarto de vuelta**.

## Paso 4. Sensor HC-SR04 (zona de abajo)

| ✔ | Pieza | Posición |
|---|---|---|
| ☐ | Sensor | patas en la **fila de más abajo (A)**: **VCC 18, TRIG 19, ECHO 20, GND 21**, con los ojos hacia afuera |
| ☐ | Cable rojo | número **18** → **raya +** |
| ☐ | Cable negro | número **21** → **raya −** |
| ☐ | Cable **pin D33** | → número **19** |
| ☐ | Resistencia **1 kΩ** | número **20** → número **24** |
| ☐ | Resistencia **2 kΩ** | número **24** → número **28** |
| ☐ | Cable **pin D32** | → número **24** (el "nodo", entre las dos resistencias) |
| ☐ | Cable negro | número **28** → **raya −** |

⚠ El ECHO **nunca** va directo al ESP32: siempre pasa por la 1 kΩ.

**Prueba:** `4_test_sensor.py` → F5. Acerca y aleja la mano.

## Paso 5. Buzzer con transistor (opcional, al final)

| ✔ | Pieza | Posición |
|---|---|---|
| ☐ | Transistor 2N2222A | **cara plana hacia abajo** (hacia el sensor): **E 33, B 34, C 35** |
| ☐ | Cable **pin D14** | → número **30** |
| ☐ | Resistencia **1 kΩ** | número **30** → número **34** (la base, B) |
| ☐ | Cable negro | número **33** (E) → **raya −** |
| ☐ | Buzzer | pata **−** en número **38**, pata **+ (⊕)** en número **41** |
| ☐ | Cable corto | número **35** (C) → número **38** (− del buzzer) |
| ☐ | Cable rojo | número **41** (+ del buzzer) → **raya +** |

**Prueba:** `3_test_buzzer.py` → F5. Si no suena, prueba el código PWM.

## Paso 6. Programa final

Cuando todo funcione: `main.py` y `secrets.py` al ESP32 (Etapa 7 de `GUIA_ARMADO.md`).
