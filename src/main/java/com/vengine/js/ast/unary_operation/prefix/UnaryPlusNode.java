package com.vengine.js.ast.unary_operation.prefix;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class UnaryPlusNode extends AbstractNode {

    private final AbstractNode node;

    public UnaryPlusNode(AbstractNode node, Token token) {
        super(token);
        this.node = node;
        this.setChildren(node);
    }
}
