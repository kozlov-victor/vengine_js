package com.vengine.js.parser;

import com.vengine.js.ast.Visitor;
import com.vengine.js.ast.assignment.AssignmentNode;
import com.vengine.js.ast.binary_operation.*;
import com.vengine.js.ast.conditional_operation.*;
import com.vengine.js.ast.conditional_operation.if_condition.ElseIfNode;
import com.vengine.js.ast.conditional_operation.if_condition.IfNode;
import com.vengine.js.ast.declaration.ArrayDeclarationNode;
import com.vengine.js.ast.declaration.FunctionDeclarationNode;
import com.vengine.js.ast.declaration.ObjectDeclarationNode;
import com.vengine.js.ast.declaration.VarDeclarationNode;
import com.vengine.js.ast.declaration.VarDeclarationListNode;
import com.vengine.js.ast.function.FunctionCallNode;
import com.vengine.js.ast.function.ReturnNode;
import com.vengine.js.ast.generic.AbstractNode;
import com.vengine.js.ast.generic.BlockNode;
import com.vengine.js.ast.generic.EmptyNode;
import com.vengine.js.ast.loop.BreakNode;
import com.vengine.js.ast.loop.ContinueNode;
import com.vengine.js.ast.loop.ForInLoopNode;
import com.vengine.js.ast.loop.ForLoopNode;
import com.vengine.js.ast.loop.WhileLoopNode;
import com.vengine.js.ast.object.InstanceCreationNode;
import com.vengine.js.ast.object.ObjectMethodCallNode;
import com.vengine.js.ast.object.acceccors.by_index.GetValueByIndexNode;
import com.vengine.js.ast.object.acceccors.by_index.SetValueByIndexNode;
import com.vengine.js.ast.object.acceccors.by_literal_name.GetObjectFieldNode;
import com.vengine.js.ast.object.acceccors.by_literal_name.SetObjectFieldNode;
import com.vengine.js.ast.terminals.*;
import com.vengine.js.ast.ternary_operation.TernaryOperationNode;
import com.vengine.js.ast.unary_operation.postfix.PostfixDecrementNode;
import com.vengine.js.ast.unary_operation.postfix.PostfixIncrementNode;
import com.vengine.js.ast.unary_operation.prefix.*;
import com.vengine.js.lexer.SyntaxErrorException;
import com.vengine.js.lexer.TokenType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

// https://dev.to/j0nimost/making-a-math-interpreter-parser-52j8
// https://github.com/rspivak/lsbasi/blob/master/part8/python/spi.py

public class Parser extends ParserBase {

    private final List<TokenType> shortHandAssignmentTokens = Arrays.asList(
            TokenType.ADDITION_ASSIGNMENT,
            TokenType.SUBTRACTION_ASSIGNMENT,
            TokenType.MULTIPLICATION_ASSIGNMENT,
            TokenType.DIVISION_ASSIGNMENT,
            TokenType.MODULUS_ASSIGNMENT
    );

    public Parser(String source) {
        super(source);
    }

    private List<AbstractNode> statement_list() {
        List<AbstractNode> result = new ArrayList<>();
        if (currentToken.type==TokenType.L_CURLY) {
            result.add(block());
        }
        else {
            result.add(statement());
        }

        while ((prevousToken!=null && prevousToken.endsWithNewLine) || eatIfOfType(TokenType.SEMI)) {
            if (currentToken.type==TokenType.EOL || currentToken.type==TokenType.R_CURLY) {
                break;
            }
            if (currentToken.type==TokenType.L_CURLY) {
                result.add(block());
            }
            else {
                result.add(statement());
            }
        }
        return result;
    }

