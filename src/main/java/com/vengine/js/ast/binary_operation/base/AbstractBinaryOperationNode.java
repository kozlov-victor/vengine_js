package com.vengine.js.ast.binary_operation.base;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public abstract class AbstractBinaryOperationNode extends AbstractNode {
    protected final AbstractNode left;
    protected final AbstractNode right;

    protected AbstractBinaryOperationNode(AbstractNode left, AbstractNode right, Token token) {
        super(token);
        this.left = left;
        this.right = right;
        this.setChildren(left, right);
    }
}
