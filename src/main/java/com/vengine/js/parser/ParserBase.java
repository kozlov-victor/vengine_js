package com.vengine.js.parser;

import com.vengine.js.lexer.Lexer;
import com.vengine.js.lexer.SyntaxErrorException;
import com.vengine.js.lexer.Token;
import com.vengine.js.lexer.TokenType;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public abstract class ParserBase {

    protected final String source;
    protected final List<Token> tokens;
    protected int pointer = 0;
    protected Token prevousToken;
    protected Token currentToken;

    public ParserBase(String source) {
        this.source = source;
        this.tokens = new Lexer(source).parseTokens();
        getNextToken();
    }

    protected void getNextToken() {
        prevousToken = currentToken;
        currentToken = tokens.get(pointer);
        pointer++;
    }

    protected Token lookAhead() {
        int p = pointer;
        if (p>tokens.size()-1) {
            return null;
        }
        return tokens.get(p);
    }

    protected void eat(TokenType type) {
        if (!eatIfOfType(type)) {
            throw new SyntaxErrorException(
                    "unexpected token, expected '" + type.name() +"', but '" + currentToken.type + "' found",
                    source, currentToken
            );
        }
    }

    protected void eat(TokenType ...types) {
        for (var tokenType : types) {
            if (eatIfOfType(tokenType)) return;
        }
        throw new SyntaxErrorException(
                "unexpected token, expected one of: " +
                        Arrays.stream(types).map(TokenType::name).collect(Collectors.joining(","))+
                        ", but occurred " + currentToken.type.name(),
                source, currentToken
        );
    }

    protected boolean eatIfOfType(TokenType type) {
        if (currentToken.type != type) {
            return false;
        } else {
            getNextToken();
            return true;
        }
    }

}
