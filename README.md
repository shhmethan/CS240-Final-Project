# SoundCheckASM

SoundCheckASM is a custom assembly language for the **MARS-LE** simulator,
modeled on a live-sound mixing console. Its 12 instructions have sound-check
names: `patch` a value in, `boost` (add), `trim` (subtract), `solo` (AND),
`archive`/`recall` to sound memory, `cue` (jump), `sync` (branch if equal),
`announce` (print), `gain` and `mute` for the eight mixer channels, and
`close` to finish.

```asm
loop:   announce $t0            # print the level
        sync     $t0,$zero,done # stop at silence
        trim     $t0,$t0,$t1    # fade down one step
        cue      loop
done:   close
```

This is my final project (Route 1: a custom language, demonstrated by
running two programs written in it).

## What's in this repository

| Path | Contents |
| --- | --- |
| [`src/SoundCheckASM.java`](src/SoundCheckASM.java) | The language: all 12 instructions for MARS-LE |
| [`docs/SPEC.md`](docs/SPEC.md) | Language specification: programming model, instruction reference, **binary encoding table**, error messages, limitations |
| [`examples/`](examples) | The two demonstration programs (plus the Module 2 quick demo), each with a `.expected` output file |
| [`tests/`](tests) | 31 automated tests (`.asm` program + `.expected` output) |
| [`test_results.md`](test_results.md) | Latest results of the test run, including the actual output of every program |
| [`tools/SoundCheckRunner.java`](tools/SoundCheckRunner.java) | Command-line launcher that runs MARS-LE with only SoundCheckASM enabled |
| `build.ps1`, `run.ps1`, `run_tests.ps1` | Build, run one program, run all tests |
| [`dist/SoundCheckASM.jar`](dist) | Prebuilt language JAR |
| [`docs/module2_progress_report.txt`](docs/module2_progress_report.txt) | Progress report from Module 2 |
| [`presentation/`](presentation) | 5-slide presentation |

## Requirements

* Windows with PowerShell 5.1 or later
* Java JDK 11 or later (tested with JDK 22), with `java` and `javac` on the PATH
* MARS-LE, the custom-language fork of MARS. The scripts assume it is at
  `C:\MARS-LE-main`. If yours is elsewhere, add `-MarsRoot <path>` to every
  script command.

## Build

From the repository folder in PowerShell:

```powershell
.\build.ps1
```

This copies `src\SoundCheckASM.java` into MARS-LE, builds it with MARS-LE's
`BuildCustomLang.jar`, and compiles the command-line runner. If PowerShell
blocks scripts, run this first in the same window:
`Set-ExecutionPolicy -Scope Process Bypass`.

To install without building, copy `dist\SoundCheckASM.jar` into
`<MARS-LE>\mars\mips\instructions\customlangs\`.

## Run a program

**In the MARS-LE window:**

1. Start MARS-LE (`java -jar Mars.jar` in the MARS-LE folder).
2. Choose **Tools > Language Switcher > SoundCheckASM**.
3. Open `examples\01_mix_check.asm`, press **Assemble** (F3), then **Run** (F5).
4. Output appears in the Run I/O panel. Sound memory and channel state appear
   in the Data Segment window at `0x10010000` (channel gains at
   `0x10011000`, mute flags at `0x10011020`).

**From the command line:**

```powershell
.\run.ps1 examples\01_mix_check.asm
.\run.ps1 examples\02_fade_automation.asm
```

## Run the tests

```powershell
.\run_tests.ps1
```

This runs the 3 example programs and 31 tests, compares each program's
**complete** output with its `.expected` file, prints PASS/FAIL, and writes
[`test_results.md`](test_results.md). Latest run: **34 / 34 passed**.

| Category | Tests | Examples |
| --- | --- | --- |
| Normal (one per instruction) | 01-09 | patch, boost, trim, solo, archive/recall, sync taken and not taken, cue, gain/mute |
| Edge cases | 10-16 | negative values, writes to `$zero`, ±16-bit immediate limits, first/last memory word, channel 0/7 and gain 0/100, loops, no `close` |
| Runtime errors | 17, 19-25 | gain 101, mute 2, channel 8, unaligned/too-high/negative address, add and subtract overflow |
| Assembler errors | 18, 26-31 | negative gain, unknown instruction, MIPS `add` rejected, undefined label, immediate 32768, wrong operand count, bad register |

## The two demonstrations

### Example 1: Live mix check

**Input:** [`examples/01_mix_check.asm`](examples/01_mix_check.asm). It sets
eight channel gains (90, 75, 60, 80, 45, 70, 30, 55), saves each level to
sound memory, and mutes channels 2 and 6. A loop then walks all eight
channels and uses a bit mask (`solo`) to skip the muted ones.

**Expected:** total of live channels = 90+75+80+45+70+55 = **415**, live
channels = **6**, headroom under a 500 limit = **85**.

**Actual:**

```text
Channel 0 gain set to 90
...                         (one line per channel)
Channel 7 gain set to 55
Channel 2 muted
Channel 6 muted
415
6
85
Program closed normally.
```

Matches the expected output exactly (see `test_results.md`).

### Example 2: Fade automation

**Input:** [`examples/02_fade_automation.asm`](examples/02_fade_automation.asm).
It fades channel 3 from 100 to 0 in steps of 20, saving each step as a
snapshot in sound memory (address 256 and up). At silence it mutes the
channel, plays the snapshots back in reverse, and unmutes the channel.

**Expected:** 100 80 60 40 20 0, then "muted", 6 snapshots, then 0 20 40 60
80 100 and "unmuted".

**Actual:**

```text
Channel 3 gain set to 100
100
80
60
40
20
0
Channel 3 muted
6
0
20
40
60
80
100
Channel 3 unmuted
Program closed normally.
```

Matches the expected output exactly.

## Design notes

* **Encoding.** Every instruction is one 32-bit word with its own 6-bit
  opcode (1-12), so encodings cannot conflict. The full table is in
  [`docs/SPEC.md`](docs/SPEC.md#5-binary-encoding).
* **State in MARS memory.** Sound memory and channel state live in MARS data
  memory, so they are cleared on every assemble and are visible in the GUI.
* **Errors stop the program.** Bad gain, mute, channel, or address values and
  arithmetic overflow raise a MARS runtime exception that names the line.

## Sources and acknowledgments

* **MARS-LE**, the custom-language fork of the MARS MIPS simulator by
  J. Edelman, J. Law, and D. Dabish (2025), based on MARS by Pete Sanderson
  and Kenneth Vollmar. SoundCheckASM uses its `CustomAssembly`,
  `BasicInstruction`, and `BuildCustomLang` APIs.
* **AI assistance.** ChatGPT (OpenAI) helped write the Module 2
  implementation, tests, and progress report. Claude (Anthropic, via Claude
  Code) helped with the final project: fixing the memory encoding bug,
  moving state into MARS memory, the command-line runner, the expanded test
  suite, the example programs, the documentation, and the presentation. All
  code was built and tested on my machine, and I reviewed every result.
