$MarsRoot = "C:\MARS-LE-main"
$MarsJar = "C:\MARS-LE-main\Mars.jar"
$TestFolder = Join-Path $PSScriptRoot "tests"

$tests = @(
    @{ File = "01_patch.asm"; Expected = "42"; Invalid = $false },
    @{ File = "02_boost.asm"; Expected = "20"; Invalid = $false },
    @{ File = "03_trim.asm"; Expected = "4"; Invalid = $false },
    @{ File = "04_solo.asm"; Expected = "8"; Invalid = $false },
    @{ File = "05_archive_recall.asm"; Expected = "123"; Invalid = $false },
    @{ File = "06_sync_taken.asm"; Expected = "1"; Invalid = $false },
    @{ File = "07_sync_not_taken.asm"; Expected = "1"; Invalid = $false },
    @{ File = "08_cue.asm"; Expected = "7"; Invalid = $false },
    @{ File = "09_gain_mute.asm"; Expected = "Channel 2 muted"; Invalid = $false },
    @{ File = "10_invalid_gain.asm"; Expected = "gain must be between 0 and 100"; Invalid = $true },
    @{ File = "11_invalid_mute.asm"; Expected = "mute value must be 0 or 1"; Invalid = $true },
    @{ File = "12_invalid_memory.asm"; Expected = "memory address must be word-aligned"; Invalid = $true }
)

if (!(Test-Path $MarsJar)) {
    Write-Host "Could not find $MarsJar."
    Write-Host "Change the MarsJar path at the top of run_tests.ps1."
    exit 1
}

$passed = 0
$failed = 0

foreach ($test in $tests) {
    $path = Join-Path $TestFolder $test.File

    Push-Location $MarsRoot
    try {
        $output = & java Mars nc $path 2>&1 | Out-String
    } finally {
        Pop-Location
    }

    $hasAssemblerError =
        $output -match "not recognized operator" -or
        $output -match "Error in .* line" -or
        $output -match "Could not find"

    $expectedFound =
        $output -match [regex]::Escape($test.Expected)

    if ($test.Invalid) {
        $passedThisTest =
            $expectedFound -and
            !$output.Contains("not recognized operator")
    } else {
        $passedThisTest =
            $expectedFound -and
            !$hasAssemblerError -and
            $output -match "Program closed normally."
    }

    if ($passedThisTest) {
        Write-Host ("PASS: " + $test.File)
        $passed++
    } else {
        Write-Host ("FAIL: " + $test.File)
        Write-Host "Expected to find:"
        Write-Host $test.Expected
        Write-Host "Actual output:"
        Write-Host $output
        $failed++
    }
}

Write-Host ""
Write-Host ("Passed: " + $passed)
Write-Host ("Failed: " + $failed)

if ($failed -gt 0) {
    exit 1
}

exit 0
