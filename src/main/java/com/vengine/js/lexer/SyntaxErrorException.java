package com.vengine.js.lexer;

import lombok.Getter;

@Getter
public class SyntaxErrorException extends RuntimeException {
    private final int lineNum;
    private final int colNum;

    public SyntaxErrorException(String message, String source, Token token) {
        super(message + " at line " + token.lineNum + ", column " + token.colNum + "\n" + debugMessage(source, message, token.lineNum, token.colNum));
        this.lineNum = token.lineNum;
        this.colNum = token.colNum;
    }

    public SyntaxErrorException(String message, String source, int lineNum, int colNum) {
        super(message + " at line " + lineNum + ", column " + colNum + "\n" + debugMessage(source, message, lineNum, colNum));
        this.lineNum = lineNum;
        this.colNum = colNum;
    }

    private static String errorLine(String[] lines, int n, int maxSymbolsForLineNumber) {
        if (n<0 || n>lines.length-1) return "";
        var str = lines[n];
        if (str.equals("\n")) str = "";
        return lpad(n+1, maxSymbolsForLineNumber) + ": " + str;
    }

    private static int len(int n) {
        return String.valueOf(n).length();
    }

    private static String lpad(int n, int length) {
        var inputString = String.valueOf(n);
        if (inputString.length() >= length) {
            return inputString;
        }
        var sb = new StringBuilder();
        while (sb.length() < length - inputString.length()) {
            sb.append('0');
        }
        sb.append(inputString);

        return sb.toString();
    }

    private static String underline(String character, String lineToUnderline, int numOfSymbols) {
        var res = new StringBuilder();
        for (var i=0;i<numOfSymbols;i++) {
            if (i>lineToUnderline.length()-1) break;
            var ch = lineToUnderline.charAt(i);
            if (ch=='\t') res.append(character.repeat(4));
            else res.append(character);
        }
        return res.toString();
    }

    private static String debugMessage(String source, String message, int lineNum, int colNum) {
        var zeroBasedLineNum = lineNum - 1;
        var lines = source.split("\n",-1); // -1 to include all trailing new lines
        var maxSymbolsForLineNumber = len(zeroBasedLineNum+1);
        var prevLine = errorLine(lines,zeroBasedLineNum-1, maxSymbolsForLineNumber);
        var line = errorLine(lines,zeroBasedLineNum, maxSymbolsForLineNumber) + "<---";
        var nextLine = errorLine(lines,zeroBasedLineNum+1, maxSymbolsForLineNumber);
        var errPointer =
                underline("~", line, maxSymbolsForLineNumber + 2/*colon+space*/ + colNum-1)+
                        "^" +
                        "~".repeat(3);
        return
                String.join("\n",
                        message,
                        prevLine, line, errPointer, nextLine
                );
    }

}
