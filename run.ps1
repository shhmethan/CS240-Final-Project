# Runs one SoundCheckASM program from the command line, with only the
# SoundCheckASM instruction set enabled.
#
#   .\run.ps1 examples\01_mix_check.asm
#   .\run.ps1 examples\02_fade_automation.asm -MarsRoot D:\MARS-LE
#
# Run .\build.ps1 once first.

param(
    [Parameter(Mandatory = $true)][string]$Program,
    [string]$MarsRoot = "C:\MARS-LE-main"
)

$BuildDir = Join-Path $PSScriptRoot "build"
if (!(Test-Path (Join-Path $BuildDir "mars\mips\instructions\customlangs\SoundCheckRunner.class"))) {
    Write-Host "Runner not built yet. Run .\build.ps1 first."
    exit 1
}

$ProgramPath = (Resolve-Path $Program).Path

Push-Location $MarsRoot
try {
    & java -cp "$MarsRoot;$BuildDir" mars.mips.instructions.customlangs.SoundCheckRunner nc $ProgramPath
} finally {
    Pop-Location
}
