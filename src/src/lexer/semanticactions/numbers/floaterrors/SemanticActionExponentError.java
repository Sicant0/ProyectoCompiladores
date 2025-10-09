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
        System.out.println("Error in line: "+ currentLine[0]+". 'digit' expected, '"+lastChar+"' found. The float written before the character found will be taken as having an exponent value of 1, respecting the preceding sign.");
        currentLexeme.append("1.0");
        return semanticAction.applyAction(currentLexeme, lastChar, currentIndex, currentLine, symbolTable);
    }
}
