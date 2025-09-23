package SemanticActions;

import SymbolTable.SymbolTable;
import Token.Token;

public class SemanticActionLineFeed implements SemanticAction {
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar,int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        if(lastChar == '\n'){
            currentLine[0]++;
        }
        return null;
    }
}