    private FunctionCallNode function_call_statement(AbstractNode fun) {
        var token = currentToken;
        eat(TokenType.L_PAREN);
        List<AbstractNode> arguments = new ArrayList<>();
        if (currentToken.type != TokenType.R_PAREN) {
            arguments.add(assignment_expression());
            while (currentToken.type==TokenType.COMMA) {
                eat(TokenType.COMMA);
                arguments.add(assignment_expression());
            }
        }
        eat(TokenType.R_PAREN);
        return new FunctionCallNode(fun,arguments,token);
    }

    private AssignmentNode assignment_statement() {
        var left = identifier();
        var token = currentToken;

        if (token.type==TokenType.ASSIGNMENT) {
            eat(TokenType.ASSIGNMENT);
            return new AssignmentNode(left,assignment_expression(),token);
        }

        if (!shortHandAssignmentTokens.contains(token.type)) {
            throw new SyntaxErrorException(
                "unexpected token, expected assignment operator, but '" + token.type + "' found",
                source, token
            );
        }
        eat(token.type);

        var variableNode = new VariableNode(left,token);
        AbstractNode right = statement();
        AbstractNode operationNode =
            switch (token.type) {
                case ADDITION_ASSIGNMENT-> new AdditionNode(variableNode,right,currentToken);
                case SUBTRACTION_ASSIGNMENT-> new SubtractionNode(variableNode,right,currentToken);
                case MULTIPLICATION_ASSIGNMENT-> new MultiplicationNode(variableNode,right,currentToken);
                case DIVISION_ASSIGNMENT-> new DivisionNode(variableNode,right,currentToken);
                case AND_ASSIGNMENT-> new AndNode(variableNode,right,currentToken);
                case OR_ASSIGNMENT-> new OrNode(variableNode,right,currentToken);
                case MODULUS_ASSIGNMENT-> new ModulusNode(variableNode,right,currentToken);
                case NOT_EQUALITY-> new NotNode(right,currentToken);
                default->
                    throw new SyntaxErrorException(
                        "internal parser error, unexpected assignment token: " + token.type, source, token
                    );
            };
        return new AssignmentNode(left,operationNode, token);
    }

    private String identifier() {
        var token = currentToken;
        eat(TokenType.IDENTIFIER);
        return token.value;
    }

    private AbstractNode statement() {
        var token = currentToken;
        if (token.type==TokenType.IF_KEY_WORD) {
            return conditional_expr();
        }
        else if (token.type==TokenType.CONTINUE_KEY_WORD) {
            eat(TokenType.CONTINUE_KEY_WORD);
            return new ContinueNode(token);
        }
        else if (token.type==TokenType.BREAK_KEY_WORD) {
            eat(TokenType.BREAK_KEY_WORD);
            return new BreakNode(token);
        }
        else if (token.type==TokenType.RETURN_KEY_WORD) {
            return return_statement();
        }
        else if (token.type==TokenType.WHILE_KEY_WORD) {
            return while_loop();
        }
        else if (token.type==TokenType.FOR_KEY_WORD) {
            return for_loop();
        }
        else if (token.type==TokenType.VAR_KEY_WORD) {
            return var_declaration();
        }
        else return expr();
    }

