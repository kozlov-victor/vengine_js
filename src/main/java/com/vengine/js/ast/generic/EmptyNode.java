package com.vengine.js.ast.generic;

import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class EmptyNode extends AbstractNode {

    public EmptyNode(Token token) {
        super(token);
    }
}
