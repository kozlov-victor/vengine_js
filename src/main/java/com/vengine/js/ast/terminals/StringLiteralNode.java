package com.vengine.js.ast.terminals;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.Getter;
import lombok.ToString;

@ToString
public class StringLiteralNode extends AbstractNode {

    @Getter private final String rawValue;

    public StringLiteralNode(Token token) {
        super(token);
        this.rawValue = token.value;
    }

}
