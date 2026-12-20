package com.vengine.js.vm;

import com.vengine.js.lexer.Token;
import com.vengine.js.runtime.JsContext;
import com.vengine.js.runtime.JsOperations;
import com.vengine.js.runtime.JsValue;

import java.io.PrintStream;

public interface Instruction {

    Token token();
    void doOperations(BytecodeVirtualMachine vm, JsContext context);
    void printAsm(PrintStream out);

    record Push(JsValue value, Token token) implements Instruction {
        @Override
        public void doOperations(BytecodeVirtualMachine vm, JsContext context) {
            vm.push(value);
            //System.out.println("Push: pushed " + value);
        }
        @Override
        public void printAsm(PrintStream out) {
            out.println(this.getClass().getSimpleName() + " [" + JsOperations.toString(value) + "]");
        }
    }

    record Load(String name, Token token) implements Instruction {
        @Override
        public void doOperations(BytecodeVirtualMachine vm, JsContext context) {
            JsValue value = vm.currentContext().getVariable(name);
            vm.push(value);
            //System.out.println("Load: load " + value + " by name '" + name + "'");
        }
        @Override
        public void printAsm(PrintStream out) {
            out.println(this.getClass().getSimpleName() + " '" + name + "'");
        }
    }

    record Declare(String name, Token token) implements Instruction {
        @Override
        public void doOperations(BytecodeVirtualMachine vm, JsContext context) {
            JsValue value = vm.pop(this);
            vm.currentContext().setVariable(name, value);
            //System.out.println("Declare: declared variable '" + name + "' with value " + value);
        }
        @Override
        public void printAsm(PrintStream out) {
            out.println(this.getClass().getSimpleName() + " '" + name + "'");
        }
    }

    record Assign(String name, Token token) implements Instruction {
        @Override
        public void doOperations(BytecodeVirtualMachine vm, JsContext context) {
            vm.currentContext().assignVariable(name, vm.pop(this));
        }
        @Override
        public void printAsm(PrintStream out) {
            out.println(this.getClass().getSimpleName() + " '" + name + "'");
        }
    }

    record EnterScope(Token token) implements Instruction {
        @Override
        public void doOperations(BytecodeVirtualMachine vm, JsContext context) {
            vm.enterScope(this);
        }
        @Override
        public void printAsm(PrintStream out) {
            out.println(this.getClass().getSimpleName());
        }
    }

    record ExitScope(Token token) implements Instruction {
        @Override
        public void doOperations(BytecodeVirtualMachine vm, JsContext context) {
            vm.exitScope(this);
        }
        @Override
        public void printAsm(PrintStream out) {
            out.println(this.getClass().getSimpleName());
        }
    }

    record Add(Token token) implements Instruction {
        @Override
        public void doOperations(BytecodeVirtualMachine vm, JsContext context) {
            JsValue right = vm.pop(this);
            JsValue left = vm.pop(this);
            JsValue value = JsOperations.add(left, right);
            vm.push(value);
            //System.out.println("Add: added " + value);
        }
        @Override
        public void printAsm(PrintStream out) {
            out.println(this.getClass().getSimpleName());
        }
    }

    record GreaterThan(Token token) implements Instruction {
        @Override
        public void doOperations(BytecodeVirtualMachine vm, JsContext context) {
            JsValue right = vm.pop(this);
            JsValue left = vm.pop(this);
            vm.push(JsOperations.greaterThan(left, right));
        }
        @Override
        public void printAsm(PrintStream out) {
            out.println(this.getClass().getSimpleName());
        }
    }

    record JumpIfFalse(int target, Token token) implements Instruction {
        @Override
        public void doOperations(BytecodeVirtualMachine vm, JsContext context) {
            if (!JsOperations.isTruthy(vm.pop(this))) vm.jump(target, this);
        }
        @Override
        public void printAsm(PrintStream out) {
            out.println(this.getClass().getSimpleName() + " " + target);
        }
    }

    record Jump(int target, Token token) implements Instruction {
        @Override
        public void doOperations(BytecodeVirtualMachine vm, JsContext context) {
            vm.jump(target, this);
        }
        @Override
        public void printAsm(PrintStream out) {
            out.println(this.getClass().getSimpleName() + " " + target);
        }
    }
}
