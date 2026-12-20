package com.vengine.js.vm;

import com.vengine.js.ast.assignment.AssignmentNode;
import com.vengine.js.ast.binary_operation.AdditionNode;
import com.vengine.js.ast.conditional_operation.GreaterThenNode;
import com.vengine.js.ast.conditional_operation.if_condition.ElseIfNode;
import com.vengine.js.ast.conditional_operation.if_condition.IfNode;
import com.vengine.js.ast.declaration.VarDeclarationNode;
import com.vengine.js.ast.declaration.VarDeclarationListNode;
import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.ast.generic.BlockNode;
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
            case VarDeclarationListNode declarationListNode -> {
                for (VarDeclarationNode declaration : declarationListNode.getDeclarations()) {
                    generateInstructions(declaration);
                }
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
                instructions.add(new Instruction.Assign(assignmentNode.varName, tok));
            }
            case AdditionNode additionNode -> {
                generateInstructions(additionNode.left);
                generateInstructions(additionNode.right);
                instructions.add(new Instruction.Add(tok));
            }
            case GreaterThenNode greaterThenNode -> {
                generateInstructions(greaterThenNode.left);
                generateInstructions(greaterThenNode.right);
                instructions.add(new Instruction.GreaterThan(tok));
            }
            case BlockNode blockNode -> {
                instructions.add(new Instruction.EnterScope(tok));
                for (AbstractNode statement : blockNode.getBody()) {
                    generateInstructions(statement);
                }
                instructions.add(new Instruction.ExitScope(tok));
            }
            case IfNode ifNode -> generateIf(ifNode);
            default -> throw new BytecodeGenerationException("node not supported: " + node, tok);
        }
    }

    private void generateIf(IfNode ifNode) {
        var endJumps = new ArrayList<Integer>();
        generateInstructions(ifNode.getCheck());
        int nextBranch = addJumpIfFalse(ifNode.getToken());
        generateInstructions(ifNode.getStatementNode());

        if (!ifNode.getElseIfNodes().isEmpty() || !ifNode.getElseNode().getBody().isEmpty()) {
            endJumps.add(addJump(ifNode.getToken()));
        }
        patchJumpIfFalse(nextBranch, instructions.size());

        for (ElseIfNode elseIfNode : ifNode.getElseIfNodes()) {
            generateInstructions(elseIfNode.getIfCheck());
            nextBranch = addJumpIfFalse(elseIfNode.getToken());
            generateInstructions(elseIfNode.getStatement());
            endJumps.add(addJump(elseIfNode.getToken()));
            patchJumpIfFalse(nextBranch, instructions.size());
        }

        generateInstructions(ifNode.getElseNode());
        int end = instructions.size();
        for (int jump : endJumps) {
            patchJump(jump, end);
        }
    }

    private int addJumpIfFalse(com.vengine.js.lexer.Token token) {
        int index = instructions.size();
        instructions.add(new Instruction.JumpIfFalse(-1, token));
        return index;
    }

    private int addJump(com.vengine.js.lexer.Token token) {
        int index = instructions.size();
        instructions.add(new Instruction.Jump(-1, token));
        return index;
    }

    private void patchJumpIfFalse(int index, int target) {
        var jump = (Instruction.JumpIfFalse) instructions.get(index);
        instructions.set(index, new Instruction.JumpIfFalse(target, jump.token()));
    }

    private void patchJump(int index, int target) {
        var jump = (Instruction.Jump) instructions.get(index);
        instructions.set(index, new Instruction.Jump(target, jump.token()));
    }

}
