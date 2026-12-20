package com.vengine.js.ast.conditional_operation.if_condition;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.ast.generic.BlockNode;
import com.vengine.js.lexer.Token;
import lombok.Getter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@ToString(callSuper = true)
public class IfNode extends AbstractNode {

    @Getter private final AbstractNode check;
    @Getter private final BlockNode statementNode;
    @Getter private final List<ElseIfNode> elseIfNodes;
    @Getter private final BlockNode elseNode;

    public IfNode(
        AbstractNode check,
        BlockNode statementNode,
        List<ElseIfNode> elseIfNodes,
        BlockNode elseNode,
        Token token
    ) {
        super(token);
        this.check = check;
        this.statementNode = statementNode;
        this.elseIfNodes = elseIfNodes;
        this.elseNode = elseNode;
        this.setChildren(List.copyOf(elseIfNodes), check, statementNode, elseNode);
    }
}
