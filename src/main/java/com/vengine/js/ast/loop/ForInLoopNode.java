package com.vengine.js.ast.loop;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

import java.util.List;


@ToString
public class ForInLoopNode extends AbstractNode {

    private final AbstractNode initializeStatement;
    private final AbstractNode iterableObject;
    private final List<AbstractNode> body;

    public ForInLoopNode(AbstractNode initializeStatement, AbstractNode iterableObject, List<AbstractNode> body, Token token) {
        super(token);
        this.initializeStatement = initializeStatement;
        this.iterableObject = iterableObject;
        this.body = body;
        this.setChildren(body, initializeStatement, iterableObject);
    }
}
