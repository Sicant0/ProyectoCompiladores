package SemanticActions;

import SymbolTable.SymbolTable;
import Token.Token;

public class SemanticActionLineFeed implements SemanticAction {
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int currentLine, SymbolTable symbolTable) {
        if(lastChar == '\n'){
            currentLine =  currentLine + 1;
        }
        return null;
    }
}
