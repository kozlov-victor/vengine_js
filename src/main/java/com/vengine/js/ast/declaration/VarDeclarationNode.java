package com.vengine.js.ast.declaration;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class VarDeclarationNode extends AbstractNode {

    public final String varName;
    public final AbstractNode expression; // nullish

    public VarDeclarationNode(String varName, AbstractNode expression, Token token) {
        super(token);
        this.varName = varName;
        this.expression = expression;
    }

}
