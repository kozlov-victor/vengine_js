package com.vengine.js.ast.loop;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.SyntaxErrorException;
import com.vengine.js.lexer.Token;
import lombok.ToString;

@ToString
public class ContinueNode extends AbstractNode {

    public ContinueNode(Token token) {
        super(token);
    }

    @Override
    public void staticCheck(String source) {
        LoopChecker.checkInLoop(this, source, getToken());
    }
}
