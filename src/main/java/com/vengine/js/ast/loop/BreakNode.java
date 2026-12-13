package com.vengine.js.ast.loop;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class BreakNode extends AbstractNode {

    public BreakNode(Token token) {
        super(token);
    }
}
