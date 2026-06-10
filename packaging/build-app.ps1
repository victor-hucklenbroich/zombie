# Builds a self-contained Zombie.exe app image for Windows.
$ErrorActionPreference = "Stop"
Set-Location (Join-Path $PSScriptRoot "..")

$AppName    = "Zombie"
$AppVersion = "1.0.0"
$MainJar    = "Zombie.jar"
$MainClass  = "de.victorhucklenbroich.zombie.Launcher"
$IconSrc    = "packaging\Zombie.ico"
$Dest       = "dist"

Write-Host ">> Building fat jar for win [mvn -Pdist clean package]"
mvn -Pdist -q "-Djavafx.platform=win" clean package

$Stage = "target\app-input"
Remove-Item -Recurse -Force $Stage, $Dest -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Path $Stage, $Dest | Out-Null
Copy-Item "target\$MainJar" $Stage

$IconArgs = @()
if (Test-Path $IconSrc) {
    $IconArgs = @("--icon", $IconSrc)
} else {
    Write-Host ">> No $IconSrc found; building with the default icon."
}

Write-Host ">> Running jpackage"
jpackage `
    --type app-image `
    --name $AppName `
    --app-version $AppVersion `
    --input $Stage `
    --main-jar $MainJar `
    --main-class $MainClass `
    --add-modules java.se,jdk.unsupported `
    --dest $Dest `
    @IconArgs

Write-Host ">> Done"
Write-Host ">> App is in: $Dest\$AppName\"
