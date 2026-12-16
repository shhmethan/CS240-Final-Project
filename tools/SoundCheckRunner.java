package mars.mips.instructions.customlangs;

import mars.MarsLaunch;
import mars.mips.instructions.CustomAssembly;
import mars.mips.instructions.LanguageLoader;

/**
 * Command-line launcher that runs MARS-LE with ONLY the SoundCheckASM
 * instruction set enabled.
 *
 * By default MARS-LE merges every enabled language (including standard
 * MIPS) when it runs from the command line, so a MIPS instruction such as
 * "add" would be accepted inside a SoundCheckASM program. This launcher
 * disables every language except SoundCheckASM before MARS initializes,
 * which matches what Tools > Language Switcher > SoundCheckASM does in
 * the GUI.
 *
 * Usage (run from the MARS-LE folder):
 *   java -cp ".;<build dir>" mars.mips.instructions.customlangs.SoundCheckRunner nc program.asm
 * Any arguments are passed straight to MARS.
 */
public class SoundCheckRunner {

    public static void main(String[] args) {
        boolean found = false;
        for (CustomAssembly language : LanguageLoader.assemblyList) {
            boolean isSoundCheck =
                    "SoundCheckASM".equals(language.getName());
            language.enabled = isSoundCheck;
            found |= isSoundCheck;
        }
        if (!found) {
            System.out.println("SoundCheckASM.jar was not found in "
                    + "mars/mips/instructions/customlangs. Run build.ps1 "
                    + "first, from the repository folder.");
            System.exit(2);
        }
        new MarsLaunch(args);
    }
}
