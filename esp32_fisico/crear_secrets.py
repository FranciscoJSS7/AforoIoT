"""
Crea secrets.py para el ESP32 a partir de los certificados que entrega AWS IoT Core.
Se ejecuta en el PC (no en el ESP32):

    python crear_secrets.py AmazonRootCA1.pem xxxx-certificate.pem.crt xxxx-private.pem.key

Convierte cada PEM a DER (los bytes que espera main.py) y escribe secrets.py en esta carpeta.
secrets.py contiene la clave privada: NO lo subas a GitHub ni lo compartas.
"""
import base64
import sys


def pem_a_der(ruta):
    with open(ruta, encoding="ascii") as f:
        lineas = [l.strip() for l in f if l.strip() and not l.startswith("-----")]
    return base64.b64decode("".join(lineas))


if len(sys.argv) != 4:
    print(__doc__)
    sys.exit(1)

ca, cert, key = (pem_a_der(r) for r in sys.argv[1:4])
with open("secrets.py", "w", encoding="ascii") as f:
    f.write("# Certificados de AWS IoT Core en formato DER. NO subir a GitHub.\n")
    f.write("CA = %r\n" % ca)
    f.write("CERT = %r\n" % cert)
    f.write("KEY = %r\n" % key)
print("secrets.py creado (CA %d bytes, CERT %d bytes, KEY %d bytes)" % (len(ca), len(cert), len(key)))
