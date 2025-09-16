package SemanticActions;

import SymbolTable.SymbolTable;
import Token.*;

public class SemanticActionInteger implements SemanticAction {
    private static double lowerBound = -(Math.pow(2, 15));
    private static double upperBound = Math.pow(2, 15) - 1;
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, Integer currentIndex, Integer currentLine, SymbolTable symbolTable) {
        //controlo los bounds
        int intNum = Integer.parseInt(currentLexeme.toString());
        if ((intNum < lowerBound) || (intNum > upperBound)) {
            throw new RuntimeException("Error in line " + currentLine + ". Integer constant is out of bounds.");
        }
        //tengo que consumir la I
        currentLexeme.append(lastChar);
        //tengo que crear simbolo!
        return new Token(TokenType.INTEGER_CONST, currentLexeme.toString());
    }
}
