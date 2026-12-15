package com.vengine.js.ast.unary_operation.prefix;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class NotNode extends AbstractNode {

    private final AbstractNode node;

    public NotNode(AbstractNode node, Token token) {
        super(token);
        this.node = node;
        this.setChildren(node);
    }
}
