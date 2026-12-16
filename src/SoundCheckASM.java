package mars.mips.instructions.customlangs;

import mars.*;
import mars.mips.hardware.*;
import mars.mips.instructions.*;
import mars.simulator.*;
import mars.util.*;

/**
 * SoundCheckASM: a custom assembly language for MARS-LE that models a
 * small live-sound mixing console.
 *
 * Programming model
 *   - 32-bit words, the 32 standard MARS registers ($zero is always 0).
 *   - "Sound memory": a 4 KiB word-addressed window, addresses 0x000-0xFFC.
 *     It is stored in MARS data memory starting at Memory.dataBaseAddress
 *     (0x10010000 by default), so it is cleared on every assemble and can be
 *     watched in the MARS Data Segment window.
 *   - Eight mixer channels (0-7). Each has a gain (0-100) and a mute flag.
 *     Channel state lives directly after sound memory:
 *       gain of channel c  -> data base + 0x1000 + 4*c
 *       mute of channel c  -> data base + 0x1020 + 4*c   (1 = muted)
 *
 * All runtime errors stop the program with a MARS runtime exception that
 * names the source line, for example:
 *   Error in prog.asm line 2: Runtime exception at 0x00400004:
 *   gain must be between 0 and 100
 *
 * See docs/SPEC.md for the full specification and encoding table.
 */
public class SoundCheckASM extends CustomAssembly {

    public SoundCheckASM() {
        enabled = true;
    }

    /** Size of addressable sound memory in bytes (1024 words). */
    private static final int SOUND_MEMORY_BYTES = 0x1000;

    /** Highest valid word address in sound memory. */
    private static final int SOUND_MEMORY_LAST = SOUND_MEMORY_BYTES - 4;

    private static final int CHANNEL_COUNT = 8;
    private static final int GAIN_TABLE = 0x1000;
    private static final int MUTE_TABLE = 0x1020;

    @Override
    public String getName() {
        return "SoundCheckASM";
    }

