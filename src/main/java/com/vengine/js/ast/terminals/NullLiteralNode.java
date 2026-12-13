package com.vengine.js.ast.terminals;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class NullLiteralNode extends AbstractNode {

    public NullLiteralNode(Token token) {
        super(token);
    }

}
