package com.vengine.js.ast.function;

import com.vengine.js.ast.declaration.FunctionDeclarationNode;
import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.SyntaxErrorException;
import com.vengine.js.lexer.Token;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
public class ReturnNode extends AbstractNode { // todo check if return is in function, if not throw error

    @Getter @Setter private AbstractNode expression;

    public ReturnNode(AbstractNode expression, Token token) {
        super(token);
        this.expression = expression;
    }

    private static void checkInFunction(AbstractNode current, Token token) {
        boolean inFunction = false;
        AbstractNode node = current;
        while (node!=null) {
            if (node instanceof FunctionDeclarationNode) {
                inFunction = true;
                break;
            }
            node = node.getParent();
        }
//        if (!inFunction) {
//            throw new SyntaxErrorException(
//                "inappropriate usage outside of a function",
//                token
//            );
//        }
    }
}
