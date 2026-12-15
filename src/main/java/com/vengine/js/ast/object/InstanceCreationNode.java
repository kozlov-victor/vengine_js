package com.vengine.js.ast.object;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

import java.util.List;

@ToString
public class InstanceCreationNode extends AbstractNode {

    private final String constructorName;
    private final List<AbstractNode> arguments;

    public InstanceCreationNode(String constructorName, List<AbstractNode> arguments, Token token) {
        super(token);
        this.constructorName = constructorName;
        this.arguments = arguments;
        this.setChildren(arguments);
    }
}
