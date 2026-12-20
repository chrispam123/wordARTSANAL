param(
    [string]$PackageName = "Artesanal.wordARTESANAL",
    [string]$Publisher = "CN=ArtesanalDev",
    [string]$PublisherDisplayName = "Artesanal",
    [string]$Version = "1.0.0.0",
    [switch]$SignLocalTest
)

$ErrorActionPreference = "Stop"

$RepoRoot = Resolve-Path (Join-Path $PSScriptRoot "..\..")
$AppDir = Join-Path $RepoRoot "build\compose\binaries\main\app\wordARTESANAL"
$StageDir = Join-Path $RepoRoot "build\msix\staging"
$OutDir = Join-Path $RepoRoot "build\msix"
$OutMsix = Join-Path $OutDir "wordARTESANAL-$Version.msix"

if (-not (Test-Path (Join-Path $AppDir "wordARTESANAL.exe"))) {
    throw "No se encontro wordARTESANAL.exe en $AppDir. Ejecuta primero: .\gradlew.bat createDistributable"
}

# Localizar herramientas del Windows SDK (makeappx.exe y signtool.exe)
$SdkRoot = "C:\Program Files (x86)\Windows Kits\10\bin"
$MakeAppx = Get-ChildItem -Path $SdkRoot -Recurse -Filter "makeappx.exe" -ErrorAction SilentlyContinue |
    Where-Object { $_.FullName -match "\\x64\\" } |
    Sort-Object FullName -Descending |
    Select-Object -First 1 -ExpandProperty FullName

if (-not $MakeAppx) {
    throw "No se encontro makeappx.exe en $SdkRoot. Instala el Windows 10/11 SDK."
}

$SignTool = Get-ChildItem -Path $SdkRoot -Recurse -Filter "signtool.exe" -ErrorAction SilentlyContinue |
    Where-Object { $_.FullName -match "\\x64\\" } |
    Sort-Object FullName -Descending |
    Select-Object -First 1 -ExpandProperty FullName

Write-Host "[MSIX] Preparando staging en $StageDir..."
if (Test-Path $StageDir) {
    Remove-Item $StageDir -Recurse -Force
}
New-Item -ItemType Directory -Path $StageDir -Force | Out-Null
New-Item -ItemType Directory -Path $OutDir -Force | Out-Null

# Copiar ejecutable + runtime + app JARs + Assets visuales
Copy-Item -Path (Join-Path $AppDir "*") -Destination $StageDir -Recurse -Force
Copy-Item -Path (Join-Path $PSScriptRoot "Assets") -Destination (Join-Path $StageDir "Assets") -Recurse -Force

# Renderizar AppxManifest.xml con la identidad indicada
$TemplatePath = Join-Path $PSScriptRoot "AppxManifest.template.xml"
$ManifestContent = Get-Content -Path $TemplatePath -Raw -Encoding UTF8
$ManifestContent = $ManifestContent.Replace("__PACKAGE_NAME__", $PackageName)
$ManifestContent = $ManifestContent.Replace("__PACKAGE_PUBLISHER__", $Publisher)
$ManifestContent = $ManifestContent.Replace("__PUBLISHER_DISPLAY_NAME__", $PublisherDisplayName)
$ManifestContent = $ManifestContent.Replace("__PACKAGE_VERSION__", $Version)
[System.IO.File]::WriteAllText((Join-Path $StageDir "AppxManifest.xml"), $ManifestContent, [System.Text.UTF8Encoding]::new($false))

if (Test-Path $OutMsix) {
    Remove-Item $OutMsix -Force
}

Write-Host "[MSIX] Empaquetando con $MakeAppx..."
& $MakeAppx pack /d $StageDir /p $OutMsix /o
if ($LASTEXITCODE -ne 0) {
    throw "makeappx pack fallo con codigo $LASTEXITCODE"
}

if ($SignLocalTest) {
    if (-not $SignTool) {
        throw "No se encontro signtool.exe para firmar el paquete de prueba."
    }
    $CertSubject = $Publisher
    $ExistingCert = Get-ChildItem -Path Cert:\CurrentUser\My |
        Where-Object { $_.Subject -eq $CertSubject } |
        Select-Object -First 1

    if (-not $ExistingCert) {
        Write-Host "[MSIX] Creando certificado autofirmado de prueba para $CertSubject..."
        $ExistingCert = New-SelfSignedCertificate `
            -Type Custom `
            -Subject $CertSubject `
            -KeyUsage DigitalSignature `
            -FriendlyName "wordARTESANAL Local Test Cert" `
            -CertStoreLocation "Cert:\CurrentUser\My" `
            -TextExtension @("2.5.29.37={text}1.3.6.1.5.5.7.3.3", "2.5.29.19={text}")
    }

    # Exportar e instalar en Entidades de certificacion raiz de confianza del usuario actual si no esta ya
    $CerPath = Join-Path $OutDir "wordARTESANAL-local-test.cer"
    Export-Certificate -Cert $ExistingCert -FilePath $CerPath -Force | Out-Null
    $TrustedMatch = Get-ChildItem -Path Cert:\CurrentUser\Root | Where-Object { $_.Thumbprint -eq $ExistingCert.Thumbprint }
    if (-not $TrustedMatch) {
        Write-Host "[MSIX] Instalando certificado de prueba en CurrentUser\Root para permitir doble clic en local..."
        Import-Certificate -FilePath $CerPath -CertStoreLocation "Cert:\CurrentUser\Root" | Out-Null
    }

    Write-Host "[MSIX] Firmando paquete local con $SignTool..."
    & $SignTool sign /fd SHA256 /sha1 $ExistingCert.Thumbprint $OutMsix
    if ($LASTEXITCODE -ne 0) {
        throw "signtool sign fallo con codigo $LASTEXITCODE"
    }
}

Write-Host "[MSIX] Paquete listo: $OutMsix"
