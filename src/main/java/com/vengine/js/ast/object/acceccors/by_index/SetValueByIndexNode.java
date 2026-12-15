package com.vengine.js.ast.object.acceccors.by_index;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class SetValueByIndexNode extends AbstractNode {

    private final AbstractNode targetNode;
    private final AbstractNode indexNode;
    private final AbstractNode valueNode;
    private final boolean optional;

    public SetValueByIndexNode(AbstractNode targetNode, AbstractNode indexNode, boolean optional, AbstractNode valueNode, Token token) {
        super(token);
        this.targetNode = targetNode;
        this.indexNode = indexNode;
        this.valueNode = valueNode;
        this.optional = optional;
        this.setChildren(targetNode, indexNode, valueNode);
    }
}