    private AbstractNode factor() {
        var token = currentToken;
        AbstractNode result;
        // prefix operations
        if (token.type == TokenType.ADDITION) {
            eat(TokenType.ADDITION);
            result = new UnaryPlusNode(factor(),token);
        }
        else if (token.type == TokenType.SUBTRACTION) {
            eat(TokenType.SUBTRACTION);
            result = new UnaryMinusNode(factor(),token);
        }
        else if (token.type == TokenType.NOT) {
            eat(token.type);
            result = new NotNode(factor(),token);
        }
        else if (token.type == TokenType.VOID_KEY_WORD) {
            eat(TokenType.VOID_KEY_WORD);
            result = new VoidNode(factor(),token);
        }
        else if (token.type == TokenType.INCREMENT) {
            eat(TokenType.INCREMENT);
            var tok = currentToken;
            var variableNode = new VariableNode(identifier(), tok);
            result = new PrefixIncrementNode(variableNode,token);
        }
        else if (token.type == TokenType.DECREMENT) {
            eat(TokenType.DECREMENT);
            var tok = currentToken;
            var variableNode = new VariableNode(identifier(), tok);
            result = new PrefixDecrementNode(variableNode ,token);
        }
        // leafs
        else if (token.type == TokenType.NUMERIC_LITERAL) {
            eat(TokenType.NUMERIC_LITERAL);
            result = new NumericLiteralNode(token);
        }
        else if (token.type == TokenType.UNDEFINED_LITERAL) {
            eat(TokenType.UNDEFINED_LITERAL);
            result = new UndefinedLiteralNode(token);
        }
        else if (token.type == TokenType.NULL_KEY_WORD) {
            eat(TokenType.NULL_KEY_WORD);
            result = new NullLiteralNode(token);
        }
        else if (token.type==TokenType.FUNCTION_KEY_WORD) {
            result = function_declaration();
        }
        else if (token.type==TokenType.L_BRACKET) {
            result = array_declaration();
        }
        else if (token.type==TokenType.L_CURLY) {
            result = object_declaration();
        }
        else if (token.type==TokenType.NEW_KEY_WORD) {
            result = instance_creation();
        }
        else if (token.type == TokenType.STRING_LITERAL) {
            eat(TokenType.STRING_LITERAL);
            result = new StringLiteralNode(token);
        }
        else if (token.type == TokenType.TRUE_LITERAL || token.type == TokenType.FALSE_LITERAL) {
            eat(token.type);
            result = new BooleanLiteralNode(token);
        }
        else if (token.type == TokenType.IDENTIFIER) {
            var nextToken = lookAhead();
            if (nextToken!=null && (nextToken.type==TokenType.ASSIGNMENT || shortHandAssignmentTokens.contains(nextToken.type))) {
                result = assignment_statement();
            }
            else {
                eat(TokenType.IDENTIFIER);
                result = new VariableNode(token.value, token);
            }
        }
        else if (token.type == TokenType.L_PAREN) {
            eat(TokenType.L_PAREN);
            var node = expr();
            eat(TokenType.R_PAREN);
            result = node;
        }
        else {
            throw new SyntaxErrorException(
                "unexpected token, expected expression, but '" + token.type + "' found",
                source, token
            );
        }
        return postfix_operator(result);
    }

