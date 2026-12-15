package com.vengine.js.ast.ternary_operation;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class TernaryOperationNode extends AbstractNode {

    private final AbstractNode conditionNode;
    private final AbstractNode leftOperandNode;
    private final AbstractNode rightOperandNode;

    public TernaryOperationNode(AbstractNode conditionNode, AbstractNode leftOperandNode, AbstractNode rightOperandNode, Token token) {
        super(token);
        this.conditionNode = conditionNode;
        this.leftOperandNode = leftOperandNode;
        this.rightOperandNode = rightOperandNode;
        this.setChildren(conditionNode, leftOperandNode, rightOperandNode);
    }
}
