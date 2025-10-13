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
                double mantisse = Double.parseDouble(currentLexeme.substring(0, indexSeparation));
                int exponent =  Integer.parseInt(currentLexeme.substring(indexSeparation + 1));
                if (mantisse > minMantisse && exponent <= minExponent) {
                    //se paso de minimo
                    System.out.println("Linea " + currentLine[0] + ". Error: la constante " + currentLexeme.toString() + " se encuentra por debajo del valor minimo positivo reconocible. Sera acotada a dicho valor (1.17549435F-38).");
                    doubleValue = minFloat;
                    currentLexeme = new StringBuilder("1.17549435F-38");
                } else if (mantisse > maxMantisse && exponent >= maxExponent) {
                    System.out.println("Linea " + currentLine[0] + ". Error: la constante " + currentLexeme.toString() + " se encuentra por encima del valor maximo positivo reconocible. Sera acotada a dicho valor (3.40282347F+38).");
                    doubleValue = maxFloat;
                    currentLexeme = new StringBuilder("3.40282347F+38");
                } else {
                    doubleValue = mantisse * Math.pow(10, exponent);
                    if (doubleValue < minFloat && doubleValue != 0.0){
                        System.out.println("Linea " + currentLine[0] + ". Error: la constante " + currentLexeme.toString() + " se encuentra por debajo del valor minimo positivo reconocible. Sera acotada a dicho valor (1.17549435F-38).");
                        doubleValue = minFloat;
                        currentLexeme = new StringBuilder("1.17549435F-38");
                    } else if (doubleValue > maxFloat){
                        System.out.println("Linea " + currentLine[0] + ". Error: la constante " + currentLexeme.toString() + " se encuentra por encima del valor maximo positivo reconocible. Sera acotada a dicho valor (3.40282347F+38).");
                        doubleValue = maxFloat;
                        currentLexeme = new StringBuilder("3.40282347F+38");
                    }
                }
            } else {
                //no hay parte con exponente
                doubleValue = Float.parseFloat(currentLexeme.toString());
            }
            //como puede haber cambiado de lexema, vuelvo a chequear
            existingSymbol = symbolTable.getSymbol(currentLexeme.toString());
            if (existingSymbol != null){
                existingSymbol.incrementNumberOfInstances();
            } else {
                float floatValue = (float) doubleValue;
                symbolTable.putSymbol(currentLexeme.toString(), new Symbol(currentLexeme.toString(), null, floatValue));
            }
            return new Token(275, currentLexeme.toString(),true, currentLine[0]);
        }
    }
}