    @Override
    public String getDescription() {
        return "A custom assembly language for simulated sound checks.";
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    /** Sign-extends the low 16 bits of an immediate operand. */
    private static int signedImmediate(int value) {
        return value << 16 >> 16;
    }

    /** Stops the program with a MARS runtime exception on this line. */
    private static void fail(ProgramStatement statement, String message)
            throws ProcessingException {
        throw new ProcessingException(statement, message);
    }

    private static int validChannel(ProgramStatement statement, int channel)
            throws ProcessingException {
        if (channel < 0 || channel >= CHANNEL_COUNT) {
            fail(statement, "channel must be between 0 and 7");
        }
        return channel;
    }

    /** Checks a sound-memory address and returns it unchanged. */
    private static int checkSoundAddress(ProgramStatement statement,
            int address) throws ProcessingException {
        if (address < 0 || address > SOUND_MEMORY_LAST) {
            fail(statement, "memory address must be between "
                    + "0x00000000 and 0x00000FFC");
        }
        if (address % 4 != 0) {
            fail(statement, "memory address must be word-aligned");
        }
        return address;
    }

    /** Reads a word at an offset from the start of SoundCheck storage. */
    private static int readWord(ProgramStatement statement, int offset)
            throws ProcessingException {
        try {
            return Globals.memory.getWord(Memory.dataBaseAddress + offset);
        } catch (AddressErrorException e) {
            throw new ProcessingException(statement, e);
        }
    }

    /** Writes a word at an offset from the start of SoundCheck storage. */
    private static void writeWord(ProgramStatement statement, int offset,
            int value) throws ProcessingException {
        try {
            Globals.memory.setWord(Memory.dataBaseAddress + offset, value);
        } catch (AddressErrorException e) {
            throw new ProcessingException(statement, e);
        }
    }

    /** Effective address for "rt, offset(base)" operands. */
    private static int effectiveAddress(ProgramStatement statement) {
        int[] operands = statement.getOperands();
        int offset = signedImmediate(operands[1]);
        int base = RegisterFile.getValue(operands[2]);
        return base + offset;
    }

    // ------------------------------------------------------------------
    // Instruction set
    // ------------------------------------------------------------------

    @Override
    protected void populate() {

        /* patch rd, imm16 : rd = sign-extended imm16 */
        instructionList.add(new BasicInstruction(
            "patch $t0,-100",
            "Patch: set a register to a 16-bit signed immediate value.",
            BasicInstructionFormat.I_FORMAT,
            "000001 fffff 00000 ssssssssssssssss",
            new SimulationCode() {
                public void simulate(ProgramStatement statement)
                        throws ProcessingException {
                    int[] operands = statement.getOperands();
                    RegisterFile.updateRegister(operands[0],
                            signedImmediate(operands[1]));
                }
            }));

        /* boost rd, rs, rt : rd = rs + rt (error on signed overflow) */
        instructionList.add(new BasicInstruction(
            "boost $t0,$t1,$t2",
            "Boost: add two registers (signed overflow is an error).",
            BasicInstructionFormat.R_FORMAT,
            "000010 sssss ttttt fffff 00000000000",
            new SimulationCode() {
                public void simulate(ProgramStatement statement)
                        throws ProcessingException {
                    int[] operands = statement.getOperands();
                    long result = (long) RegisterFile.getValue(operands[1])
                            + RegisterFile.getValue(operands[2]);
                    if (result > Integer.MAX_VALUE
                            || result < Integer.MIN_VALUE) {
                        fail(statement, "arithmetic overflow");
                    }
                    RegisterFile.updateRegister(operands[0], (int) result);
                }
            }));

        /* trim rd, rs, rt : rd = rs - rt (error on signed overflow) */
        instructionList.add(new BasicInstruction(
            "trim $t0,$t1,$t2",
            "Trim: subtract rt from rs (signed overflow is an error).",
            BasicInstructionFormat.R_FORMAT,
            "000011 sssss ttttt fffff 00000000000",
            new SimulationCode() {
                public void simulate(ProgramStatement statement)
                        throws ProcessingException {
                    int[] operands = statement.getOperands();
                    long result = (long) RegisterFile.getValue(operands[1])
                            - RegisterFile.getValue(operands[2]);
                    if (result > Integer.MAX_VALUE
                            || result < Integer.MIN_VALUE) {
                        fail(statement, "arithmetic overflow");
                    }
                    RegisterFile.updateRegister(operands[0], (int) result);
                }
            }));

        /* solo rd, rs, rt : rd = rs AND rt */
        instructionList.add(new BasicInstruction(
            "solo $t0,$t1,$t2",
            "Solo: bitwise AND of two registers.",
            BasicInstructionFormat.R_FORMAT,
            "000100 sssss ttttt fffff 00000000000",
            new SimulationCode() {
                public void simulate(ProgramStatement statement)
                        throws ProcessingException {
                    int[] operands = statement.getOperands();
                    RegisterFile.updateRegister(operands[0],
                            RegisterFile.getValue(operands[1])
                            & RegisterFile.getValue(operands[2]));
                }
            }));

        /* recall rt, offset(base) : rt = soundMemory[base + offset] */
        instructionList.add(new BasicInstruction(
            "recall $t0,-100($s0)",
            "Recall: load a word from sound memory.",
            BasicInstructionFormat.I_FORMAT,
            "000101 ttttt fffff ssssssssssssssss",
            new SimulationCode() {
                public void simulate(ProgramStatement statement)
                        throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int address = checkSoundAddress(statement,
                            effectiveAddress(statement));
                    RegisterFile.updateRegister(operands[0],
                            readWord(statement, address));
                }
            }));

        /* archive rt, offset(base) : soundMemory[base + offset] = rt */
        instructionList.add(new BasicInstruction(
            "archive $t0,-100($s0)",
            "Archive: store a word in sound memory.",
            BasicInstructionFormat.I_FORMAT,
            "000110 ttttt fffff ssssssssssssssss",
            new SimulationCode() {
                public void simulate(ProgramStatement statement)
                        throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int address = checkSoundAddress(statement,
                            effectiveAddress(statement));
                    writeWord(statement, address,
                            RegisterFile.getValue(operands[0]));
                }
            }));

