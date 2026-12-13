package com.vengine.js.parser;

import com.vengine.js.ast.binary_operation.CommaNode;
import com.vengine.js.lexer.Lexer;
import com.vengine.js.lexer.TokenType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParserCommaOperatorTest {

    @Test
    void parsesCommaOperatorAfterAssignment() {
        var statements = new Parser(new Lexer("a = 1,2,3;").parseTokens()).parse();

        assertEquals(1, statements.size());
        var expression = assertInstanceOf(CommaNode.class, statements.get(0));
        assertEquals(TokenType.COMMA, expression.getToken().type);
        assertTrue(expression.toString().contains("left=CommaNode("));
        assertTrue(expression.toString().contains("left=AssignmentNode("));
    }
}
