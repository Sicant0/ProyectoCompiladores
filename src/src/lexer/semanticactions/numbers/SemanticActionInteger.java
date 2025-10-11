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
            System.out.println("Error in line "+ currentLine[0] + ". Expected 'I', found: '"+ lastChar + "'. The integer value will be recognized as if an 'I' character was typed in.");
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
                System.out.println("Error in line " + currentLine[0] + ". Integer constant is out of bounds. The integer constant will be recognized as having the maximum int value.");
                intNum = (int) upperBound;
            }
            currentLexeme.append('I'); //agrego la 'I' siempre, sea porque llego por input o agrego por error de input
            String lexemeString = currentLexeme.toString();
            symbolTable.putSymbol(lexemeString, new Symbol(lexemeString, (float) intNum, true));
            return new Token(274, lexemeString, true, currentLine[0]); 
        }
    }
}
