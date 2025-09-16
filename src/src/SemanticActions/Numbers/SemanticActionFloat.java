package SemanticActions.Numbers;

import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.Token;

public class SemanticActionFloatWithNoExponent implements SemanticAction {
    private float lowerbound = ;
    private float upperbound;
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        //devolver char a string
        currentIndex[0]--;
        //check si hay salto linea
        if (lastChar == '\n') {
            currentLine[0]++;
        }
        int indexMan = currentLexeme.indexOf(".");
        String beforeDot = currentLexeme.substring(0, indexDot);
        String afterDot = currentLexeme.substring(indexDot+1);
        String floatString;
        if (beforeDot == null && afterDot != null) { //.digit
            floatString = "0." + afterDot;
        } else if (beforeDot != null && afterDot == null) {
            floatString = beforeDot + ".0";
        } else {

        }
        if ()
        float floatValue = Float.parseFloat(currentLexeme.toString());
        // 1.0, .0, 1.

        return null;
    }
}
