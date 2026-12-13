package com.vengine.js.ast.terminals;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class UndefinedLiteralNode extends AbstractNode {

    public UndefinedLiteralNode(Token token) {
        super(token);
    }

}
