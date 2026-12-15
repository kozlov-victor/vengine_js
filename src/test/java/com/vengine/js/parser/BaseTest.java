package com.vengine.js.parser;


import com.vengine.js.ast.conditional_operation.InNode;
import com.vengine.js.ast.declaration.VarDeclarationNode;
import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.ast.loop.ForInLoopNode;
import com.vengine.js.lexer.SyntaxErrorException;
import com.vengine.js.parser.util.ResourceUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BaseTest {

    @Test
    void baseSyntaxCheck() {
        var source = ResourceUtils.readText("base/base_syntax_check.js");
        var parser = new Parser(source);
        var program = parser.parse();
        for (AbstractNode abstractNode : program) {
            System.out.println(abstractNode);
        }
    }

    @Test
    void parseContinueAndBreakWithoutLoop() {
        assertThrows(
            SyntaxErrorException.class,
            () -> new Parser("for (var key in obj) {}; continue;").parse()
        );
        assertThrows(
            SyntaxErrorException.class,
            () -> new Parser("break").parse()
        );
    }


}
