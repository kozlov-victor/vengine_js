package com.vengine.js.vm;

import com.vengine.js.runtime.JsContext;
import com.vengine.js.runtime.JsUndefined;
import com.vengine.js.runtime.JsValue;

import java.util.ArrayDeque;
import java.util.Deque;

public final class BytecodeVirtualMachine {

    private final Deque<JsValue> stack = new ArrayDeque<>();

    JsValue execute(BytecodeProgram program, JsContext context) {
        for (Instruction instruction : program.instructions()) {
            instruction.doOperations(this, context);
        }
        if (stack.isEmpty()) return JsUndefined.INSTANCE;
        else return stack.pop();
    }

    private void assertNotEmpty(Instruction instruction) {
        if (stack.isEmpty()) {
            throw new IllegalStateException(
                    "Bytecode stack underflow at line " + instruction.token().lineNum + " col " + instruction.token().colNum
            );
        }
    }

    JsValue pop(Instruction instruction) {
        assertNotEmpty(instruction);
        return stack.pollLast();
    }

    void push(JsValue value) {
        stack.add(value);
        System.out.printf("pushed to stack. Current:" + stack);
    }

    JsValue take(Instruction instruction) {
        assertNotEmpty(instruction);
        return stack.peekLast();
    }

}
