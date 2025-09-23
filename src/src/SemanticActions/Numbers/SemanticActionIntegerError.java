package SemanticActions.Numbers;

import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.Token;

import java.sql.SQLOutput;

public class SemanticActionIntegerError implements SemanticAction {
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        System.out.println("Error in line "+ currentLine[0] + ". Expected 'I', found: '"+ lastChar + "'. The integer value will be recognized as if an 'F' character was typed in.");
        return SemanticActionInteger.applyAction(currentLexeme, lastChar, currentIndex, symbolTable);
        //throw new RuntimeException("Error in line "+ currentLine[0] + ". Expected 'I', found: '"+ lastChar + "'.");
    }
}
