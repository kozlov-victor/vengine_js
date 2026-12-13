package com.vengine.js.lexer;

import lombok.Getter;

@Getter
public class SyntaxErrorException extends RuntimeException {
    private final int lineNum;
    private final int colNum;

    public SyntaxErrorException(String message, int lineNum, int colNum) {
        super(message + " at line " + lineNum + ", column " + colNum);
        this.lineNum = lineNum;
        this.colNum = colNum;
    }

    public SyntaxErrorException(String message, Token token) {
        this(message, token.lineNum, token.colNum);
    }

}
