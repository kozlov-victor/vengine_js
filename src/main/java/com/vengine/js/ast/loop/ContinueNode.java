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

    private static void checkInLoop(AbstractNode current, Token token) {
        boolean inLoop = false;
        AbstractNode node = current;
        while (node!=null) {
            if (node instanceof ForLoopNode || node instanceof WhileLoopNode) {
                inLoop = true;
                break;
            }
            node = node.getParent();
        }
//        if (!inLoop) {
//            throw new SyntaxErrorException(
//                "inappropriate usage outside of a loop",
//                token
//            );
//        }
    }
}
