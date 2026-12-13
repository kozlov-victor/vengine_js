package com.vengine.js.ast.terminals;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class BooleanLiteralNode extends AbstractNode {

    public BooleanLiteralNode(Token token) {
        super(token);
    }

}
