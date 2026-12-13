package com.vengine.js;


import com.vengine.js.lexer.Lexer;
import com.vengine.js.lexer.Token;
import com.vengine.js.parser.Parser;

public class Main {
    public static void main(String[] args) {
        var code =
                """
                a = (1 + 2) * 2;
                b = a + 2;
                var c;
                var d = c + a + 1;
                var fn = function(a,b,c,d){
                    console.log(a + b + c + d);
                    return 1;
                };
                fn(1,2,3,4);
                var obj = {};
                obj.a = 1;
                obj.b = 2;
                var obj2 = {a:1, b:2};
                var obj3 = {a:1, b:2, c:{a:1, b:2}};
                var obj4 = {a:1, b:2, c:{a:1, b:2, c:{a:1, b:2}}};
                d = 1,2,3;
                (function(){
                    "closure";
                })("arg1", "arg2");
                arr = [];
                """;

        var tokens = new Lexer(code).parseTokens();
        for (Token token : tokens) {
            System.out.println(token);
        }
        Parser parser = new Parser(tokens);
        var ast = parser.parse();
        System.out.println(ast);

    }
}