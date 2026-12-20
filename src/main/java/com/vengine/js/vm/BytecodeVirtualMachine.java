package com.vengine.js.vm;

import com.vengine.js.runtime.JsContext;
import com.vengine.js.runtime.JsUndefined;
import com.vengine.js.runtime.JsValue;

import java.util.ArrayDeque;
import java.util.Deque;

public final class BytecodeVirtualMachine {

    private final Deque<JsValue> stack = new ArrayDeque<>();
    private final Deque<JsContext> contextStack = new ArrayDeque<>();
    private int instructionPointer;
    private int instructionCount;

    JsValue execute(BytecodeProgram program, JsContext context) {
        stack.clear();
        contextStack.clear();
        contextStack.push(context);
        instructionPointer = 0;
        instructionCount = program.instructions().size();
        while (instructionPointer < instructionCount) {
            Instruction instruction = program.instructions().get(instructionPointer++);
            instruction.doOperations(this, context);
        }
        if (stack.isEmpty()) return JsUndefined.INSTANCE;
        else return stack.pop();
    }

    JsContext currentContext() {
        if (contextStack.isEmpty()) {
            throw new IllegalStateException("Context stack is empty");
        }
        return contextStack.peek();
    }

    void enterScope(Instruction instruction) {
        contextStack.push(currentContext().createChild());
    }

    void exitScope(Instruction instruction) {
        if (contextStack.size() <= 1) {
            throw new IllegalStateException(
                    "Cannot exit root context at line " + instruction.token().lineNum
                            + " col " + instruction.token().colNum
            );
        }
        contextStack.pop();
    }

    void jump(int target, Instruction instruction) {
        if (target < 0 || target > instructionCount) {
            throw new IllegalStateException(
                    "Invalid jump target " + target + " at line " + instruction.token().lineNum
                            + " col " + instruction.token().colNum
            );
        }
        instructionPointer = target;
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
        //System.out.printf("pushed to stack. Current:" + stack);
    }

}
