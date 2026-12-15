package com.vengine.js.ast.object.acceccors.by_index;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class GetValueByIndexNode extends AbstractNode {

    private final AbstractNode targetNode;
    private final AbstractNode indexNode;
    private final boolean optional;

    public GetValueByIndexNode(AbstractNode targetNode, AbstractNode indexNode, boolean optional, Token token) {
        super(token);
        this.targetNode = targetNode;
        this.indexNode = indexNode;
        this.optional = optional;
        this.setChildren(targetNode, indexNode);
    }
}
