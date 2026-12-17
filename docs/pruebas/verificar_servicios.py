import argparse
import json
from urllib.request import Request, urlopen
from urllib.error import HTTPError
from uuid import uuid4

parser = argparse.ArgumentParser()
parser.add_argument("--clave-demo", required=True)
parser.add_argument("--cuentas", default="http://127.0.0.1:8081")
parser.add_argument("--preventivo", default="http://127.0.0.1:8080")
args = parser.parse_args()
cuentas, preventivo = args.cuentas.rstrip("/"), args.preventivo.rstrip("/")
total = 0

def solicitar(metodo, url, esperado, datos=None, token=None):
    global total
    headers = {}
    if datos is not None:
        headers["Content-Type"] = "application/json"
    if token:
        headers["Authorization"] = f"Bearer {token}"
    req = Request(url, json.dumps(datos).encode() if datos is not None else None,
                  headers, method=metodo)
    try:
        respuesta = urlopen(req, timeout=12)
    except HTTPError as error:
        respuesta = error
    with respuesta:
        if respuesta.status != esperado:
            raise RuntimeError(f"{metodo} {url}: HTTP {respuesta.status}, esperado {esperado}")
        contenido = respuesta.read()
    total += 1
    print(f"{esperado} {metodo} {url}", flush=True)
    return json.loads(contenido) if contenido else None

usuario = "eft." + uuid4().hex[:10]
clave = "PruebaEft2026"
registro = solicitar("POST", f"{cuentas}/cuentas/registro", 201,
                     {"usuario":usuario, "nombre":"Persona QA", "clave":clave})
assert registro["cuenta"]["rol"] == "PARTICIPANTE" and len(registro["codigoRecuperacion"]) == 32
token = registro["token"]
nombre = solicitar("PUT", f"{cuentas}/cuentas/me", 200, {"nombre":"Perfil actualizado"}, token)
assert nombre["nombre"] == "Perfil actualizado"
solicitar("GET", f"{preventivo}/perfiles", 401)
perfil = solicitar("POST", f"{preventivo}/perfiles", 201, {"nombre":"Perfil QA","nivelExperiencia":"Básico"}, token)
url_perfil = f"{preventivo}/perfiles/{perfil['id']}"
detalle = solicitar("PUT", url_perfil, 200, {"nombre":"Perfil remoto editado","nivelExperiencia":"Medio"}, token)
assert detalle["nombre"] == "Perfil remoto editado"
solicitar("GET", url_perfil, 200, token=token)
equipo = solicitar("POST", f"{preventivo}/dispositivos", 201,
                   {"perfilId":perfil["id"],"nombre":"Portátil QA","tipo":"PC","sistemaOperativo":"Windows"}, token)
url_equipo = f"{preventivo}/dispositivos/{equipo['id']}"
equipo = solicitar("PUT", url_equipo, 200,
                   {"perfilId":perfil["id"],"nombre":"Portátil QA","tipo":"PC","sistemaOperativo":"Linux"}, token)
assert equipo["sistemaOperativo"] == "Linux"
datos = {"perfilId":perfil["id"],"dispositivoId":equipo["id"],"respuestasSeguras":2,"recomendaciones":"Activar MFA"}
evaluacion = solicitar("POST", f"{preventivo}/evaluaciones", 201, datos, token)
assert evaluacion["nivelRiesgo"] == "Riesgo alto"
url_evaluacion = f"{preventivo}/evaluaciones/{evaluacion['id']}"
datos["respuestasSeguras"] = 5
evaluacion = solicitar("PUT", url_evaluacion, 200, datos, token)
assert evaluacion["nivelRiesgo"] == "Riesgo bajo"
for ruta in ("dispositivos", "evaluaciones", f"evaluaciones/perfil/{perfil['id']}", f"evaluaciones/dispositivo/{equipo['id']}"):
    solicitar("GET", f"{preventivo}/{ruta}", 200, token=token)
solicitar("DELETE", url_equipo, 409, token=token)
otros = {}
for rol in ("participante","asesor","auditor","administrador"):
    sesion = solicitar("POST", f"{cuentas}/cuentas/sesion", 200, {"usuario":rol,"clave":args.clave_demo})
    assert sesion["cuenta"]["rol"] == rol.upper()
    otros[rol] = sesion["token"]
solicitar("GET", url_perfil, 404, token=otros["participante"])
solicitar("GET", url_perfil, 200, token=otros["auditor"])
solicitar("PUT", url_perfil, 403, {"nombre":"Bloqueado","nivelExperiencia":"Básico"}, otros["auditor"])
solicitar("PUT", url_perfil, 200, {"nombre":"Editado por asesor","nivelExperiencia":"Medio"}, otros["asesor"])
solicitar("DELETE", url_evaluacion, 403, token=otros["asesor"])
solicitar("DELETE", url_evaluacion, 204, token=otros["administrador"])
solicitar("DELETE", url_equipo, 204, token=token)
solicitar("DELETE", url_perfil, 204, token=token)
solicitar("GET", url_perfil, 404, token=token)
cambio = {"usuario":usuario,"codigo":registro["codigoRecuperacion"],"clave":"NuevaClaveQA"}
recuperacion = solicitar("POST", f"{cuentas}/cuentas/recuperacion", 200, cambio)
assert recuperacion["codigoRecuperacion"] != cambio["codigo"]
solicitar("POST", f"{cuentas}/cuentas/recuperacion", 401, cambio)
solicitar("GET", f"{cuentas}/cuentas/me", 401, token=token)
solicitar("POST", f"{cuentas}/cuentas/sesion", 401, {"usuario":usuario,"clave":clave})
nueva = solicitar("POST", f"{cuentas}/cuentas/sesion", 200, {"usuario":usuario,"clave":cambio["clave"]})
solicitar("DELETE", f"{cuentas}/cuentas/sesion", 204, token=nueva["token"])
solicitar("GET", f"{cuentas}/cuentas/me", 401, token=nueva["token"])
print(f"Verificación aprobada: {total} comprobaciones HTTP. Cuentas, cuatro roles, CRUD, relaciones y recuperación.")
