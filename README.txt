SoundCheckASM - MARS-LE Working Implementation

Files included:

- SoundCheckASM.java: your working custom MARS-LE language implementation
- test_soundcheck.asm: larger proof-of-concept demonstration
- tests/: repeatable normal and invalid-input tests
- run_tests.ps1: PowerShell test runner
- progress_report.txt: implementation progress report

Build instructions

1. Keep your working SoundCheckASM.java in:

   C:\MARS-LE-main\mars\mips\instructions\customlangs\

   The Java file is already working from your previous steps. The files in
   this submission folder are the supporting tests and documentation.

2. Open PowerShell in C:\MARS-LE-main.

3. Build the custom language:

   $env:JDK_JAVAC_OPTIONS = "-encoding windows-1252"
   java -jar .\BuildCustomLang.jar SoundCheckASM.java

4. Restart MARS-LE.

5. Select:

   Tools > Language Switcher > SoundCheckASM

6. Open and run test_soundcheck.asm.

The larger demonstration configures channels, stores and recalls values from
custom simulated memory, calculates a total mix, verifies the total, uses a
bitwise mask, and demonstrates branching.

Test instructions

The included run_tests.ps1 assumes the MARS executable is named Mars.jar.
If your executable has a different name, change the $MarsJar line in the
script before running it.

Run:

   .\run_tests.ps1

The test runner assembles and executes each file in tests and checks for the
expected output or expected error message.

The implementation is a simulator. It does not produce real audio. The gain
and mute instructions update simulated channel state and print their results.
