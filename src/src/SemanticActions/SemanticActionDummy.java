package SemanticActions;

import SymbolTable.SymbolTable;
import Token.Token;

public class SemanticActionDummy implements SemanticAction {
    public SemanticActionDummy() {
    }
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        return null;
    }
}
