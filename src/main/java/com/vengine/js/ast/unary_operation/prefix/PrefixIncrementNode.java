package com.vengine.js.ast.unary_operation.prefix;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.ast.terminals.VariableNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class PrefixIncrementNode extends AbstractNode {

    private final VariableNode variableNode;

    public PrefixIncrementNode(VariableNode variableNode, Token token) {
        super(token);
        this.variableNode = variableNode;
    }
}
