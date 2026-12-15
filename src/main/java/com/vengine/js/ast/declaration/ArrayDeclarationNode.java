package com.vengine.js.ast.declaration;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

import java.util.List;

@ToString
public class ArrayDeclarationNode extends AbstractNode {

    private final List<AbstractNode> data;

    public ArrayDeclarationNode(List<AbstractNode> data, Token token) {
        super(token);
        this.data = data;
        this.setChildren(data);
    }

}
