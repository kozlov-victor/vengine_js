package com.vengine.js.ast.declaration;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

import java.util.Map;

@ToString
public class ObjectDeclarationNode extends AbstractNode {

    private final Map<String,AbstractNode> fields;

    public ObjectDeclarationNode(Map<String,AbstractNode> fields, Token token) {
        super(token);
        this.fields = fields;
    }
}
