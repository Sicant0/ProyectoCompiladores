package lexer.semanticactions;

import lexer.symboltable.SymbolTable;
import lexer.token.Token;

public class SemanticActionDummy implements SemanticAction {
    public SemanticActionDummy() {
    }
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        return null;
    }
}
