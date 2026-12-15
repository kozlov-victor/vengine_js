package com.vengine.js.ast.object;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

import java.util.List;

@ToString
public class ObjectMethodCallNode extends AbstractNode {

    private final AbstractNode object;
    private final String methodName;
    private final List<AbstractNode> arguments;
    private final boolean optional;

    public ObjectMethodCallNode(AbstractNode object, String methodName, List<AbstractNode> arguments, boolean optional, Token token) {
        super(token);
        this.object = object;
        this.methodName = methodName;
        this.optional = optional;
        this.arguments = arguments;
        this.setChildren(arguments, object);
    }
}
