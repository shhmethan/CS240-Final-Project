package mars.mips.instructions.customlangs;

import java.util.Arrays;

import mars.*;
import mars.mips.hardware.*;
import mars.mips.instructions.*;
import mars.simulator.*;
import mars.util.*;

public class SoundCheckASM extends CustomAssembly {

    public SoundCheckASM() {
        enabled = true;
    }

    private static final int MEMORY_WORDS = 1024;
    private static final int CHANNEL_COUNT = 8;

    private static final int[] SOUND_MEMORY =
        new int[MEMORY_WORDS];

    private static final int[] CHANNEL_GAIN =
        new int[CHANNEL_COUNT];

    private static final boolean[] CHANNEL_MUTED =
        new boolean[CHANNEL_COUNT];

    @Override
    public String getName() {
        return "SoundCheckASM";
    }

    @Override
    public String getDescription() {
        return "A custom assembly language for simulated sound checks.";
    }

    private static void resetState() {
        Arrays.fill(SOUND_MEMORY, 0);
        Arrays.fill(CHANNEL_GAIN, 0);
        Arrays.fill(CHANNEL_MUTED, false);
    }

    private static int signedImmediate(int value) {
        return value << 16 >> 16;
    }

    private static void fail(String message)
            throws ProcessingException {

        SystemIO.printString(
            "Runtime error: " + message + "\n"
        );

        throw new ProcessingException();
    }

    private static int validChannel(int channel)
            throws ProcessingException {

        if (channel < 0 || channel >= CHANNEL_COUNT) {
            fail("channel must be between 0 and 7");
        }

        return channel;
    }

    private static int memoryIndex(int address)
            throws ProcessingException {

        if (address < 0 || address > 0xFFC) {
            fail(
                "memory address must be between "
                + "0x00000000 and 0x00000FFC"
            );
        }

        if (address % 4 != 0) {
            fail("memory address must be word-aligned");
        }

        return address / 4;
    }

