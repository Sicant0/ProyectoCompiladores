package SemanticActions.Numbers.FloatErrors;

import SemanticActions.Numbers.SemanticActionFloat;
import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.Token;


//CHEQUEAR
public class SemanticActionExponentError implements SemanticAction {
    private SemanticActionFloat semanticAction;
    public SemanticActionExponentError(SemanticActionFloat smf) {
        semanticAction = smf;
    }
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        System.out.println("Error in line: "+ currentLine[0]+". 'digit' expected, found '"+lastChar+"' found. The float written before the character found will be taken as no exponent value.");
        currentLexeme.deleteCharAt(currentLexeme.length()-1); //eliminates F
        return semanticAction.applyAction(currentLexeme, lastChar, currentIndex, currentLine, symbolTable);
    }
}