    private AbstractNode postfix_operator(AbstractNode node) {

        if (node instanceof VariableNode variableNode) {
            if (currentToken.type==TokenType.INCREMENT) {
                eat(TokenType.INCREMENT);
                return new PostfixIncrementNode(variableNode, currentToken);
            }
            else if (currentToken.type==TokenType.DECREMENT) {
                eat(TokenType.DECREMENT);
                return new PostfixDecrementNode(variableNode, currentToken);
            }
        }

        // chained postfix operations
        while (
                currentToken.type==TokenType.L_PAREN ||
                currentToken.type==TokenType.L_BRACKET || currentToken.type==TokenType.DOT ||
                currentToken.type==TokenType.QUESTION_DOT
        ) {
            // fn call
            if (currentToken.type==TokenType.L_PAREN) {
                node = function_call_statement(node);
            }
            // array index access
            else if (currentToken.type==TokenType.L_BRACKET) {
                var tok = currentToken;
                eat(TokenType.L_BRACKET);
                var arrayIndexExpression = expr();
                eat(TokenType.R_BRACKET);
                if (currentToken.type==TokenType.ASSIGNMENT) {
                    eat(TokenType.ASSIGNMENT);
                    node = new SetValueByIndexNode(node,arrayIndexExpression,false,assignment_expression(),tok);
                    break;
                } else {
                    node = new GetValueByIndexNode(node,arrayIndexExpression,false,tok);
                }
            }
            // dot or ?dot access to method or property or index
            else {
                var isOptional = currentToken.type == TokenType.QUESTION_DOT;
                eat(TokenType.DOT,TokenType.QUESTION_DOT);
                var tok = currentToken;
                if (currentToken.type==TokenType.L_BRACKET) { // its ?.[index] access
                    eat(TokenType.L_BRACKET);
                    var arrayIndexExpression = expr();
                    eat(TokenType.R_BRACKET);
                    if (currentToken.type==TokenType.ASSIGNMENT) {
                        eat(TokenType.ASSIGNMENT);
                        node = new SetValueByIndexNode(node,arrayIndexExpression,true,assignment_expression(),tok);
                        break;
                    } else {
                        node = new GetValueByIndexNode(node,arrayIndexExpression,true,tok);
                    }
                }
                else { // its method or property
                    var memberName = identifier();
                    var hasLeftParen = eatIfOfType(TokenType.L_PAREN);
                    if (!hasLeftParen) { // property access
                        if (currentToken.type==TokenType.ASSIGNMENT) {
                            eat(TokenType.ASSIGNMENT);
                            node = new SetObjectFieldNode(node, memberName, assignment_expression(), isOptional, tok);
                            break;
                        } else {
                            node = new GetObjectFieldNode(node, memberName, isOptional, tok);
                        }
                    } else { // method call
                        var arguments = new ArrayList<AbstractNode>();
                        if (currentToken.type!=TokenType.R_PAREN) {
                            arguments.add(assignment_expression());
                            while (currentToken.type==TokenType.COMMA) {
                                eat(TokenType.COMMA);
                                arguments.add(assignment_expression());
                            }
                        }
                        eat(TokenType.R_PAREN);
                        node = new ObjectMethodCallNode(node, memberName, arguments, isOptional, tok);
                    }
                }
            }
        }
        return node;
    }

    private AbstractNode term() {
        var node = factor();

        while (
            currentToken.type==TokenType.MULTIPLICATION || currentToken.type==TokenType.DIVISION || currentToken.type==TokenType.MODULUS
        ) {
            var token = currentToken;
            if (token.type==TokenType.MULTIPLICATION) {
                eat(TokenType.MULTIPLICATION);
                node = new MultiplicationNode(node,factor(),token);
            }
            else if (token.type==TokenType.MODULUS) {
                eat(TokenType.MODULUS);
                node = new ModulusNode(node,factor(),token);
            }
            else { // token.type==TokenType.DIVISION)
                eat(TokenType.DIVISION);
                node = new DivisionNode(node,factor(),token);
            }
        }
        return node;
    }

    private AbstractNode _expr() {
        var node = term();

        while (
            currentToken.type==TokenType.ADDITION || currentToken.type==TokenType.SUBTRACTION
        ) {
            var token = currentToken;
            if (token.type==TokenType.ADDITION) {
                eat(TokenType.ADDITION);
                node = new AdditionNode(node,term(),token);
            }
            else {
                eat(TokenType.SUBTRACTION);
                node = new SubtractionNode(node,term(),token);
            }
        }
        return relational_expr(node);
    }

    private AbstractNode expr() {
        var node = assignment_expression();
        while (currentToken.type==TokenType.COMMA) {
            var token = currentToken;
            eat(TokenType.COMMA);
            node = new CommaNode(node, assignment_expression(), token);
        }
        return node;
    }

    private AbstractNode assignment_expression() {
        var node = _expr();
        while (
            currentToken.type==TokenType.DOUBLE_AND || currentToken.type==TokenType.DOUBLE_OR
        ) {
            var token = currentToken;
            if (token.type==TokenType.DOUBLE_AND) {
                eat(TokenType.DOUBLE_AND);
                node = new AndNode(node,_expr(),token);
            }
            else {
                eat(TokenType.DOUBLE_OR);
                node = new OrNode(node,_expr(),token);
            }
        }
        if (currentToken.type==TokenType.QUESTION) { // ternary operator
            var tok = currentToken;
            eat(TokenType.QUESTION);
            var left = expr();
            eat(TokenType.COLON);
            var right = assignment_expression();
            node = new TernaryOperationNode(node,left,right,tok);
        }
        return node;
    }

