package com.vengine.js.ast.binary_operation;

import com.vengine.js.ast.binary_operation.base.AbstractBinaryOperationNode;
import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString(callSuper = true)
public class MultiplicationNode extends AbstractBinaryOperationNode {

    public MultiplicationNode(AbstractNode left, AbstractNode right, Token token) {
        super(left, right, token);
    }

}
