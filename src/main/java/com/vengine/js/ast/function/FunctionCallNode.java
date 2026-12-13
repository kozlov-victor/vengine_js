package com.vengine.js.ast.function;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

import java.util.List;

@ToString
public class FunctionCallNode extends AbstractNode {

    private final AbstractNode functionNode;
    private final List<AbstractNode> arguments;

    public FunctionCallNode(AbstractNode functionNode, List<AbstractNode> arguments, Token token) {
        super(token);
        this.functionNode = functionNode;
        this.arguments = arguments;
    }
}
