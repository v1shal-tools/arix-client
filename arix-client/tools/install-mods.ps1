# Downloads the bundled mods for Arix Client from Modrinth (latest Fabric build for the game version).
# Usage:  powershell -ExecutionPolicy Bypass -File tools\install-mods.ps1 [-McDir "C:\path\to\.minecraft"] [-GameVersion 1.21.11]
param(
    [string]$McDir = "$env:APPDATA\.minecraft",
    [string]$GameVersion = "1.21.11"
)
$ErrorActionPreference = "Stop"
$mods = Get-Content (Join-Path $PSScriptRoot "mods.json") -Raw | ConvertFrom-Json
$dest = Join-Path $McDir "mods"
New-Item -ItemType Directory -Force $dest | Out-Null
$headers = @{ "User-Agent" = "ArixClient-installer/1.0" }

foreach ($m in $mods) {
    try {
        $gv = [uri]::EscapeDataString("[`"$GameVersion`"]")
        $ld = [uri]::EscapeDataString('["fabric"]')
        $url = "https://api.modrinth.com/v2/project/$($m.slug)/version?game_versions=$gv&loaders=$ld"
        $versions = @(Invoke-RestMethod -Uri $url -Headers $headers)
        if ($versions.Count -eq 0) { Write-Warning "$($m.name): no Fabric build for $GameVersion yet, skipped"; continue }
        $ver = $versions | Where-Object { $_.version_type -eq "release" } | Select-Object -First 1
        if (-not $ver) { $ver = $versions[0] }
        $file = $ver.files | Where-Object { $_.primary } | Select-Object -First 1
        if (-not $file) { $file = $ver.files[0] }
        $out = Join-Path $dest $file.filename
        if (Test-Path $out) { Write-Host "have  $($m.name)"; continue }
        Invoke-WebRequest -Uri $file.url -OutFile $out -Headers $headers
        $hash = (Get-FileHash $out -Algorithm SHA512).Hash.ToLower()
        if ($hash -ne $file.hashes.sha512) { Remove-Item $out -Force; throw "hash mismatch" }
        Write-Host "ok    $($m.name) -> $($file.filename)"
    } catch {
        Write-Warning "$($m.name): $_"
    }
}
Write-Host "Done. Copy your built arix-client jar into $dest as well."
