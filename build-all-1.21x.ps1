param(
    [string[]]$MinecraftVersions = @(
        "1.21",
        "1.21.1",
        "1.21.2",
        "1.21.3",
        "1.21.4",
        "1.21.5",
        "1.21.6",
        "1.21.7",
        "1.21.8",
        "1.21.9",
        "1.21.10",
        "1.21.11"
    )
)

$ErrorActionPreference = "Stop"
$metaUrl = "https://maven.fabricmc.net/net/fabricmc/yarn/maven-metadata.xml"
[xml]$metadata = Invoke-WebRequest -Uri $metaUrl -UseBasicParsing | Select-Object -ExpandProperty Content
$allYarnVersions = @($metadata.metadata.versioning.versions.version)
$distDir = Join-Path (Get-Location) "dist"

if (Test-Path $distDir) {
    Remove-Item -Recurse -Force $distDir
}
New-Item -ItemType Directory -Path $distDir | Out-Null

function Resolve-YarnVersion([string]$mcVersion) {
    $prefix = "$mcVersion+build."
    $matching = $allYarnVersions | Where-Object { $_ -like "$prefix*" }
    if (-not $matching -or $matching.Count -eq 0) {
        throw "No Yarn mappings found for Minecraft $mcVersion"
    }

    return $matching |
        Sort-Object { [int](($_ -split "\+build\.")[1]) } |
        Select-Object -Last 1
}

foreach ($mc in $MinecraftVersions) {
    $yarn = Resolve-YarnVersion $mc
    Write-Host "==> Building for Minecraft $mc with Yarn $yarn"

    & .\gradlew.bat build "-Pminecraft_version=$mc" "-Pyarn_mappings=$yarn"
    if ($LASTEXITCODE -ne 0) {
        throw "Build failed for Minecraft $mc"
    }

    $jar = Get-ChildItem -Path ".\build\libs" -Filter "*+mc$mc.jar" |
        Sort-Object LastWriteTime |
        Select-Object -Last 1

    if ($null -eq $jar) {
        throw "Could not find built jar for Minecraft $mc"
    }

    Copy-Item -Path $jar.FullName -Destination (Join-Path $distDir $jar.Name) -Force
}

Write-Host "Done. Check dist/ for all generated jars."
