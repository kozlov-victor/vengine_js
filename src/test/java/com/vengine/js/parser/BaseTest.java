package com.vengine.js.parser;


import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.lexer.Lexer;
import com.vengine.js.parser.util.ResourceUtils;
import org.junit.jupiter.api.Test;

public class BaseTest {

    @Test
    void baseSyntaxCheck() {
        var src = ResourceUtils.readText("base/base_syntax_check.js");
        var parser = new Parser(new Lexer(src).parseTokens());
        var program = parser.parse();
        for (AbstractNode abstractNode : program) {
            System.out.println(abstractNode);
        }
    }

}
