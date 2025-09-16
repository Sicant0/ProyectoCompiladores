package SemanticActions.Numbers;

import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.Token;

public class SemanticActionMayusAfterColon implements SemanticAction {
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        if(lastChar != 'F'){
            throw new RuntimeException("Error in line: "+ currentLine[0]+". 'F' expected, '"+lastChar+"' found.");
        }
        return null;
    }
}
