package com.vengine.js.vm;

import com.vengine.js.ast.assignment.AssignmentNode;
import com.vengine.js.ast.binary_operation.AdditionNode;
import com.vengine.js.ast.declaration.VarDeclarationNode;
import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.ast.terminals.*;
import com.vengine.js.runtime.*;

import java.util.ArrayList;
import java.util.List;

public final class BytecodeGenerator {

    private final List<Instruction> instructions = new ArrayList<>();

    public BytecodeProgram generate(List<AbstractNode> nodes) {
        instructions.clear();
        for (AbstractNode node : nodes) {
            generateInstructions(node);
        }
        return new BytecodeProgram(instructions);
    }

    private void generateInstructions(AbstractNode node) {
        var tok = node.getToken();
        switch (node) {
            case VarDeclarationNode varDeclarationNode -> {
                if (varDeclarationNode.expression == null) {
                    instructions.add(new Instruction.Push(JsUndefined.INSTANCE, tok));
                } else {
                    generateInstructions(varDeclarationNode.expression);
                }
                instructions.add(new Instruction.Declare(varDeclarationNode.varName, tok));
            }
            case NumericLiteralNode numericLiteralNode -> {
                double value = Double.parseDouble(tok.value);
                instructions.add(
                    new Instruction.Push(
                        new JsNumber(value), tok
                    )
                );
            }
            case StringLiteralNode stringLiteralNode -> {
                String value = tok.value;
                instructions.add(
                    new Instruction.Push(
                        new JsString(value), tok
                    )
                );
            }
            case BooleanLiteralNode booleanLiteralNode -> {
                boolean value = Boolean.parseBoolean(tok.value);
                instructions.add(
                    new Instruction.Push(
                        new JsBoolean(value), tok
                    )
                );
            }
            case NullLiteralNode nullLiteralNode -> instructions.add(
                new Instruction.Push(JsNull.INSTANCE, tok)
            );
            case UndefinedLiteralNode undefinedLiteralNode ->
                instructions.add(new Instruction.Push(JsUndefined.INSTANCE, tok)
            );
            case VariableNode variableNode ->
                instructions.add(new Instruction.Load(variableNode.varName, tok)
            );
            case AssignmentNode assignmentNode -> {
                generateInstructions(assignmentNode.expression);
                instructions.add(new Instruction.Declare(assignmentNode.varName, tok));
            }
            case AdditionNode additionNode -> {
                generateInstructions(additionNode.left);
                generateInstructions(additionNode.right);
                instructions.add(new Instruction.Add(tok));
            }
            default -> throw new BytecodeGenerationException("node not supported: " + node, tok);
        }
    }

}
