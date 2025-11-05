package lexer.semanticactions.numbers;

import lexer.semanticactions.SemanticAction;
import lexer.symboltable.*;
import lexer.token.Token;

public class SemanticActionInteger implements SemanticAction {
    public SemanticActionInteger() {}
    private static final double upperBound = Math.pow(2, 15) - 1;
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        //check si es I
        if (lastChar != 'I') {
            //si no es I, devuelvo char (puede venir cualquier caracter, no solo una letra mayuscula)
            currentIndex[0]--;
            System.out.println("Linea " + currentLine[0] + ": Error: 'I' esperada, se encontro '"+lastChar+"'. La constante entera sera reconocida como si se hubiera ingresado un caracter 'I'.");
        }
        //chequea si existe en la tabla
        Symbol existingSymbol = symbolTable.getSymbol(currentLexeme.toString() + 'I');
        if (existingSymbol != null){
            //existe, aumento cantidad de instancias
            existingSymbol.incrementNumberOfInstances();
            return new Token(274, existingSymbol.getLexeme(), true, currentLine[0]);
        } else {
            //controlo los bounds
            int intNum = Integer.parseInt(currentLexeme.toString());
            if (intNum > upperBound) {
                System.out.println("Linea " + currentLine[0] + ". Warning: la constante entera se encontraba por fuera del rango de valores válidos. Sera acotada al valor válido más cercano");
                //intNum = (int) upperBound;
                //currentLexeme = new StringBuilder(""+ intNum);
            }
            currentLexeme.append('I'); //agrego la 'I' siempre, sea porque llego por input o agrego por error de input
            /*//como el lexema puede haber cambiado, chequeo nuevamente
            existingSymbol = symbolTable.getSymbol(currentLexeme.toString());
            if (existingSymbol != null){
                existingSymbol.incrementNumberOfInstances();
            } else {
                symbolTable.putSymbol(currentLexeme.toString(), new Symbol(currentLexeme.toString(), null, (float)intNum));
            }*/
            symbolTable.putSymbol(currentLexeme.toString(), new Symbol(currentLexeme.toString(), null, (float)intNum));
            return new Token(274, currentLexeme.toString(), true, currentLine[0]); 
        }
    }
}
