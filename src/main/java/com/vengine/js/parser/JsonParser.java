package com.vengine.js.parser;


import com.vengine.js.ast.declaration.ArrayDeclarationNode;
import com.vengine.js.ast.declaration.ObjectDeclarationNode;
import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.ast.terminals.BooleanLiteralNode;
import com.vengine.js.ast.terminals.NumericLiteralNode;
import com.vengine.js.ast.terminals.StringLiteralNode;
import com.vengine.js.ast.terminals.UndefinedLiteralNode;
import com.vengine.js.lexer.SyntaxErrorException;
import com.vengine.js.lexer.Token;
import com.vengine.js.lexer.TokenType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class JsonParser extends ParserBase {

    public JsonParser(String source) {
        super(source);
    }

    public AbstractNode parse() {
        if (currentToken.type== TokenType.L_BRACKET) return array_statement();
        else if (currentToken.type==TokenType.L_CURLY) return object_statement();
        else if (currentToken.type==TokenType.STRING_LITERAL) return string_literal();
        else if (currentToken.type==TokenType.NUMERIC_LITERAL) return numeric_literal();
        else if (currentToken.type==TokenType.TRUE_LITERAL) return boolean_literal();
        else if (currentToken.type==TokenType.FALSE_LITERAL) return boolean_literal();
        else if (currentToken.type==TokenType.NULL_LITERAL) return null_literal();
        else {
            throw new SyntaxErrorException(
                "unexpected token: " + currentToken.type,
                source,
                currentToken.lineNum,
                currentToken.colNum
            );
        }
    }

    private ArrayDeclarationNode array_statement() {
        var token = currentToken;
        eat(TokenType.L_BRACKET);
        var dataList = new ArrayList<AbstractNode>();
        if (currentToken.type!=TokenType.R_BRACKET) dataList.add(parse());
        while (currentToken.type==TokenType.COMMA) {
            eat(TokenType.COMMA);
            dataList.add(parse());
        }
        eat(TokenType.R_BRACKET);
        return new ArrayDeclarationNode(dataList, token);
    }

    private ObjectDeclarationNode object_statement() {
        var token = currentToken;
        eat(TokenType.L_CURLY);
        var dataMap = new HashMap<String,AbstractNode>();
        if (currentToken.type==TokenType.STRING_LITERAL) {
            var name = string_literal().getToken().value;
            eat(TokenType.COLON);
            dataMap.put(name, parse());
        } // or may be empty table
        while (currentToken.type==TokenType.COMMA) {
            eat(TokenType.COMMA);
            if (this.currentToken.type!=TokenType.STRING_LITERAL) break; // allow trailing comma
            var name = string_literal().getToken().value;
            eat(TokenType.COLON);
            dataMap.put(name, parse());
        }
        eat(TokenType.R_CURLY);
        return new ObjectDeclarationNode(dataMap, token);
    }

    private StringLiteralNode string_literal() {
        var token = currentToken;
        eat(TokenType.STRING_LITERAL);
        return new StringLiteralNode(token);
    }

    private NumericLiteralNode numeric_literal() {
        var token = currentToken;
        eat(TokenType.NUMERIC_LITERAL);
        return new NumericLiteralNode(token);
    }

    private BooleanLiteralNode boolean_literal() {
        var token = currentToken;
        eat(token.type);
        return new BooleanLiteralNode(token);
    }

    private UndefinedLiteralNode null_literal() {
        var token = currentToken;
        eat(token.type);
        return new UndefinedLiteralNode(token);
    }

}
