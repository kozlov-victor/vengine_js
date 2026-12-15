package com.vengine.js.ast.loop;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

import java.util.List;

@ToString
public class WhileLoopNode extends AbstractNode {

    private final AbstractNode condition;
    private final List<AbstractNode> body;

    public WhileLoopNode(AbstractNode condition, List<AbstractNode> body, Token token) {
        super(token);
        this.condition = condition;
        this.body = body;
        this.setChildren(body, condition);
    }
}
