package com.vengine.js.lexer;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Lexer {

    private final String source;
    private int lineNum = 1;
    private int colNum;
    private int pointer;

    public Lexer(String source) {
        this.source = source;
    }

    private boolean isEOF() {
        return pointer==source.length();
    }

    private boolean isOneOf(char ch, char ...chars) {
        for (char aChar : chars) {
            if (ch==aChar) return true;
        }
        return false;
    }

    private boolean isNewLine(char ch) {
        return isOneOf(ch,'\n','\r');
    }

    private boolean isWhiteSpace(char ch) {
        return isOneOf(ch,' ', '\t');
    }

    private boolean isDigit(char ch) {
        return Character.isDigit(ch);
    }

    private boolean isDot(char ch) {
        return ch=='.';
    }

    private boolean isLetter(char ch) {
        return Character.isLetter(ch);
    }

    private boolean isSingleQuote(char ch) {
        return ch=='\'';
    }

    private boolean isDoubleQuote(char ch) {
        return ch=='"';
    }

    private boolean isQuote(char ch) {
        return isSingleQuote(ch) || isDoubleQuote(ch);
    }

    private boolean isValidFirstSymbolForIdentifier(char ch) {
        return isLetter(ch) || isOneOf(ch,'$','_');
    }

    private boolean isValidNonFirstSymbolForIdentifier(char ch) {
        return isDigit(ch) || isValidFirstSymbolForIdentifier(ch);
    }

    private void assertNotEOF() {
        if (isEOF()) throw new SyntaxErrorException("unexpected end of source", source, lineNum, colNum);
    }

    private char getNextChar() {
        var ch = source.charAt(pointer);
        pointer++;
        colNum++;
        if (isNewLine(ch)) {
            if (ch!='\r') lineNum++;
            colNum = 0;
        }
        return ch;
    }

    private char lookAhead() {
        assertNotEOF();
        return source.charAt(pointer);
    }

    private String getNextNumericLiteral(char firstSymbol) {
        var result = String.valueOf(firstSymbol);
        var hasPoint = isDot(firstSymbol);
        while (!isEOF()) {
            var nextChar = lookAhead();
            if (isDigit(nextChar)) result += getNextChar();
            else if (isDot(nextChar)) {
                if (hasPoint) {
                    throw new SyntaxErrorException("wrong numeric literal: " + nextChar, source, lineNum, colNum);
                }
                hasPoint = true;
                result += getNextChar();
            }
            else break;
        }
        if (result.startsWith(".")) result="0"+result;
        else if (result.endsWith(".")) result+="0";
        if (!isEOF()) {
            var nextChar = lookAhead();
            if (hasPoint && isOneOf(nextChar,'D','d','F','f','b','N','n')) {
                result+=String.valueOf(getNextChar()).toUpperCase(Locale.ROOT);
            }
            else if (!hasPoint && isOneOf(nextChar,'L','l','I','i','D','d','F','f','N','n')) {
                result+=String.valueOf(getNextChar()).toUpperCase(Locale.ROOT);
            }
        }
        return result;
    }

    private String getNextIdentifierLiteral(char firstSymbol) {
        var result = String.valueOf(firstSymbol);
        while (!isEOF()) {
            var nextChar = lookAhead();
            if (isValidNonFirstSymbolForIdentifier(nextChar)) {
                result += getNextChar();
            }
            else break;
        }
        return result;
    }

    private String getNextStringLiteral(char firstSymbol) {
        var result = new StringBuilder();
        while (true) {
            if (isEOF()) {
                throw new SyntaxErrorException("unexpected end of string", source, lineNum, colNum);
            }
            var nextChar = getNextChar();
            if (nextChar==firstSymbol) {
                break;
            }
            result.append(nextChar);
        }
        return EscapeUtil.unescapeJava(result.toString());
    }

    private void skipSingleLineComment() {
        while (true) {
            if (isEOF() || isNewLine(getNextChar())) break;
        }
    }

    private void skipMultiLineComment() {
        getNextChar(); // consume the opening '*'; the '/' was already consumed
        while (!isEOF()) {
            if (getNextChar() == TokenType.MULTIPLICATION.character
                    && !isEOF()
                    && lookAhead() == TokenType.DIVISION.character) {
                getNextChar();
                return;
            }
        }
        throw new SyntaxErrorException("unexpected end of multi-line comment", source, lineNum, colNum);
    }

    private Character getNextSignificantChar() {
        while (true) {
            if (isEOF()) return null;
            var ch = getNextChar();
            if (isWhiteSpace(ch)) continue;
            if (isNewLine(ch)) continue;
            if (ch==TokenType.DIVISION.character && !isEOF() && lookAhead()==TokenType.DIVISION.character) {
                skipSingleLineComment();
                continue;
            }
            if (ch==TokenType.DIVISION.character && !isEOF() && lookAhead()==TokenType.MULTIPLICATION.character) {
                skipMultiLineComment();
                continue;
            }
            return ch;
        }
    }

    private Token getNextToken() {
        var ch = getNextSignificantChar();
        if (ch==null) return null;
        var tok = Token.createFrom(lineNum, colNum, pointer);
        if (ch.equals(TokenType.DIVISION.character)) {
            if (!isEOF() && lookAhead()==TokenType.EQUALITY.character) {
                getNextChar();
                tok.type = TokenType.DIVISION_ASSIGNMENT;
            }
            else {
                tok.type = TokenType.DIVISION;
            }
        }
        else if (ch.equals(TokenType.ADDITION.character)) {
            if (!isEOF() && lookAhead()==TokenType.ADDITION.character) {
                getNextChar();
                tok.type = TokenType.INCREMENT;
            }
            else if (!isEOF() && lookAhead()== TokenType.EQUALITY.character) {
                getNextChar();
                tok.type = TokenType.ADDITION_ASSIGNMENT;
            }
            else {
                tok.type = TokenType.ADDITION;
            }
        }
        else if (ch.equals(TokenType.SUBTRACTION.character)) {
            if (!isEOF() && lookAhead()==TokenType.SUBTRACTION.character) {
                getNextChar();
                tok.type = TokenType.DECREMENT;
            }
            else if (!isEOF() && lookAhead()==TokenType.EQUALITY.character) {
                getNextChar();
                tok.type = TokenType.SUBTRACTION_ASSIGNMENT;
            }
            else {
                tok.type = TokenType.SUBTRACTION;
            }
        }
        else if (ch.equals(TokenType.MULTIPLICATION.character)) {
            if (!isEOF() && lookAhead()==TokenType.EQUALITY.character) {
                getNextChar();
                tok.type = TokenType.MULTIPLICATION_ASSIGNMENT;
            }
            else {
                tok.type = TokenType.MULTIPLICATION;
            }
        }
        else if (ch.equals(TokenType.MODULUS.character)) {
            if (!isEOF() && lookAhead()==TokenType.EQUALITY.character) {
                getNextChar();
                tok.type = TokenType.MODULUS_ASSIGNMENT;
            }
            else {
                tok.type = TokenType.MODULUS;
            }
        }
        else if (ch.equals(TokenType.L_PAREN.character)) {
            tok.type = TokenType.L_PAREN;
        }
        else if (ch.equals(TokenType.SEMI.character)) {
            tok.type = TokenType.SEMI;
        }
        else if (ch.equals(TokenType.COLON.character)) {
            tok.type = TokenType.COLON;
        }
        else if (ch.equals(TokenType.NOT.character)) {
            if (!isEOF() && lookAhead()==TokenType.EQUALITY.character) {
                getNextChar();
                tok.type = TokenType.NOT_EQUALITY;
            } else {
                tok.type = TokenType.NOT;
            }
        }
        else if (ch.equals(TokenType.QUESTION.character)) {
            if (!isEOF() && lookAhead()== TokenType.DOT.character) {
                getNextChar();
                tok.type = TokenType.QUESTION_DOT;
            } else {
                tok.type = TokenType.QUESTION;
            }
        }
        else if (ch.equals(TokenType.COMMA.character)) {
            tok.type = TokenType.COMMA;
        }
        else if (ch.equals(TokenType.R_PAREN.character)) {
            tok.type = TokenType.R_PAREN;
        }
        else if (ch.equals(TokenType.ASSIGNMENT.character)) {
            if (!isEOF() && lookAhead()== TokenType.ASSIGNMENT.character) {
                getNextChar();
                tok.type = TokenType.EQUALITY;
            } else {
                tok.type = TokenType.ASSIGNMENT;
            }
        }
        else if (ch.equals(TokenType.LT.character)) {
            if (!isEOF() && lookAhead()== TokenType.ASSIGNMENT.character) {
                getNextChar();
                tok.type = TokenType.LTE;
            } else {
                tok.type = TokenType.LT;
            }
        }
        else if (ch.equals(TokenType.GT.character)) {
            if (!isEOF() && lookAhead()== TokenType.ASSIGNMENT.character) {
                getNextChar();
                tok.type = TokenType.GTE;
            } else {
                tok.type = TokenType.GT;
            }
        }
        else if (ch.equals(TokenType.DOT.character)) {
            if (isDigit(lookAhead())) {
                var numericLiteral = getNextNumericLiteral(ch);
                tok.type = TokenType.NUMERIC_LITERAL;
                tok.value = numericLiteral;
            } else {
                tok.type = TokenType.DOT;
            }
        }
        else if (ch.equals(TokenType.L_CURLY.character)) {
            tok.type = TokenType.L_CURLY;
        }
        else if (ch.equals(TokenType.R_CURLY.character)) {
            tok.type = TokenType.R_CURLY;
        }
        else if (ch.equals(TokenType.L_BRACKET.character)) {
            tok.type = TokenType.L_BRACKET;
        }
        else if (ch.equals(TokenType.R_BRACKET.character)) {
            tok.type = TokenType.R_BRACKET;
        }
        else if (
            ch.equals(TokenType.OR.character)
        ) {
            if (!isEOF() && lookAhead()==TokenType.OR.character) {
                getNextChar();
                if (!isEOF() && lookAhead()==TokenType.EQUALITY.character) {
                    getNextChar();
                    tok.type = TokenType.DOUBLE_OR_ASSIGNMENT;
                }
                else {
                    tok.type = TokenType.DOUBLE_OR;
                }
            }
            else {
                tok.type = TokenType.OR;
            }
        }
        else if (
                ch.equals(TokenType.AND.character)
        ) {
            if (!isEOF() && lookAhead()==TokenType.AND.character) {
                getNextChar();
                if (!isEOF() && lookAhead()==TokenType.EQUALITY.character) {
                    getNextChar();
                    tok.type = TokenType.DOUBLE_AND_ASSIGNMENT;
                }
                else {
                    tok.type = TokenType.DOUBLE_AND;
                }
            }
            else {
                tok.type = TokenType.AND;
            }
        }
        else if (isDigit(ch)) {
            var numericLiteral = getNextNumericLiteral(ch);
            tok.type = TokenType.NUMERIC_LITERAL;
            tok.value = numericLiteral;
        }
        else if (isValidFirstSymbolForIdentifier(ch)) {
            var identifierLiteral = getNextIdentifierLiteral(ch);
            if (KeyWords.isKeyword(identifierLiteral)) {
                tok.type = KeyWords.getKeywordTypeByValue(identifierLiteral);
            }
            else {
                var possibleLiteral = KeyWords.getLiteralByValue(identifierLiteral);
                if (possibleLiteral!=null) {
                    tok.type = possibleLiteral;
                }
                else {
                    tok.value = identifierLiteral;
                    tok.type = TokenType.IDENTIFIER;
                }
            }
        }
        else if (isQuote(ch)) {
            var stringLiteral = getNextStringLiteral(ch);
            tok.type = TokenType.STRING_LITERAL;
            tok.value = stringLiteral;
        }
        else {
            throw new SyntaxErrorException("unexpected symbol: <" + ch + ">", source, lineNum, colNum);
        }
        if (tok.value==null) tok.value = tok.type.val;
        if (tok.value==null) tok.value = String.valueOf(tok.type.character);

        if (!isEOF() && lookAhead()=='\n') {
            tok.endsWithNewLine = true;
        }
        return tok;
    }

    public List<Token> parseTokens() {
        List<Token> result = new ArrayList<>();
        while (true) {
            var tok = getNextToken();
            if (tok==null) break;
            result.add(tok);
        }
        var eol = Token.createFrom(lineNum, colNum, pointer);
        eol.type = TokenType.EOL;
        result.add(eol);
        return result;
    }


}
