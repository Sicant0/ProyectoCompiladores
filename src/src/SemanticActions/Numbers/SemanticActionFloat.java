package SemanticActions.Numbers;

import SemanticActions.SemanticAction;
import SymbolTable.*;
import Token.*;

public class SemanticActionFloat implements SemanticAction {
    private float minPosBound = 1.17549435e-38f;;
    private float maxPosBound = 3.40282347e38f;
    public SemanticActionFloat() {}

    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        //devolver char a string
        currentIndex[0]--;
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
        if (doubleValue < minPosBound && doubleValue != 0.0) {
            System.out.println("Error in line: "+ currentLine[0]+". The value " + doubleValue + " is out of bounds. The float constant will be recognized as having minimum positive value");
            doubleValue = minPosBound;
        } else if (doubleValue > maxPosBound){
            System.out.println("Error in line: "+ currentLine[0]+". The value " + doubleValue + " is out of bounds. The float constant will be recognized as having maximum positive value");
            doubleValue = maxPosBound;
        }
        float floatValue = (float) doubleValue;
        String lexemeString = currentLexeme.toString();
        symbolTable.putSymbol(lexemeString, new Symbol(lexemeString, floatValue, false));
        return new Token(275, lexemeString,true);
    }
}
