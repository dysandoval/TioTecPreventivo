param(
    [Parameter(Mandatory)] [string] $ClaveDemo,
    [string] $Cuentas = 'http://127.0.0.1:8081',
    [string] $Preventivo = 'http://127.0.0.1:8080'
)
$ErrorActionPreference = 'Stop'

function Solicitar($Metodo, $Url, $Esperado, $Datos = $null, $Token = $null) {
    $argumentos = @{ Method = $Metodo; Uri = $Url; SkipHttpErrorCheck = $true; TimeoutSec = 12 }
    if ($null -ne $Datos) {
        $argumentos.ContentType = 'application/json'
        $argumentos.Body = ConvertTo-Json -InputObject $Datos -Compress -Depth 5
    }
    if ($Token) { $argumentos.Headers = @{ Authorization = "Bearer $Token" } }
    $respuesta = Invoke-WebRequest @argumentos
    if ($respuesta.StatusCode -ne $Esperado) {
        throw "$Metodo $Url devolvió HTTP $($respuesta.StatusCode), esperado $Esperado."
    }
    Write-Host "$Esperado $Metodo $Url"
    if ($respuesta.Content) { ConvertFrom-Json -InputObject $respuesta.Content -NoEnumerate }
}

$user = 'eft.' + ([guid]::NewGuid().ToString('N').Substring(0, 10))
$clave = 'PruebaEft2026'
$registro = Solicitar POST "$Cuentas/cuentas/registro" 201 @{ usuario = $user; nombre = 'Persona QA'; clave = $clave }
if ($registro.cuenta.rol -ne 'PARTICIPANTE' -or $registro.codigoRecuperacion.Length -ne 32) {
    throw 'El registro público debe crear un participante con código de recuperación.'
}
$token = $registro.token
$nombre = Solicitar PUT "$Cuentas/cuentas/me" 200 @{ nombre = 'Perfil actualizado' } $token
if ($nombre.nombre -ne 'Perfil actualizado') { throw 'El nombre de la cuenta no cambió.' }

$null = Solicitar GET "$Preventivo/perfiles" 401
$perfil = Solicitar POST "$Preventivo/perfiles" 201 @{ nombre = 'Perfil QA'; nivelExperiencia = 'Básico' } $token
$urlPerfil = "$Preventivo/perfiles/$($perfil.id)"
$detalle = Solicitar PUT $urlPerfil 200 @{ nombre = 'Perfil remoto editado'; nivelExperiencia = 'Medio' } $token
if ($detalle.nombre -ne 'Perfil remoto editado') { throw 'El nombre del perfil no cambió.' }
$null = Solicitar GET $urlPerfil 200 $null $token
$equipo = Solicitar POST "$Preventivo/dispositivos" 201 @{
    perfilId = $perfil.id; nombre = 'Portátil QA'; tipo = 'PC'; sistemaOperativo = 'Windows'
} $token
$urlEquipo = "$Preventivo/dispositivos/$($equipo.id)"
$equipo = Solicitar PUT $urlEquipo 200 @{
    perfilId = $perfil.id; nombre = 'Portátil QA'; tipo = 'PC'; sistemaOperativo = 'Linux'
} $token
if ($equipo.sistemaOperativo -ne 'Linux') { throw 'El sistema operativo no cambió.' }

$datos = @{ perfilId = $perfil.id; dispositivoId = $equipo.id; respuestasSeguras = 2; recomendaciones = 'Activar MFA' }
$evaluacion = Solicitar POST "$Preventivo/evaluaciones" 201 $datos $token
if ($evaluacion.nivelRiesgo -ne 'Riesgo alto') { throw 'El puntaje 2 debe generar riesgo alto.' }
$urlEvaluacion = "$Preventivo/evaluaciones/$($evaluacion.id)"
$datos.respuestasSeguras = 5
$evaluacion = Solicitar PUT $urlEvaluacion 200 $datos $token
if ($evaluacion.nivelRiesgo -ne 'Riesgo bajo') { throw 'La actualización a 5 respuestas debe generar riesgo bajo.' }
$null = Solicitar GET "$Preventivo/dispositivos" 200 $null $token
$null = Solicitar GET "$Preventivo/evaluaciones" 200 $null $token
$null = Solicitar GET "$Preventivo/evaluaciones/perfil/$($perfil.id)" 200 $null $token
$null = Solicitar GET "$Preventivo/evaluaciones/dispositivo/$($equipo.id)" 200 $null $token
$null = Solicitar DELETE $urlEquipo 409 $null $token

$otros = @{}
foreach ($rol in @('participante', 'asesor', 'auditor', 'administrador')) {
    $sesion = Solicitar POST "$Cuentas/cuentas/sesion" 200 @{ usuario = $rol; clave = $ClaveDemo }
    if ($sesion.cuenta.rol -ne $rol.ToUpperInvariant()) { throw "Rol equivocado para la cuenta $rol." }
    $otros[$rol] = $sesion.token
}
$null = Solicitar GET $urlPerfil 404 $null $otros.participante
$null = Solicitar GET $urlPerfil 200 $null $otros.auditor
$null = Solicitar PUT $urlPerfil 403 @{ nombre = 'Bloqueado'; nivelExperiencia = 'Básico' } $otros.auditor
$null = Solicitar PUT $urlPerfil 200 @{ nombre = 'Editado por asesor'; nivelExperiencia = 'Medio' } $otros.asesor
$null = Solicitar DELETE $urlEvaluacion 403 $null $otros.asesor
$null = Solicitar DELETE $urlEvaluacion 204 $null $otros.administrador
$null = Solicitar DELETE $urlEquipo 204 $null $token
$null = Solicitar DELETE $urlPerfil 204 $null $token
$null = Solicitar GET $urlPerfil 404 $null $token

$cambio = @{ usuario = $user; codigo = $registro.codigoRecuperacion; clave = 'NuevaClaveQA' }
$recuperacion = Solicitar POST "$Cuentas/cuentas/recuperacion" 200 $cambio
if ($recuperacion.codigoRecuperacion -eq $cambio.codigo) { throw 'El código debe rotar al usarlo.' }
$null = Solicitar POST "$Cuentas/cuentas/recuperacion" 401 $cambio
$null = Solicitar GET "$Cuentas/cuentas/me" 401 $null $token
$null = Solicitar POST "$Cuentas/cuentas/sesion" 401 @{ usuario = $user; clave = $clave }
$nueva = Solicitar POST "$Cuentas/cuentas/sesion" 200 @{ usuario = $user; clave = $cambio.clave }
$null = Solicitar DELETE "$Cuentas/cuentas/sesion" 204 $null $nueva.token
$null = Solicitar GET "$Cuentas/cuentas/me" 401 $null $nueva.token
Write-Host 'Verificación aprobada: cuentas, cuatro roles, CRUD, relaciones y recuperación.'
