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
        System.out.println("Error in line: "+ currentLine[0]+". '+' or '-' expected, '"+lastChar+"' found. The float value will be taken as having exponent value equal to 1");
        currentLexeme.append("+1.0");
        return semanticAction.applyAction(currentLexeme, lastChar, currentIndex, currentLine, symbolTable);
    }
}
