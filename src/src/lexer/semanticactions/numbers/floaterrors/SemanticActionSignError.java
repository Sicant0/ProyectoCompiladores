package lexer.semanticactions.numbers.floaterrors;

import lexer.semanticactions.numbers.SemanticActionFloat;
import lexer.semanticactions.SemanticAction;
import lexer.symboltable.*;
import lexer.token.Token;

public class SemanticActionSignError implements SemanticAction {
    private SemanticActionFloat semanticAction;
    public SemanticActionSignError(SemanticActionFloat smf) {
        semanticAction = smf;
    }
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        System.out.println("Linea " + currentLine[0] + ": Error: '+' o '-' esperado, se encontro '"+lastChar+"'. La constante flotante escrita antes del caracter encontrado se tomara como si tuviera un valor de exponente igual a +1.0.");
        currentLexeme.append("+1.0");
        return semanticAction.applyAction(currentLexeme, lastChar, currentIndex, currentLine, symbolTable);
    }
}
