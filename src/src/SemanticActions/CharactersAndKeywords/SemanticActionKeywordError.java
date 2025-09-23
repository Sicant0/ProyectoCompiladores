package SemanticActions.CharactersAndKeywords;

import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.Token;

public class SemanticActionKeywordError implements SemanticAction {
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar,int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        throw new RuntimeException("Error in line: "+currentLine[0]+". Expected 'lowercase_letter', found '"+ lastChar + "'."); //aca deberiamos descartar cualquier cosa que haya leido, y que siga nomas, supongo
    }
}
