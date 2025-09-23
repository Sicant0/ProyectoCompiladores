package SemanticActions.Identifier;

import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.*;

public abstract class SemanticActionIdentifiers implements SemanticAction {
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        //llega un nuevo char que no es lmayus, %, digit; chequeo longitud
        String correctLexeme;
        if(currentLexeme.length()>20){
            //truncar a 20 char
            String nonTruncatedLexeme = currentLexeme.toString();
            correctLexeme = currentLexeme.substring(0,20);
            System.out.println("Warning: the identifier " + nonTruncatedLexeme + "was truncated to: "+ correctLexeme);
        } else {
            correctLexeme = currentLexeme.toString();
        }
        currentIndex[0]--;//decrementamos el indice de lectura, devolviendo el lastChar a la lectura
        //AGREGAR EL IDENTIFICADOR A LA TABLA DE SIMBOLOS y CREAR SU SIMBOLO
        return new Token(TokenType.IDENTIFIER, correctLexeme); //DETERMINAR CODIGO DE ERROR YAAAAA AHI
    }
}