        /* cue label : unconditional jump */
        instructionList.add(new BasicInstruction(
            "cue target",
            "Cue: jump to a label.",
            BasicInstructionFormat.J_FORMAT,
            "000111 ffffffffffffffffffffffffff",
            new SimulationCode() {
                public void simulate(ProgramStatement statement)
                        throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int target = (RegisterFile.getProgramCounter()
                            & 0xF0000000) | (operands[0] << 2);
                    Globals.instructionSet.processJump(target);
                }
            }));

        /* sync rs, rt, label : branch if rs == rt */
        instructionList.add(new BasicInstruction(
            "sync $t0,$t1,target",
            "Sync: branch to a label when two registers are equal.",
            BasicInstructionFormat.I_BRANCH_FORMAT,
            "001000 fffff sssss tttttttttttttttt",
            new SimulationCode() {
                public void simulate(ProgramStatement statement)
                        throws ProcessingException {
                    int[] operands = statement.getOperands();
                    if (RegisterFile.getValue(operands[0])
                            == RegisterFile.getValue(operands[1])) {
                        Globals.instructionSet.processBranch(operands[2]);
                    }
                }
            }));

        /* close : print a closing message and end the program */
        instructionList.add(new BasicInstruction(
            "close",
            "Close: end the program normally.",
            BasicInstructionFormat.R_FORMAT,
            "001001 00000 00000 00000 00000 000000",
            new SimulationCode() {
                public void simulate(ProgramStatement statement)
                        throws ProcessingException {
                    SystemIO.printString("Program closed normally.\n");
                    throw new ProcessingException();
                }
            }));

        /* announce rs : print the signed decimal value of rs */
        instructionList.add(new BasicInstruction(
            "announce $t0",
            "Announce: print a register as a signed decimal number.",
            BasicInstructionFormat.R_FORMAT,
            "001010 00000 00000 fffff 00000 000000",
            new SimulationCode() {
                public void simulate(ProgramStatement statement)
                        throws ProcessingException {
                    int[] operands = statement.getOperands();
                    SystemIO.printString(
                            RegisterFile.getValue(operands[0]) + "\n");
                }
            }));

        /* gain rs, imm16 : gain[channel rs] = imm (0-100) */
        instructionList.add(new BasicInstruction(
            "gain $t0,60",
            "Gain: set the gain (0-100) of the channel number held in rs.",
            BasicInstructionFormat.I_FORMAT,
            "001011 fffff 00000 ssssssssssssssss",
            new SimulationCode() {
                public void simulate(ProgramStatement statement)
                        throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int channel = validChannel(statement,
                            RegisterFile.getValue(operands[0]));
                    int gain = signedImmediate(operands[1]);
                    if (gain < 0 || gain > 100) {
                        fail(statement, "gain must be between 0 and 100");
                    }
                    writeWord(statement, GAIN_TABLE + 4 * channel, gain);
                    SystemIO.printString("Channel " + channel
                            + " gain set to " + gain + "\n");
                }
            }));

        /* mute rs, imm16 : mute[channel rs] = imm (0 = on, 1 = muted) */
        instructionList.add(new BasicInstruction(
            "mute $t0,1",
            "Mute: mute (1) or unmute (0) the channel number held in rs.",
            BasicInstructionFormat.I_FORMAT,
            "001100 fffff 00000 ssssssssssssssss",
            new SimulationCode() {
                public void simulate(ProgramStatement statement)
                        throws ProcessingException {
                    int[] operands = statement.getOperands();
                    int channel = validChannel(statement,
                            RegisterFile.getValue(operands[0]));
                    int muteValue = signedImmediate(operands[1]);
                    if (muteValue != 0 && muteValue != 1) {
                        fail(statement, "mute value must be 0 or 1");
                    }
                    writeWord(statement, MUTE_TABLE + 4 * channel,
                            muteValue);
                    SystemIO.printString("Channel " + channel
                            + (muteValue == 1 ? " muted\n" : " unmuted\n"));
                }
            }));
    }
}
