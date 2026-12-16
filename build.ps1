# Builds SoundCheckASM into a MARS-LE installation.
#
#   .\build.ps1                         # MARS-LE in C:\MARS-LE-main
#   .\build.ps1 -MarsRoot D:\MARS-LE    # MARS-LE somewhere else
#
# Steps:
#   1. Copy src\SoundCheckASM.java into MARS-LE's customlangs folder.
#   2. Run MARS-LE's BuildCustomLang.jar to compile it into SoundCheckASM.jar.
#   3. Copy the built JAR into dist\ (a prebuilt copy for graders).
#   4. Compile tools\SoundCheckRunner.java into build\ (used by run.ps1 and
#      run_tests.ps1).

param(
    [string]$MarsRoot = "C:\MARS-LE-main"
)

$ErrorActionPreference = "Stop"
$Repo = $PSScriptRoot
$LangDir = Join-Path $MarsRoot "mars\mips\instructions\customlangs"

if (!(Test-Path (Join-Path $MarsRoot "BuildCustomLang.jar"))) {
    Write-Host "MARS-LE not found at $MarsRoot (no BuildCustomLang.jar)."
    Write-Host "Pass the folder with:  .\build.ps1 -MarsRoot <path to MARS-LE>"
    exit 1
}

Write-Host "[1/4] Copying SoundCheckASM.java into $LangDir"
Copy-Item (Join-Path $Repo "src\SoundCheckASM.java") $LangDir -Force

Write-Host "[2/4] Building SoundCheckASM.jar with BuildCustomLang.jar"
$env:JDK_JAVAC_OPTIONS = "-encoding UTF-8"
Push-Location $MarsRoot
try {
    & java -jar BuildCustomLang.jar SoundCheckASM.java
    if ($LASTEXITCODE -ne 0) { throw "BuildCustomLang failed." }
} finally {
    Pop-Location
}

Write-Host "[3/4] Copying the built JAR into dist\"
New-Item -ItemType Directory -Force (Join-Path $Repo "dist") | Out-Null
Copy-Item (Join-Path $LangDir "SoundCheckASM.jar") (Join-Path $Repo "dist") -Force

Write-Host "[4/4] Compiling the command-line runner into build\"
$BuildDir = Join-Path $Repo "build"
New-Item -ItemType Directory -Force $BuildDir | Out-Null
& javac -encoding UTF-8 -cp $MarsRoot -d $BuildDir (Join-Path $Repo "tools\SoundCheckRunner.java")
if ($LASTEXITCODE -ne 0) { throw "Compiling SoundCheckRunner failed." }

Write-Host ""
Write-Host "Build complete. Restart MARS-LE, then choose"
Write-Host "Tools > Language Switcher > SoundCheckASM."
