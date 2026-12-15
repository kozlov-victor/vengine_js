package com.vengine.js.ast.generic;

import com.vengine.js.lexer.Token;
import lombok.Getter;
import lombok.ToString;

import java.util.List;

@ToString
public class BlockNode extends AbstractNode {

    @Getter private final List<AbstractNode> body;

    public BlockNode(List<AbstractNode> body, Token token) {
        super(token);
        this.body = body;
        this.setChildren(body);
    }
}
