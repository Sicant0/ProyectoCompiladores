package lexer.semanticactions.numbers.floaterrors;

import lexer.semanticactions.numbers.SemanticActionFloat;
import lexer.semanticactions.SemanticAction;
import lexer.symboltable.*;
import lexer.token.Token;


//CHEQUEAR
public class SemanticActionExponentError implements SemanticAction {
    private SemanticActionFloat semanticAction;
    public SemanticActionExponentError(SemanticActionFloat smf) {
        semanticAction = smf;
    }
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        System.out.println("Linea " + currentLine[0] + ": Error: digito esperado, se encontro '"+lastChar+"'. La constante flotante escrita antes del caracter encontrado va a ser tomada como si esta tuviera un valor de exponente igual a 1, respetando el signo precedente.");
        currentLexeme.append("1.0");
        return semanticAction.applyAction(currentLexeme, lastChar, currentIndex, currentLine, symbolTable);
    }
}
