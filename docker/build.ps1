# Baut das Image e-ink-bild:latest (linux/amd64).
#   .\build.ps1          nur bauen
#   .\build.ps1 -Save    zusaetzlich e-ink-bild.tar zum Kopieren auf den Server schreiben
# Starten: docker compose up -d
param([switch]$Save)

$ErrorActionPreference = 'Stop'
$image = 'e-ink-bild:latest'
$root = Split-Path $PSScriptRoot -Parent

docker build --platform linux/amd64 -t $image -f "$PSScriptRoot\Dockerfile" $root
if ($LASTEXITCODE -ne 0) { throw 'docker build ist fehlgeschlagen.' }

if ($Save) {
    $tar = Join-Path $PSScriptRoot 'e-ink-bild.tar'
    docker save -o $tar $image
    if ($LASTEXITCODE -ne 0) { throw 'docker save ist fehlgeschlagen.' }
    Write-Host "Gespeichert: $tar"
}
