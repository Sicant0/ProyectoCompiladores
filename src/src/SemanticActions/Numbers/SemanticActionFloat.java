package SemanticActions.Numbers;

import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.*;

public class SemanticActionFloat implements SemanticAction {
    private float minPosBound = 1.17549435e-38f;;
    private float maxPosBound = 3.40282347e38f;
    private float minNegBound = -3.40282347e38f;
    private float maxNegBound = -1.17549435e-38f;
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        //devolver char a string
        currentIndex[0]--;
        //check si hay salto linea
        if (lastChar == '\n') {
            currentLine[0]++;
        }
        int indexSeparation = currentLexeme.indexOf("F");
        double doubleValue;
        if (indexSeparation != -1) {
            //hay parte con exponente
            float mantisse = Float.parseFloat(currentLexeme.substring(0, indexSeparation));
            int exponent =  Integer.parseInt(currentLexeme.substring(indexSeparation + 1));
            doubleValue = Math.pow(mantisse, (double) exponent);
        } else {
            //no hay parte con exponente
            doubleValue = Float.parseFloat(currentLexeme.toString());
        }
        //check bounds ONLY OF POSITIVE SIDE, AS NO SIGN CAN BE RECOGNIZED, I HAVE TO DISCUSS THIS, SHOULD I DISCARD THE MINUS AND ONLY GET THE POSITIVE VALUE?
        if (!((doubleValue>= minPosBound && doubleValue <= maxPosBound)||(doubleValue >= minNegBound && doubleValue <= maxNegBound)||(doubleValue == 0.0))) {
            throw new RuntimeException("Error in line: "+ currentLine[0]+". The value " + doubleValue + " is out of bounds.");
        }
        float floatValue = (float) doubleValue;
        //generar simbol y agregarlo a la tabla de simbolos
        return new Token(TokenType.FLOAT_CONST, currentLexeme.toString());
    }
}
