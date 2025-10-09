package lexer.semanticactions;

import lexer.symboltable.SymbolTable;
import lexer.token.Token;

public class SemanticActionLineFeed implements SemanticAction {
    public SemanticActionLineFeed() {}
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        currentLine[0]++;
        return null;
    }
}
