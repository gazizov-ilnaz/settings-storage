param(
    [switch]$Installer,
    [string]$Version = "1.0.0",
    [string]$MavenRepo = ""
)

$ErrorActionPreference = "Stop"

$desktop = $PSScriptRoot
$repoRoot = Split-Path -Parent $desktop
$mvnw = Join-Path $repoRoot "backend\mvnw.cmd"
$pom = Join-Path $desktop "pom.xml"
$target = Join-Path $desktop "target"
$deps = Join-Path $target "deps"
$installerDir = Join-Path $target "installer"

if (-not (Test-Path $mvnw)) {
    throw "Maven wrapper not found: $mvnw"
}

$mavenArgs = @("-f", $pom, "-ntp", "-DskipTests")
if ($MavenRepo -ne "") {
    $mavenArgs += "-Dmaven.repo.local=$MavenRepo"
}

Write-Host "Building the desktop jar..."
& $mvnw @mavenArgs package
if ($LASTEXITCODE -ne 0) {
    throw "Maven package failed with exit code $LASTEXITCODE"
}

Write-Host "Copying runtime dependencies..."
if (Test-Path $deps) {
    Remove-Item -Recurse -Force $deps
}
& $mvnw @mavenArgs dependency:copy-dependencies "-DoutputDirectory=$deps" "-DincludeScope=runtime"
if ($LASTEXITCODE -ne 0) {
    throw "Maven dependency:copy-dependencies failed with exit code $LASTEXITCODE"
}

$jar = Get-ChildItem (Join-Path $target "settings-storage-desktop-*.jar") |
    Where-Object { $_.Name -notmatch "sources|javadoc" } |
    Select-Object -First 1

if ($null -eq $jar) {
    throw "Desktop jar was not found in $target"
}

Copy-Item $jar.FullName (Join-Path $deps $jar.Name) -Force

$jpackage = (Get-Command jpackage -ErrorAction SilentlyContinue).Source
if (-not $jpackage) {
    if ($env:JAVA_HOME) {
        $jpackage = Join-Path $env:JAVA_HOME "bin\jpackage.exe"
    }
}
if (-not $jpackage -or -not (Test-Path $jpackage)) {
    throw "jpackage was not found. Install JDK 17+ and make sure jpackage is on PATH or JAVA_HOME is set."
}

if (Test-Path $installerDir) {
    Remove-Item -Recurse -Force $installerDir
}
New-Item -ItemType Directory -Path $installerDir | Out-Null

$type = if ($Installer) { "msi" } else { "app-image" }

$jpackageArgs = @(
    "--type", $type,
    "--name", "Settings Storage",
    "--app-version", $Version,
    "--vendor", "GIK",
    "--description", "Desktop client for Settings Storage",
    "--dest", $installerDir,
    "--module-path", $deps,
    "--module", "com.gik.settingsstorage.desktop/com.gik.settingsstorage.desktop.DesktopApp",
    "--java-options", "--enable-native-access=javafx.graphics",
    "--java-options", "-Dfile.encoding=UTF-8"
)

if ($Installer) {
    $jpackageArgs += @("--win-menu", "--win-shortcut", "--win-dir-chooser", "--win-per-user-install")
}

Write-Host "Running jpackage ($type)..."
& $jpackage @jpackageArgs
if ($LASTEXITCODE -ne 0) {
    throw "jpackage failed with exit code $LASTEXITCODE"
}

Write-Host "Done: $installerDir"