    private AbstractNode relational_expr(AbstractNode node) {
        while (
                currentToken.type==TokenType.LT || currentToken.type==TokenType.GT ||
                currentToken.type==TokenType.LTE || currentToken.type==TokenType.GTE ||
                currentToken.type==TokenType.EQUALITY || currentToken.type==TokenType.NOT_EQUALITY ||
                currentToken.type==TokenType.IN_KEY_WORD || currentToken.type==TokenType.INSTANCEOF_KEY_WORD
        ) {
            var token = currentToken;
            eat(token.type);
            var expr = _expr();
            node = switch (token.type) {
                case LT -> new LessThenNode(node,expr,token);
                case GT -> new GreaterThenNode(node,expr,token);
                case LTE -> new LessThenEqualNode(node,expr,token);
                case GTE -> new GreaterThenEqualNode(node,expr,token);
                case EQUALITY -> new EqualsNode(node,expr,token);
                case NOT_EQUALITY -> new NotEqualsNode(node,expr,token);
                case IN_KEY_WORD -> new InNode(node,expr,token);
                case INSTANCEOF_KEY_WORD -> new InstanceOfNode(node,expr,token);
                default -> throw new IllegalStateException("Unexpected value: " + token.type);
            };
        }
        return node;
    }

    private AbstractNode block() {
        var tok = currentToken;
        eat(TokenType.L_CURLY);
        List<AbstractNode> body;
        if (currentToken.type!=TokenType.R_CURLY) {
            body = statement_list();
        }
        else {
            body = new ArrayList<>();
        }
        eat(TokenType.R_CURLY);
        return new BlockNode(body, tok);
    }

    private AbstractNode conditional_expr() {
        eat(TokenType.IF_KEY_WORD);
        eat(TokenType.L_PAREN);
        var token = currentToken;
        var check = expr();
        eat(TokenType.R_PAREN);
        var hasLeftCurly = eatIfOfType(TokenType.L_CURLY);
        List<AbstractNode> statements;
        if (hasLeftCurly) statements = statement_list();
        else {
            statements = new ArrayList<>();
            statements.add(statement());
        }
        if (hasLeftCurly) eat(TokenType.R_CURLY);

        var elseIfNodes = new ArrayList<ElseIfNode>();
        while (this.currentToken.type==TokenType.ELSE_KEY_WORD && lookAhead()!=null && lookAhead().type==TokenType.IF_KEY_WORD) {
            var elseIfToken = this.currentToken;
            eat(TokenType.ELSE_KEY_WORD);
            eat(TokenType.IF_KEY_WORD);
            eat(TokenType.L_PAREN);
            var elseIfCheck = expr();
            eat(TokenType.R_PAREN);
            var hasElseIfCurly = eatIfOfType(TokenType.L_CURLY);
            List<AbstractNode>  elseIfStatements;
            if (hasElseIfCurly) elseIfStatements = statement_list();
            else {
                elseIfStatements = new ArrayList<>();
                elseIfStatements.add(statement());
            }
            if (hasElseIfCurly) eat(TokenType.R_CURLY);
            elseIfNodes.add(
                new ElseIfNode(
                    elseIfCheck,
                    new BlockNode(elseIfStatements, token),
                    elseIfToken
                )
            );
        }
        List<AbstractNode> elseStatements;
        if (this.currentToken.type==TokenType.ELSE_KEY_WORD) {
            eat(TokenType.ELSE_KEY_WORD);
            var hasElseCurly = eatIfOfType(TokenType.L_CURLY);
            if (hasElseCurly) elseStatements = statement_list();
            else {
                elseStatements = new ArrayList<>();
                elseStatements.add(statement());
            }
            if (hasElseCurly) eat(TokenType.R_CURLY);
        } else {
            elseStatements = new ArrayList<>();
        }
        return
            new IfNode(
                check,
                new BlockNode(statements, token),
                elseIfNodes,
                new BlockNode(elseStatements, token),
                token
            );
    }

