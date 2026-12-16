# Demo video script (target 4:30, limit 5:00)

The narration for each slide is in that slide's speaker notes, so you can
read it in Present mode. The live demo part is below.

## Before you record

1. Run `.\build.ps1` once.
2. Run `.\run_tests.ps1` once, so `test_results.md` is fresh. The full run
   takes about 20 seconds, so you can show the whole run.
3. Open MARS-LE (`java -jar Mars.jar` in `C:\MARS-LE-main`), choose
   **Tools > Language Switcher > SoundCheckASM**, and close the switcher.
4. In the Data Segment window, **uncheck "Hexadecimal Values"** so memory
   shows decimal numbers.
5. Open the slides in Present mode in a second window.

## Timeline

| Time | Screen | What to do / say |
| --- | --- | --- |
| 0:00-0:35 | Slide 1, Goal | Read the speaker notes: what SoundCheckASM is and the goal. |
| 0:35-1:15 | Slide 2, Design | The 12 instructions in four groups; one word per instruction; point at the `archive` encoding. |
| 1:15-1:50 | Slide 3, Implementation | How it plugs into MARS-LE; the four fixes since Module 2. |
| 1:50-2:50 | MARS-LE: **Example 1** | Open `examples\01_mix_check.asm`. Scroll to the loop and say: "the loop uses a bit mask to skip muted channels." Assemble (F3), Run (F5). Point at the Run I/O panel: **415, 6, 85**. Point at the Data Segment row at `0x10010000`: 90 75 60 80 45 70 30 55 (the level table), and the next row starts with 415 (the saved total). |
| 2:50-3:30 | MARS-LE: **Example 2** | Open `examples\02_fade_automation.asm`. Assemble, Run. Output shows 100 to 0, "muted", 6, 0 to 100, "unmuted". Scroll the Data Segment to `0x10010100` (address 256): the six snapshots 100 80 60 40 20 0. |
| 3:30-3:45 | MARS-LE: an error | Open `tests\17_invalid_gain_high.asm`, Assemble, Run: "gain must be between 0 and 100" names line 3. |
| 3:45-4:05 | Terminal | Show `.\run_tests.ps1` ending with **Passed: 34 / 34**. |
| 4:05-4:25 | Slide 4, Results | Expected vs actual for both examples; 34/34. |
| 4:25-4:55 | Slide 5, Lessons | Three lessons and what's next. "Thanks for watching." |

## For the "input, expected, actual" requirement

The video shows the input (the `.asm` file in the editor) and the actual
output (the Run I/O panel). Say the expected numbers out loud before you
press Run: "I expect 415, 6, and 85." Slide 4 then shows them side by side.
