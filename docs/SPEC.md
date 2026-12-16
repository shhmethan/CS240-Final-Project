# SoundCheckASM Language Specification

Version 2.0 (Final Project), December 2026. Author: Ethan.

This is the specification for SoundCheckASM as it is implemented in
`src/SoundCheckASM.java`. It replaces the Module 1 draft. The
[change log](#9-changes-since-module-2) at the end lists what changed
since Module 2.

## 1. Goals

SoundCheckASM is a small assembly language for MARS-LE. It models a
live-sound mixing console: registers hold numbers, a block of "sound memory"
holds saved levels and snapshots, and eight mixer channels have a gain and a
mute switch. The goals are:

1. **Readable.** The instruction names come from sound engineering (patch,
   boost, trim, solo, cue), so programs read like a sound check.
2. **Complete enough to write real programs.** It has arithmetic, logic,
   memory, a conditional branch, a jump, and output, so it can express loops
   and table walks.
3. **Safe.** Bad values (an impossible gain, a bad address, overflow) stop the
   program with a clear error message instead of failing silently.
4. **Faithful to MIPS-style hardware.** Every instruction is one 32-bit word
   with a fixed, non-conflicting binary encoding.

## 2. Programming model

| Item | Definition |
| --- | --- |
| Word size | 32 bits. All registers, memory words, and instructions are 32 bits. Arithmetic is signed two's complement. |
| Registers | The 32 standard MARS registers (`$zero`, `$at`, `$v0`-`$v1`, `$a0`-`$a3`, `$t0`-`$t9`, `$s0`-`$s7`, `$k0`-`$k1`, `$gp`, `$sp`, `$fp`, `$ra`), written by name or number (`$8`). `$zero` always reads 0, and writes to it are ignored. |
| Sound memory | 4 KiB, which is 1024 words. Byte addresses run from `0x000` to `0xFFC`. Every access is a whole word and the address must be a multiple of 4. All words start at 0. |
| Channels | 8 channels, numbered 0-7. Each has a gain (0-100, starts at 0) and a mute flag (0 = live, 1 = muted, starts at 0). |
| Program memory | The MARS text segment, starting at `0x00400000`. Each instruction is one word. |
| Execution | MARS fetches and runs one instruction at a time. The PC advances by 4 unless `cue` or a taken `sync` changes it. `close` ends the program normally. A runtime error ends it with an error message. If the program runs past its last instruction, it stops without the closing message. |

### Where state is stored

Sound memory and channel state are kept in MARS's data memory, so MARS
clears them every time a program is assembled, and you can watch them change
in the **Data Segment** window. The data base address is `0x10010000` by
default.

| SoundCheck state | MARS data address |
| --- | --- |
| Sound memory address `a` (0x000-0xFFC) | `0x10010000 + a` |
| Gain of channel `c` | `0x10011000 + 4c` |
| Mute flag of channel `c` | `0x10011020 + 4c` |

## 3. Syntax

* One instruction per line: `mnemonic operand,operand,...` Spaces after commas are allowed.
* Comments start with `#` and run to the end of the line.
* A label is a name followed by a colon (`loop:`). It can be on its own line or before an instruction.
* Immediates are decimal (`42`, `-100`) or hex (`0x2A`).
* Memory operands use `offset(base)`, for example `8($s0)`. The address is `base + offset`.
* Mnemonics are lower case. Standard MIPS instructions such as `add` are **not** part of the language.

## 4. Instruction reference

`R[x]` means the value in register x. `imm` means the immediate, sign-extended unless noted. "Assembly range" is what the assembler accepts. "Runtime check" is validated while the program runs.

| # | Instruction | Category | Syntax | Semantics | Ranges, flags and side effects |
| --- | --- | --- | --- | --- | --- |
| 1 | **patch** | Data | `patch rd, imm` | `R[rd] = imm` | imm: −32768 to 32767 (assembly). No flags. |
| 2 | **boost** | Arithmetic | `boost rd, rs, rt` | `R[rd] = R[rs] + R[rt]` | Signed overflow is a runtime error and `rd` is left unchanged. |
| 3 | **trim** | Arithmetic | `trim rd, rs, rt` | `R[rd] = R[rs] − R[rt]` | Signed overflow is a runtime error and `rd` is left unchanged. |
| 4 | **solo** | Logic | `solo rd, rs, rt` | `R[rd] = R[rs] AND R[rt]` | Bitwise; never fails. |
| 5 | **recall** | Memory | `recall rt, offset(base)` | `R[rt] = Mem[R[base] + offset]` | offset: −32768 to 32767. Address must be 0x000-0xFFC and a multiple of 4. |
| 6 | **archive** | Memory | `archive rt, offset(base)` | `Mem[R[base] + offset] = R[rt]` | Same address rules as recall. |
| 7 | **cue** | Control | `cue label` | `PC = label` | Unconditional jump inside the current 256 MB region. |
| 8 | **sync** | Control | `sync rs, rt, label` | if `R[rs] == R[rt]`, `PC = label` | Branch offset is ±32767 words from the next instruction. |
| 9 | **close** | Control | `close` | End the program. | Prints `Program closed normally.` |
| 10 | **announce** | I/O | `announce rs` | Print `R[rs]` as a signed decimal, then a newline. | — |
| 11 | **gain** | I/O (console) | `gain rs, imm` | `gain[R[rs]] = imm` | imm: 0 to 65535 at assembly, **0 to 100** at runtime. `R[rs]` must be a channel 0-7. Prints `Channel c gain set to g`. |
| 12 | **mute** | I/O (console) | `mute rs, imm` | `mute[R[rs]] = imm` | imm: 0 to 31 at assembly, **0 or 1** at runtime. `R[rs]` must be a channel 0-7. Prints `Channel c muted` or `Channel c unmuted`. |

There is no flags register. Conditions are tested by comparing two registers
with `sync`, so loops are written to stop at an exact value. See
[Limitations](#8-limitations).

## 5. Binary encoding

Every instruction is one 32-bit word. Bits 31-26 hold a 6-bit opcode, and
every instruction has its own opcode (1-12), so no two encodings can
conflict. The remaining fields follow the MIPS R, I, and J layouts.

| Format | 31-26 | 25-21 | 20-16 | 15-11 | 10-0 |
| --- | --- | --- | --- | --- | --- |
| R | opcode | rs | rt | rd | 0 |
| I | opcode | rs / base | rt | imm16 (bits 15-0) | |
| J | opcode | target26 (bits 25-0) | | | |

| Instruction | Format | Opcode | Bit pattern (31 to 0) | Example | Machine code |
| --- | --- | --- | --- | --- | --- |
| patch | I | 000001 | `000001 rd 00000 imm16` | `patch $t0,42` | `0x0500002A` |
| boost | R | 000010 | `000010 rs rt rd 00000000000` | `boost $t2,$t0,$t1` | `0x09095000` |
| trim | R | 000011 | `000011 rs rt rd 00000000000` | `trim $t2,$t0,$t1` | `0x0D095000` |
| solo | R | 000100 | `000100 rs rt rd 00000000000` | `solo $t2,$t0,$t1` | `0x11095000` |
| recall | I | 000101 | `000101 base rt offset16` | `recall $t1,8($s0)` | `0x16090008` |
| archive | I | 000110 | `000110 base rt offset16` | `archive $t1,8($s0)` | `0x1A090008` |
| cue | J | 000111 | `000111 target26` (word address) | `cue start` (start = 0x00400000) | `0x1C100000` |
| sync | I | 001000 | `001000 rs rt offset16` (words from PC+4) | `sync $t0,$t1,start` (8 words back) | `0x2109FFF8` |
| close | R | 001001 | `001001 00000 00000 00000 00000000000` | `close` | `0x24000000` |
| announce | R | 001010 | `001010 00000 00000 rs 00000000000` | `announce $t0` | `0x28004000` |
| gain | I | 001011 | `001011 rs 00000 imm16` | `gain $t0,60` | `0x2D00003C` |
| mute | I | 001100 | `001100 rs 00000 imm16` | `mute $t0,1` | `0x31000001` |

The machine codes in the last column come from MARS-LE's own text-segment
dump of these instructions, not from hand calculation.

## 6. Example programs

Every example below is in `examples/` with its expected output in a matching
`.expected` file, and runs as part of `run_tests.ps1`.

### Example 1: Live mix check (`examples/01_mix_check.asm`)

Sets the gain on all eight channels and saves each level in sound memory,
then mutes channels 2 and 6. A loop walks the eight channels using a bit
mask (`solo`) to skip muted ones and adds up the live levels. It reports the
total, the number of live channels, and the headroom left under a limit of 500.

Expected output (after the eight `gain` and two `mute` messages):

```
415      <- 90 + 75 + 80 + 45 + 70 + 55 (channels 2 and 6 skipped)
6        <- live channels
85       <- 500 - 415
Program closed normally.
```

### Example 2: Fade automation (`examples/02_fade_automation.asm`)

Records a fade-out on channel 3 from 100 to 0 in steps of 20, saving each
step to sound memory starting at address 256. At silence it mutes the
channel, then reads the snapshots back in reverse to play the fade-in, and
unmutes the channel.

Expected output:

```
Channel 3 gain set to 100
100, 80, 60, 40, 20, 0     (one per line)
Channel 3 muted
6                          <- snapshots recorded
0, 20, 40, 60, 80, 100     (one per line)
Channel 3 unmuted
Program closed normally.
```

### Example 3: Quick demo (`examples/00_quick_demo.asm`)

The proof-of-concept from Module 2. It configures seven channels, stores
and recalls their levels, and prints `350` (the total), `94` (350 AND 255),
and `260` (350 − 90).

## 7. Invalid programs and error messages

**Assembler errors** stop the program before it runs. MARS-LE reports the
file, line, and column:

| Invalid program | Message |
| --- | --- |
| Unknown mnemonic (`volume $t0,5`) | `"volume" is not a recognized operator` |
| MIPS instruction (`add $t0,$t1,$t2`) | `"add" is not a recognized operator` |
| Undefined label (`cue nowhere`) | `Symbol "nowhere" not found in symbol table.` |
| Immediate out of range (`patch $t0,32768`, `gain $t0,-1`, `mute $t0,40`) | `"32768": operand is out of range` |
| Wrong operand count (`boost $t0,$t1`) | `"boost": Too few or incorrectly formatted operands. Expected: boost $t0,$t1,$t2` |
| Not a register (`patch $t99,1`) | `"$t99": operand is of incorrect type` |

**Runtime errors** stop the program at the failing instruction. Output from
earlier instructions is kept. The format is
`Error in <file> line <n>: Runtime exception at <address>: <message>`.

| Cause | Message |
| --- | --- |
| Gain outside 0-100 | `gain must be between 0 and 100` |
| Mute value not 0 or 1 | `mute value must be 0 or 1` |
| Channel register not 0-7 | `channel must be between 0 and 7` |
| Address not a multiple of 4 | `memory address must be word-aligned` |
| Address below 0 or above 0xFFC | `memory address must be between 0x00000000 and 0x00000FFC` |
| `boost` or `trim` result does not fit in 32 bits | `arithmetic overflow` |

Every message in both tables has an automated test in `tests/`.

## 8. Limitations

* **Equality is the only branch condition.** Loops count up or down to an exact value. "Greater than" has to be built by hand.
* **`gain` and `mute` take immediates, not registers**, so a loop cannot set a channel's gain to a computed value.
* **There is no shift, OR, or multiply**, so a value is doubled with `boost r,r,r`.
* **No real audio.** Channel state is simulated and reported as text.
* **Output is numbers and fixed messages.** There is no string printing.

## 9. Changes since Module 2

| Change | Reason |
| --- | --- |
| Fixed the `recall`/`archive` encoding to `opcode base rt offset16` | The Module 2 encoding put the offset in the 5-bit register field and the base register in the immediate, and its operand template limited offsets to 0-31. Offsets of 32 or more were rejected, so most of the 4 KiB memory could not be reached by offset. |
| Sound memory and channel state moved into MARS data memory | Module 2 kept them in Java arrays that were never cleared between runs, so values leaked from one run into the next. MARS now clears them on every assemble, and they are visible in the Data Segment window. |
| Runtime errors are real MARS runtime exceptions | Module 2 printed the message and then ended the program the same way `close` does, so an error looked like a normal exit. Errors now give the line number and address. |
| Command-line runner enables only SoundCheckASM | From the command line, MARS-LE also enabled standard MIPS, so `add` was accepted. Tests now run the language alone, as the GUI Language Switcher does. |
