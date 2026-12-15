package com.vengine.js.ast.unary_operation.postfix;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.ast.terminals.VariableNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class PostfixIncrementNode extends AbstractNode {

    private final VariableNode node;

    public PostfixIncrementNode(VariableNode node, Token token) {
        super(token);
        this.node = node;
        this.setChildren(node);
    }
}
