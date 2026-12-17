$ErrorActionPreference = 'Stop'
$raiz = Split-Path -Parent $PSScriptRoot
Push-Location $raiz
try {
    $llave = Join-Path $raiz 'entrega/firma-privada/tiotec-equipo8-academico.jks'
    if (-not (Test-Path $llave)) {
        throw 'Extrae el ZIP privado de firma en la raíz del proyecto.'
    }
    $firmador = Get-Command apksigner -ErrorAction SilentlyContinue
    if ($firmador) {
        $apksigner = $firmador.Source
    } else {
        $sdk = $env:ANDROID_HOME
        if (-not $sdk) { $sdk = $env:ANDROID_SDK_ROOT }
        if (-not $sdk -and $env:LOCALAPPDATA) { $sdk = Join-Path $env:LOCALAPPDATA 'Android/Sdk' }
        if (-not $sdk) { throw 'Configura ANDROID_HOME o añade apksigner al PATH.' }
        $tools = Join-Path $sdk 'build-tools'
        $candidato = Get-ChildItem $tools -Directory | Sort-Object Name -Descending |
            ForEach-Object { Join-Path $_.FullName 'apksigner.bat' } |
            Where-Object { Test-Path $_ } | Select-Object -First 1
        if (-not $candidato) { throw 'No se encontró apksigner en Android SDK Build Tools.' }
        $apksigner = $candidato
    }
    $env:TIOTEC_KEYSTORE = $llave
    $env:TIOTEC_KEY_ALIAS = 'tiotec-equipo8'
    $segura = Read-Host 'Contraseña de la llave académica' -AsSecureString
    $env:TIOTEC_STORE_PASSWORD = [System.Net.NetworkCredential]::new('', $segura).Password
    $env:TIOTEC_KEY_PASSWORD = $env:TIOTEC_STORE_PASSWORD
    & .\gradlew.bat :app:testDebugUnitTest :app:verificarCoberturaLogica :app:assembleRelease
    if ($LASTEXITCODE -ne 0) { throw 'La compilación o las pruebas fallaron.' }
    $apk = Join-Path $raiz 'app/build/outputs/apk/release/app-release.apk'
    if (-not (Test-Path $apk)) { throw 'No se generó app-release.apk.' }
    $evidencia = Join-Path $raiz ('entrega/evidencia/recompilacion-' + (Get-Date -Format 'yyyyMMdd-HHmmss'))
    New-Item -ItemType Directory -Force $evidencia | Out-Null
    & $apksigner verify --verbose --print-certs $apk | Tee-Object -FilePath (Join-Path $evidencia 'firma-apk.txt')
    if ($LASTEXITCODE -ne 0) { throw 'La verificación de firma falló.' }
    $certificado = Get-Content (Join-Path $evidencia 'firma-apk.txt') -Raw
    if ($certificado -notmatch 'Verified using v2 scheme \(APK Signature Scheme v2\): true') {
        throw 'No se confirmó la firma v2 requerida.'
    }
    $destino = Join-Path $raiz 'entrega/TioTecPreventivo-Equipo8.apk'
    Copy-Item $apk $destino -Force
    Get-FileHash $destino -Algorithm SHA256 | Format-List | Out-File (Join-Path $evidencia 'sha256.txt')
    Copy-Item 'app/build/reports/jacoco/coberturaLogica' (Join-Path $evidencia 'cobertura') -Recurse
    Write-Host "APK actualizado generado y verificado: $destino"
} finally {
    Remove-Item Env:TIOTEC_STORE_PASSWORD,Env:TIOTEC_KEY_PASSWORD,Env:TIOTEC_KEY_ALIAS,Env:TIOTEC_KEYSTORE -ErrorAction SilentlyContinue
    Pop-Location
}
