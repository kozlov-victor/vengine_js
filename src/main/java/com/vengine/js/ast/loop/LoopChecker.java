package com.vengine.js.ast.loop;

import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.SyntaxErrorException;
import com.vengine.js.lexer.Token;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class LoopChecker {

    public static void checkInLoop(AbstractNode current, String source, Token token) {
        boolean inLoop = false;
        AbstractNode node = current.getParent();
        while (node!=null) {
            if (node instanceof ForLoopNode || node instanceof WhileLoopNode || node instanceof ForInLoopNode) {
                inLoop = true;
                break;
            }
            node = node.getParent();
        }
        if (!inLoop) {
            throw new SyntaxErrorException(
                "inappropriate usage outside of a loop",
                source, token
            );
        }
    }

}
