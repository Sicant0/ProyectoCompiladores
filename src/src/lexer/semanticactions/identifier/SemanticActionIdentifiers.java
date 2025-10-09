package lexer.semanticactions.identifier;

import lexer.semanticactions.SemanticAction;
import lexer.symboltable.*;
import lexer.token.Token;

public class SemanticActionIdentifiers implements SemanticAction {
    public SemanticActionIdentifiers() {}
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        //llega un nuevo char que no es lmayus, %, digit; chequeo longitud
        String correctLexeme;
        if(currentLexeme.length()>20){
            //truncar a 20 char
            String nonTruncatedLexeme = currentLexeme.toString();
            correctLexeme = currentLexeme.substring(0,20);
            System.out.println("Line: " + currentLine[0] + ".Warning: the identifier " + nonTruncatedLexeme + " was truncated to: "+ correctLexeme + ".");
        } else {
            correctLexeme = currentLexeme.toString();
        }
        currentIndex[0]--;//decrementamos el indice de lectura, devolviendo el lastChar a la lectura
        symbolTable.putSymbol(correctLexeme, new Symbol(correctLexeme)); //add symbol to symbol table
        return new Token(277, correctLexeme, true, currentLine[0]);
    }
}
