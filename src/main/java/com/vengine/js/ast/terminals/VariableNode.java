package com.vengine.js.ast.terminals;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class VariableNode extends AbstractNode {

    private final String varName;

    public VariableNode(String varName, Token token) {
        super(token);
        this.varName = varName;
    }

}
