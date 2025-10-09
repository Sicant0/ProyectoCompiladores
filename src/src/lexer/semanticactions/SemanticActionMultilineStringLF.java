package lexer.semanticactions;

import lexer.symboltable.SymbolTable;
import lexer.token.Token;

public class SemanticActionMultilineStringLF implements SemanticAction{
    public SemanticActionMultilineStringLF(){}
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        currentLine[0]++; //agrego al contador de linea
        currentLexeme.append(" ");
        return null;
    }
}
