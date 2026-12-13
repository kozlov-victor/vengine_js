package com.vengine.js.ast.declaration;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Token;
import lombok.AllArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@ToString
public class FunctionDeclarationNode extends AbstractNode {

    private final String functionName;
    private final List<String> formalArgumentDeclarations;
    private final List<AbstractNode> statements;

    public FunctionDeclarationNode(String functionName, List<String> formalArgumentDeclarations, List<AbstractNode> statements, Token token) {
        super(token);
        this.functionName = functionName;
        this.formalArgumentDeclarations = formalArgumentDeclarations;
        this.statements = statements;
    }

}
