package com.vengine.js.lexer;

public enum TokenType {

    ADDITION('+'),
    ADDITION_ASSIGNMENT('+',"+=",false),
    SUBTRACTION('-'),
    SUBTRACTION_ASSIGNMENT('-',"-=", false),
    MULTIPLICATION('*'),
    MULTIPLICATION_ASSIGNMENT('*',"*=", false),
    DIVISION('/'),
    DIVISION_ASSIGNMENT('/',"/=",false),
    OR('|',"|=", false),
    OR_ASSIGNMENT('|',"|=", false),
    DOUBLE_OR('|',"||=", false),
    DOUBLE_OR_ASSIGNMENT('|',"||=", false),
    AND('&'),
    DOUBLE_AND('&',"&&", false),
    AND_ASSIGNMENT('&',"&=",false),
    DOUBLE_AND_ASSIGNMENT('&',"&&=",false),
    MODULUS('%'),
    MODULUS_ASSIGNMENT('%',"%=",false),
    L_PAREN('('),
    R_PAREN(')'),
    L_CURLY('{'),
    R_CURLY('}'),
    L_BRACKET('['),
    R_BRACKET(']'),
    INCREMENT(null, "++", false),
    DECREMENT(null, "--", false),
    NOT('!'),
    NOT_EQUALITY('!',"!=",false),
    COMMA(','),
    NUMERIC_LITERAL(null),
    STRING_LITERAL(null),
    IDENTIFIER(null),
    ASSIGNMENT('=',"=",false),
    DOT('.'),
    QUESTION('?'),
    QUESTION_DOT('?',"?.", false),
    EQUALITY('=',"==",false),
    SEMI(';'),
    COLON(':'),
    LT('<'),
    LTE('<',"<=",false),
    GT('>'),
    GTE('>',">=",false),
    NEW_LINE('\n'),
    EOL(null),

    FUNCTION_KEY_WORD(null,"function",true),
    IF_KEY_WORD(null,"if",true),
    ELSE_KEY_WORD(null,"else",true),
    WHILE_KEY_WORD(null,"while",true),
    FOR_KEY_WORD(null,"for",true),
    BREAK_KEY_WORD(null,"break",true),
    CONTINUE_KEY_WORD(null,"continue",true),
    RETURN_KEY_WORD(null,"return",true),
    IN_KEY_WORD(null,"in",true),
    INSTANCEOF_KEY_WORD(null,"instanceof",true),
    VOID_KEY_WORD(null,"void",true),
    NEW_KEY_WORD(null,"new",true),
    VAR_KEY_WORD(null,"var",true),
    NULL_KEY_WORD(null,"null",true),
    TRUE_LITERAL(null,"true", true),
    FALSE_LITERAL(null,"false", true),
    NULL_LITERAL(null,"null", true),
    UNDEFINED_LITERAL(null,"undefined", true),
    ;


    public final Character character;
    public final String val;
    public final boolean keyword;

    TokenType(Character character) {
        this(character, null, false);
    }

    TokenType(Character character, String val, boolean keyword) {
        this.character = character;
        this.val = val;
        this.keyword = keyword;
    }

}
