package SemanticActions.CharactersAndKeywords;

import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.Token;

public class SemanticActionAssignmentError implements SemanticAction {
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        throw new RuntimeException("Error in line: "+ currentLine[0]+". '=' expected, found '"+lastChar+"' found.");
    }
}