    private AbstractNode return_statement() {
        var token = currentToken;
        eat(TokenType.RETURN_KEY_WORD);
        var expr = expr();
        return new ReturnNode(expr,token);
    }

    private AbstractNode while_loop() {
        eat(TokenType.WHILE_KEY_WORD);
        eat(TokenType.L_PAREN);
        var token = currentToken;
        var check = expr();
        eat(TokenType.R_PAREN);
        var body = loop_body();
        return new WhileLoopNode(check, body,token);
    }

    private List<AbstractNode> loop_body() {
        var hasLeftCurly = eatIfOfType(TokenType.L_CURLY);
        List<AbstractNode> body = new ArrayList<>();
        if (hasLeftCurly) {
            if (currentToken.type!=TokenType.R_CURLY) {
                body = statement_list();
            }
            eat(TokenType.R_CURLY);
        }
        else {
            body.add(statement());
        }
        return body;
    }

    private AbstractNode for_loop() {
        var tok = currentToken;
        eat(TokenType.FOR_KEY_WORD);
        eat(TokenType.L_PAREN);
        AbstractNode initializeStatement;
        if (currentToken.type!=TokenType.SEMI) {
            if (currentToken.type==TokenType.VAR_KEY_WORD) {
                initializeStatement = var_declaration();
            }
            else if (
                    currentToken.type==TokenType.IDENTIFIER &&
                    lookAhead()!=null &&
                    lookAhead().type==TokenType.IN_KEY_WORD
            ) {
                var target = currentToken;
                eat(TokenType.IDENTIFIER);
                initializeStatement = new VariableNode(target.value, target);
            }
            else {
                initializeStatement = expr();
            }
        }
        else {
            initializeStatement = new EmptyNode(tok);
        }
        if (currentToken.type==TokenType.IN_KEY_WORD) {
            if (
                    !(initializeStatement instanceof VarDeclarationNode) &&
                    !(initializeStatement instanceof VariableNode)
            ) {
                throw new SyntaxErrorException(
                    "for-in variable declaration without an initializer",
                    source, initializeStatement.getToken()
                );
            }
            eat(TokenType.IN_KEY_WORD);
            var iterableObject = expr();
            eat(TokenType.R_PAREN);
            var body = loop_body();
            return new ForInLoopNode(initializeStatement, iterableObject, body, tok);
        }
        eat(TokenType.SEMI);
        AbstractNode condition;
        if (currentToken.type!=TokenType.SEMI) {
            condition = expr();
        }
        else {
            condition = new EmptyNode(tok);
        }
        eat(TokenType.SEMI);
        AbstractNode loopStatement;
        if (currentToken.type!=TokenType.R_PAREN) {
            loopStatement = expr();
        }
        else {
            loopStatement = new EmptyNode(tok);
        }
        eat(TokenType.R_PAREN);
        var body = loop_body();
        return new ForLoopNode(initializeStatement, condition, loopStatement, body, tok);
    }

    private AbstractNode function_declaration() {
        var token = currentToken;
        eat(TokenType.FUNCTION_KEY_WORD);
        String functionName = null;
        if (currentToken.type==TokenType.IDENTIFIER) {
             functionName = identifier();
        }
        eat(TokenType.L_PAREN);
        List<String> formalParameterDeclarations = new ArrayList<>();
        if (currentToken.type==TokenType.IDENTIFIER) {
            formalParameterDeclarations.add(identifier());
        }
        while (currentToken.type==TokenType.COMMA) {
            eat(TokenType.COMMA);
            formalParameterDeclarations.add(identifier());
        }
        eat(TokenType.R_PAREN);
        eatIfOfType(TokenType.L_CURLY);
        List<AbstractNode> statements;
        if (currentToken.type!=TokenType.R_CURLY) {
            statements = statement_list();
        }
        else {
            statements = new ArrayList<>();
        }
        eat(TokenType.R_CURLY);
        return new FunctionDeclarationNode(functionName,formalParameterDeclarations,statements,token);
    }

