# Descarga Gradle oficial y genera los wrappers de los 28 proyectos.
# Ejecutar desde PowerShell con JDK 17 configurado (JAVA_HOME o java en PATH).
$ErrorActionPreference = 'Stop'
$version = '8.9'
$base = Join-Path $env:LOCALAPPDATA 'GradleEntregaSENA'
$gradle = Join-Path $base "gradle-$version\bin\gradle.bat"
if (!(Test-Path $gradle)) {
    New-Item -ItemType Directory -Path $base -Force | Out-Null
    $zip = Join-Path $base "gradle-$version-bin.zip"
    Invoke-WebRequest -Uri "https://services.gradle.org/distributions/gradle-$version-bin.zip" -OutFile $zip
    $esperado = (Invoke-RestMethod -Uri "https://services.gradle.org/distributions/gradle-$version-bin.zip.sha256").Trim()
    if ((Get-FileHash $zip -Algorithm SHA256).Hash.ToLower() -ne $esperado.ToLower()) { throw 'El SHA256 de Gradle no coincide.' }
    Expand-Archive -Path $zip -DestinationPath $base -Force
}
# Proyecto temporal sin plugins: genera el wrapper sin necesitar Android SDK.
$temp = Join-Path $base 'wrapper-temporal'
New-Item -ItemType Directory -Path $temp -Force | Out-Null
Set-Content -Path (Join-Path $temp 'settings.gradle') -Value "rootProject.name = 'wrapper-temporal'" -Encoding ASCII
& $gradle -p $temp wrapper --gradle-version $version --distribution-type bin
if ($LASTEXITCODE -ne 0) { throw 'No se pudo generar el wrapper.' }
Get-ChildItem -Path $PSScriptRoot -Directory | Where-Object { Test-Path (Join-Path $_.FullName 'settings.gradle.kts') } | ForEach-Object {
    Copy-Item (Join-Path $temp 'gradlew') $_.FullName -Force
    Copy-Item (Join-Path $temp 'gradlew.bat') $_.FullName -Force
    Copy-Item (Join-Path $temp 'gradle\wrapper\gradle-wrapper.jar') (Join-Path $_.FullName 'gradle\wrapper') -Force
    Write-Host "Wrapper preparado: $($_.Name)"
}
