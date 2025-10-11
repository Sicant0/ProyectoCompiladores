package lexer.semanticactions.numbers;

import lexer.semanticactions.SemanticAction;
import lexer.symboltable.*;
import lexer.token.Token;

public class SemanticActionFloat implements SemanticAction {
    private double minMantisse = 1.17549435;
    private double maxMantisse = 3.40282347;
    private int minExponent = -38;
    private int maxExponent = 38;
    private double minFloat = 1.17549435e-38;
    private double maxFloat = 3.40282347e+38;
    public SemanticActionFloat() {}

    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        //devolver char a string
        currentIndex[0]--;
        Symbol existingSymbol = symbolTable.getSymbol(currentLexeme.toString());
        if (existingSymbol != null){
            existingSymbol.incrementNumberOfInstances();
            return new Token(275, existingSymbol.getLexeme(), true, currentLine[0]);
        } else {
            int indexSeparation = currentLexeme.indexOf("F");
            double doubleValue;
            if (indexSeparation != -1) {
                //hay parte con exponente
                //System.out.println("parte mantisa string: " + currentLexeme.substring(0, indexSeparation));
                //System.out.println("parte exponente string: " + currentLexeme.substring(indexSeparation + 1));
                double mantisse = Double.parseDouble(currentLexeme.substring(0, indexSeparation));
                int exponent =  Integer.parseInt(currentLexeme.substring(indexSeparation + 1));
                //System.out.println("numero mantisa: " + mantisse);
                //System.out.println("numero exponente: " + exponent);
                if (mantisse > minMantisse && exponent <= minExponent) {
                    //se paso de minimo
                    System.out.println("Error in line: "+ currentLine[0]+". The value is out of bounds. The float constant will be recognized as having minimum positive value");
                    doubleValue = minFloat;
                } else if (mantisse > maxMantisse && exponent >= maxExponent) {
                    System.out.println("Error in line: "+ currentLine[0]+". The value is out of bounds. The float constant will be recognized as having maximum positive value");
                    doubleValue = maxFloat;
                } else {
                    doubleValue = mantisse * Math.pow(10, exponent);
                }
            } else {
                //no hay parte con exponente
                doubleValue = Float.parseFloat(currentLexeme.toString());
            }
            //check bounds ONLY OF POSITIVE SIDE, AS NO SIGN CAN BE RECOGNIZED, I HAVE TO DISCUSS THIS, SHOULD I DISCARD THE MINUS AND ONLY GET THE POSITIVE VALUE?
            float floatValue = (float) doubleValue;
            String lexemeString = currentLexeme.toString();
            symbolTable.putSymbol(lexemeString, new Symbol(lexemeString, floatValue, false));
            return new Token(275, lexemeString,true, currentLine[0]);
        }
    }
}
