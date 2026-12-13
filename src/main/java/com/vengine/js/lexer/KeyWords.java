package com.vengine.js.lexer;

import java.util.Arrays;
import java.util.List;

public class KeyWords {

    private final static List<TokenType> keywordTypes =
        Arrays.stream(TokenType.values()).filter(it->it.keyword).toList();
    private final static List<String> keywords =
        keywordTypes.stream().map(it->it.val).toList();

    public static boolean isKeyword(String val) {
        return keywords.contains(val);
    }

    public static TokenType getKeywordTypeByValue(String val) {
        for (int i = 0; i < keywords.size(); i++) {
            var word = keywords.get(i);
            if (word.equals(val)) return keywordTypes.get(i);
        }
        throw new RuntimeException("no such keyword: " + val);
    }

    public static TokenType getLiteralByValue(String val) {
        if (val.equals(TokenType.TRUE_LITERAL.val)) return TokenType.TRUE_LITERAL;
        else if (val.equals(TokenType.FALSE_LITERAL.val)) return TokenType.FALSE_LITERAL;
        else if (val.equals(TokenType.NULL_LITERAL.val)) return TokenType.NULL_LITERAL;
        else if (val.equals(TokenType.UNDEFINED_LITERAL.val)) return TokenType.UNDEFINED_LITERAL;
        else return null;
    }

}
