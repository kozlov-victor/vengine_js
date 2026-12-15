package com.vengine.js.ast.object.acceccors.by_literal_name;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class GetObjectFieldNode extends AbstractNode {

    private final AbstractNode targetNode;
    private final String fieldName;
    private final boolean optional;

    public GetObjectFieldNode(AbstractNode targetNode, String fieldName, boolean optional, Token token) {
        super(token);
        this.targetNode = targetNode;
        this.fieldName = fieldName;
        this.optional = optional;
        this.setChildren(targetNode);
    }

}