    private AbstractNode array_declaration() {
        var token = currentToken;
        eat(TokenType.L_BRACKET);
        var dataList = new ArrayList<AbstractNode>();
        if (currentToken.type != TokenType.R_BRACKET) {
            dataList.add(assignment_expression());
            while (currentToken.type==TokenType.COMMA) {
                eat(TokenType.COMMA);
                dataList.add(assignment_expression());
            }
        }
        eat(TokenType.R_BRACKET);
        return new ArrayDeclarationNode(dataList, token);
    }

    private AbstractNode object_declaration() {

        class VariableOrStringLiteral {
            public String get() {
                if (currentToken.type==TokenType.IDENTIFIER) {
                    return identifier();
                }
                else {
                    var val = currentToken.value;
                    eat(TokenType.STRING_LITERAL);
                    return val;
                }
            }
        }

        var variableOrStringLiteral = new VariableOrStringLiteral();

        var token = currentToken;
        eat(TokenType.L_CURLY);
        var dataMap = new HashMap<String,AbstractNode>();
        if (currentToken.type==TokenType.IDENTIFIER || currentToken.type==TokenType.STRING_LITERAL) {
            var name = variableOrStringLiteral.get();
            eat(TokenType.COLON);
            dataMap.put(name, assignment_expression());
        } // or may be empty table
        while (currentToken.type==TokenType.COMMA) {
            eat(TokenType.COMMA);
            if (this.currentToken.type!=TokenType.IDENTIFIER && currentToken.type!=TokenType.STRING_LITERAL) break; // allow trailing comma
            String name = variableOrStringLiteral.get();
            eat(TokenType.COLON);
            dataMap.put(name, assignment_expression());
        }
        eat(TokenType.R_CURLY);
        return new ObjectDeclarationNode(dataMap, token);
    }

    private AbstractNode var_declaration() {
        var token = currentToken;
        eat(TokenType.VAR_KEY_WORD);
        List<VarDeclarationNode> declarations = new ArrayList<>();
        do {
            var variableName = identifier();
            AbstractNode value = null;
            if (currentToken.type==TokenType.ASSIGNMENT) {
                eat(TokenType.ASSIGNMENT);
                value = assignment_expression();
            }
            declarations.add(new VarDeclarationNode(variableName, value, token));
        } while (eatIfOfType(TokenType.COMMA));

        if (declarations.size()==1) return declarations.getFirst();
        return new VarDeclarationListNode(declarations, token);
    }

    private AbstractNode instance_creation() {
        eat(TokenType.NEW_KEY_WORD);
        var token = currentToken;
        var name = identifier();
        var arguments = new ArrayList<AbstractNode>();
        eat(TokenType.L_PAREN);
        arguments.add(assignment_expression());
        while (currentToken.type==TokenType.COMMA) {
            eat(TokenType.COMMA);
            arguments.add(assignment_expression());
        }
        eat(TokenType.R_PAREN);
        return new InstanceCreationNode(name,arguments,token);
    }

    private void staticCheck(List<AbstractNode> nodes) {
        Visitor visitor = node -> node.staticCheck(source);
        for (AbstractNode node : nodes) {
            node.visit(visitor);
        }
    }

    public List<AbstractNode> parse() {
        var statements = statement_list();
        if (currentToken.type!=TokenType.EOL) {
            throw new SyntaxErrorException("unexpected symbol", source, currentToken);
        }
        staticCheck(statements);
        return statements;
    }

}
