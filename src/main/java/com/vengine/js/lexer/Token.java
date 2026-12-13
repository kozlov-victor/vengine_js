package com.vengine.js.lexer;

import lombok.ToString;

@ToString
public class Token {
    public int lineNum;
    public int colNum;
    public int position;
    public TokenType type;
    public String value;
    public boolean endsWithNewLine;

    private Token(){}

    public static Token createEmpty() {
        var tok = new Token();
        tok.lineNum = tok.colNum = tok.position = 1;
        tok.type = TokenType.EOL;
        tok.value = "";
        return tok;
    }

    public static Token createFrom(int lineNum, int colNum, int pointer) {
        var tok = new Token();
        tok.lineNum = lineNum;
        tok.colNum = colNum;
        tok.position = pointer;
        tok.type = TokenType.EOL;
        return tok;
    }

}
