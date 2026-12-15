package com.vengine.js.ast.loop;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

import java.util.List;


@ToString
public class ForLoopNode extends AbstractNode {

    private final AbstractNode condition;
    private final AbstractNode initializeStatement;
    private final AbstractNode loopStatement;
    private final List<AbstractNode> body;

    public ForLoopNode(AbstractNode initializeStatement, AbstractNode condition, AbstractNode loopStatement, List<AbstractNode> body, Token token) {
        super(token);
        this.initializeStatement = initializeStatement;
        this.condition = condition;
        this.loopStatement = loopStatement;
        this.body = body;
        this.setChildren(body, initializeStatement, condition, loopStatement);
    }
}
