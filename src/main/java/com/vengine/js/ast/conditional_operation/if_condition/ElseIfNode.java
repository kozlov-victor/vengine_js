package com.vengine.js.ast.conditional_operation.if_condition;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.ast.generic.BlockNode;
import com.vengine.js.lexer.Token;
import lombok.Getter;
import lombok.ToString;

@ToString(callSuper = true)
public class ElseIfNode extends AbstractNode {

    @Getter private final AbstractNode ifCheck;
    @Getter private final BlockNode statement;

    public ElseIfNode(
        AbstractNode ifCheck,
        BlockNode statement,
        Token token
    ) {
        super(token);
        this.ifCheck = ifCheck;
        this.statement = statement;
        this.setChildren(ifCheck, statement);
    }
}