    @Override
    protected void populate() {
        resetState();

        /*
         * patch rd, immediate
         */
        instructionList.add(
            new BasicInstruction(
                "patch $t0,-100",
                "Set a register to an immediate value.",
                BasicInstructionFormat.I_FORMAT,
                "000001 fffff 00000 ssssssssssssssss",
                new SimulationCode() {
                    public void simulate(
                            ProgramStatement statement)
                            throws ProcessingException {

                        int[] operands =
                            statement.getOperands();

                        RegisterFile.updateRegister(
                            operands[0],
                            signedImmediate(operands[1])
                        );
                    }
                }
            )
        );

        /*
         * boost rd, rs, rt
         */
        instructionList.add(
            new BasicInstruction(
                "boost $t0,$t1,$t2",
                "Add two register values.",
                BasicInstructionFormat.R_FORMAT,
                "000010 sssss ttttt fffff 00000000000",
                new SimulationCode() {
                    public void simulate(
                            ProgramStatement statement)
                            throws ProcessingException {

                        int[] operands =
                            statement.getOperands();

                        int left =
                            RegisterFile.getValue(operands[1]);

                        int right =
                            RegisterFile.getValue(operands[2]);

                        long result =
                            (long) left + right;

                        if (result > Integer.MAX_VALUE
                                || result < Integer.MIN_VALUE) {
                            fail("arithmetic overflow");
                        }

                        RegisterFile.updateRegister(
                            operands[0],
                            (int) result
                        );
                    }
                }
            )
        );

        /*
         * trim rd, rs, rt
         */
        instructionList.add(
            new BasicInstruction(
                "trim $t0,$t1,$t2",
                "Subtract one register value from another.",
                BasicInstructionFormat.R_FORMAT,
                "000011 sssss ttttt fffff 00000000000",
                new SimulationCode() {
                    public void simulate(
                            ProgramStatement statement)
                            throws ProcessingException {

                        int[] operands =
                            statement.getOperands();

                        int left =
                            RegisterFile.getValue(operands[1]);

                        int right =
                            RegisterFile.getValue(operands[2]);

                        long result =
                            (long) left - right;

                        if (result > Integer.MAX_VALUE
                                || result < Integer.MIN_VALUE) {
                            fail("arithmetic overflow");
                        }

                        RegisterFile.updateRegister(
                            operands[0],
                            (int) result
                        );
                    }
                }
            )
        );

        /*
         * solo rd, rs, rt
         */
        instructionList.add(
            new BasicInstruction(
                "solo $t0,$t1,$t2",
                "Perform a bitwise AND operation.",
                BasicInstructionFormat.R_FORMAT,
                "000100 sssss ttttt fffff 00000000000",
                new SimulationCode() {
                    public void simulate(
                            ProgramStatement statement)
                            throws ProcessingException {

                        int[] operands =
                            statement.getOperands();

                        int left =
                            RegisterFile.getValue(operands[1]);

                        int right =
                            RegisterFile.getValue(operands[2]);

                        RegisterFile.updateRegister(
                            operands[0],
                            left & right
                        );
                    }
                }
            )
        );

        /*
         * recall rt, offset(rs)
         */
        instructionList.add(
            new BasicInstruction(
                "recall $t0,0($s0)",
                "Load a value from simulated sound memory.",
                BasicInstructionFormat.I_FORMAT,
                "000101 sssss fffff tttttttttttttttt",
                new SimulationCode() {
                    public void simulate(
                            ProgramStatement statement)
                            throws ProcessingException {

                        int[] operands =
                            statement.getOperands();

                        int destination =
                            operands[0];

                        int offset =
                            signedImmediate(operands[1]);

                        int baseRegister =
                            operands[2];

                        int baseAddress =
                            RegisterFile.getValue(baseRegister);

                        int address =
                            baseAddress + offset;

                        int index =
                            memoryIndex(address);

                        RegisterFile.updateRegister(
                            destination,
                            SOUND_MEMORY[index]
                        );
                    }
                }
            )
        );

        /*
         * archive rt, offset(rs)
         */
        instructionList.add(
            new BasicInstruction(
                "archive $t0,0($s0)",
                "Store a value in simulated sound memory.",
                BasicInstructionFormat.I_FORMAT,
                "000110 sssss fffff tttttttttttttttt",
                new SimulationCode() {
                    public void simulate(
                            ProgramStatement statement)
                            throws ProcessingException {

                        int[] operands =
                            statement.getOperands();

                        int sourceRegister =
                            operands[0];

                        int offset =
                            signedImmediate(operands[1]);

                        int baseRegister =
                            operands[2];

                        int baseAddress =
                            RegisterFile.getValue(baseRegister);

                        int address =
                            baseAddress + offset;

                        int index =
                            memoryIndex(address);

                        SOUND_MEMORY[index] =
                            RegisterFile.getValue(
                                sourceRegister
                            );
                    }
                }
            )
        );

        /*
         * cue label
         */
        instructionList.add(
            new BasicInstruction(
                "cue target",
                "Jump to another point in the program.",
                BasicInstructionFormat.J_FORMAT,
                "000111 ffffffffffffffffffffffffff",
                new SimulationCode() {
                    public void simulate(
                            ProgramStatement statement)
                            throws ProcessingException {

                        int[] operands =
                            statement.getOperands();

                        int target =
                            (RegisterFile.getProgramCounter()
                                & 0xF0000000)
                            | (operands[0] << 2);

                        Globals.instructionSet.processJump(
                            target
                        );
                    }
                }
            )
        );

        /*
         * sync rs, rt, label
         */
        instructionList.add(
            new BasicInstruction(
                "sync $t0,$t1,target",
                "Branch when two registers are equal.",
                BasicInstructionFormat.I_BRANCH_FORMAT,
                "001000 fffff sssss tttttttttttttttt",
                new SimulationCode() {
                    public void simulate(
                            ProgramStatement statement)
                            throws ProcessingException {

                        int[] operands =
                            statement.getOperands();

                        int first =
                            RegisterFile.getValue(operands[0]);

                        int second =
                            RegisterFile.getValue(operands[1]);

                        if (first == second) {
                            Globals.instructionSet.processBranch(
                                operands[2]
                            );
                        }
                    }
                }
            )
        );

        /*
         * close
         */
        instructionList.add(
            new BasicInstruction(
                "close",
                "End the SoundCheckASM program.",
                BasicInstructionFormat.R_FORMAT,
                "001001 00000 00000 00000 00000 000000",
                new SimulationCode() {
                    public void simulate(
                            ProgramStatement statement)
                            throws ProcessingException {

                        SystemIO.printString(
                            "Program closed normally.\n"
                        );

                        throw new ProcessingException();
                    }
                }
            )
        );

        /*
         * announce rs
         */
        instructionList.add(
            new BasicInstruction(
                "announce $t0",
                "Print the value of a register.",
                BasicInstructionFormat.R_FORMAT,
                "001010 00000 00000 fffff 00000 000000",
                new SimulationCode() {
                    public void simulate(
                            ProgramStatement statement)
                            throws ProcessingException {

                        int[] operands =
                            statement.getOperands();

                        int value =
                            RegisterFile.getValue(
                                operands[0]
                            );

                        SystemIO.printString(
                            value + "\n"
                        );
                    }
                }
            )
        );

        /*
         * gain rs, immediate
         */
        instructionList.add(
            new BasicInstruction(
                "gain $t0,60",
                "Set a simulated channel gain from 0 to 100.",
                BasicInstructionFormat.I_FORMAT,
                "001011 fffff 00000 ssssssssssssssss",
                new SimulationCode() {
                    public void simulate(
                            ProgramStatement statement)
                            throws ProcessingException {

                        int[] operands =
                            statement.getOperands();

                        int channel =
                            validChannel(
                                RegisterFile.getValue(
                                    operands[0]
                                )
                            );

                        int gain =
                            signedImmediate(operands[1]);

                        if (gain < 0 || gain > 100) {
                            fail(
                                "gain must be between 0 and 100"
                            );
                        }

                        CHANNEL_GAIN[channel] =
                            gain;

                        SystemIO.printString(
                            "Channel "
                            + channel
                            + " gain set to "
                            + gain
                            + "\n"
                        );
                    }
                }
            )
        );

        /*
         * mute rs, immediate
         *
         * 0 = unmuted
         * 1 = muted
         */
        instructionList.add(
            new BasicInstruction(
                "mute $t0,1",
                "Mute or unmute a simulated channel.",
                BasicInstructionFormat.I_FORMAT,
                "001100 fffff 00000 ssssssssssssssss",
                new SimulationCode() {
                    public void simulate(
                            ProgramStatement statement)
                            throws ProcessingException {

                        int[] operands =
                            statement.getOperands();

                        int channel =
                            validChannel(
                                RegisterFile.getValue(
                                    operands[0]
                                )
                            );

                        int muteValue =
                            signedImmediate(operands[1]);

                        if (muteValue != 0
                                && muteValue != 1) {
                            fail(
                                "mute value must be 0 or 1"
                            );
                        }

                        CHANNEL_MUTED[channel] =
                            muteValue == 1;

                        if (CHANNEL_MUTED[channel]) {
                            SystemIO.printString(
                                "Channel "
                                + channel
                                + " muted\n"
                            );
                        } else {
                            SystemIO.printString(
                                "Channel "
                                + channel
                                + " unmuted\n"
                            );
                        }
                    }
                }
            )
        );
    }
}