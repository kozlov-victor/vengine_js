package com.vengine.js.ast.loop;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

import java.util.List;


@ToString
public class ForLoopNode extends AbstractNode {

    private final AbstractNode condition;
    private final List<AbstractNode> initializeStatements;
    private final List<AbstractNode> loopStatements;
    private final List<AbstractNode> body;

    public ForLoopNode(List<AbstractNode> initializeStatements, AbstractNode condition, List<AbstractNode> loopStatements, List<AbstractNode> body, Token token) {
        super(token);
        this.initializeStatements = initializeStatements;
        this.condition = condition;
        this.loopStatements = loopStatements;
        this.body = body;
    }
}
