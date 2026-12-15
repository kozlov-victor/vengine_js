package com.vengine.js.ast.object.acceccors.by_literal_name;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class SetObjectFieldNode extends AbstractNode {

    private final AbstractNode targetNode;
    private final String fieldName;
    private final AbstractNode valueNode;
    private final boolean optional;

    public SetObjectFieldNode(AbstractNode targetNode, String fieldName, AbstractNode valueNode,  boolean optional, Token token) {
        super(token);
        this.targetNode = targetNode;
        this.fieldName = fieldName;
        this.valueNode = valueNode;
        this.optional = optional;
        this.setChildren(targetNode, valueNode);
    }

}
