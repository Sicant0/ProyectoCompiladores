package SemanticActions.Numbers;

import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.*;

public class SemanticActionInteger implements SemanticAction {
    private static final double lowerBound = -(Math.pow(2, 15));
    private static final double upperBound = Math.pow(2, 15) - 1;
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        //check si es I
        if (lastChar != 'I') {
            throw new RuntimeException("Error in line "+ currentLine[0] + ". Expected 'I', found: '"+ lastChar + "'.");
        }
        //controlo los bounds
        int intNum = Integer.parseInt(currentLexeme.toString());
        if ((intNum < lowerBound) || (intNum > upperBound)) {
            throw new RuntimeException("Error in line " + currentLine[0] + ". Integer constant is out of bounds.");
        }
        //tengo que consumir la I
        currentLexeme.append(lastChar);
        //tengo que crear simbolo! y agregarlo a tabla
        return new Token(TokenType.INTEGER_CONST, currentLexeme.toString()); //DETERMINAR NUMERO DE DEVOLUCION, SIEMPRE ES POSIVITO EL INT, NO HAY QUE PREOCUPARSE X AHORA
    }
}
