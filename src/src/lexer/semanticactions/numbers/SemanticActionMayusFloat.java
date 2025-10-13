package lexer.semanticactions.numbers;

import lexer.semanticactions.SemanticAction;
import lexer.symboltable.SymbolTable;
import lexer.token.Token;

public class SemanticActionMayusFloat implements SemanticAction {
    private SemanticActionFloat smf;
    public SemanticActionMayusFloat(SemanticActionFloat smf) {
        this.smf = smf;
    }

    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        if (lastChar != 'F'){
            System.out.println("Linea " + currentLine[0] + ": Error: 'F' esperada, se encontro '"+lastChar+"'. La constante flotante escrita antes del caracter encontrado sera tomada como si no tuviera valor exponencial.");
            currentLexeme.append("F"); //agrego la F
            return smf.applyAction(currentLexeme, lastChar, currentIndex, currentLine, symbolTable);
        } else {
            currentLexeme.append(lastChar); //add 'F' and doesnt affect state
            return null;
        }
    }
}
