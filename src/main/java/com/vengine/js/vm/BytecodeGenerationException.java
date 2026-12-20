package com.vengine.js.vm;

import com.vengine.js.lexer.Token;

public class BytecodeGenerationException extends RuntimeException {

    private final Token token;

    public BytecodeGenerationException(String message, Token token) {
        super(message);
        this.token = token;
    }

    public Token getToken() {
        return token;
    }
}
