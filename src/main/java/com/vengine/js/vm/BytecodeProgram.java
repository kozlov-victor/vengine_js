package com.vengine.js.vm;

import java.io.PrintStream;
import java.util.List;

public record BytecodeProgram(List<Instruction> instructions) {

    public void printAsm(PrintStream out) {
        for (Instruction instruction : instructions) {
            instruction.printAsm(out);
        }
    }

}
