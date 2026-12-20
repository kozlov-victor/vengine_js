package com.vengine.js.vm;

import java.io.PrintStream;
import java.util.List;

public record BytecodeProgram(List<Instruction> instructions) {

    public void printAsm(PrintStream out) {
        int maxNumberLength = String.valueOf(instructions.size()).length();
        for (int i = 0; i < instructions.size(); i++) {
            out.print(padLeft(String.valueOf(i), maxNumberLength) + "| ");
            instructions.get(i).printAsm(out);
        }
    }

    private static String padLeft(String s, int n) {
        return String.format("%" + n + "s", s);
    }


}
