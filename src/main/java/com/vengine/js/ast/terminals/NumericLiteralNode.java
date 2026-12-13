package com.vengine.js.ast.terminals;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class NumericLiteralNode extends AbstractNode {

    public NumericLiteralNode(Token token) {
        super(token);
    }

}
