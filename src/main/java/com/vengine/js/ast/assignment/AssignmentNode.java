package com.vengine.js.ast.assignment;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class AssignmentNode extends AbstractNode {

    public final String varName;
    public final AbstractNode expression;

    public AssignmentNode(String varName, AbstractNode expression, Token token) {
        super(token);
        this.varName = varName;
        this.expression = expression;
        this.setChildren(expression);
    }
}
