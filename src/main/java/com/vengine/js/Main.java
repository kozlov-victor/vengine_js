package com.vengine.js;


import com.vengine.js.ast.generic.AbstractNode;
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
                arr = [1,2,3,[],4,5];
                arr.push(1);
                arr.push(2);
                arr.push(3);
                arr.push([]);
                arr.push(4);
                arr.push(5);
                arr.pop();
                arr.shift();
                arr.unshift(1);
                arr.unshift(2);
                arr.unshift(3);
                arr.unshift(4);
                arr.unshift(5);
                arr.splice(1, 2);
                arr.splice(1, 2, 1, 2, 3);
                """;

        var tokens = new Lexer(code).parseTokens();
        for (Token token : tokens) {
            System.out.println(token);
        }
        Parser parser = new Parser(tokens);
        var ast = parser.parse();
        for (AbstractNode abstractNode : ast) {
            System.out.println(abstractNode);
        }

    }
}