package SemanticActions.Numbers.FloatErrors;

import SemanticActions.Numbers.SemanticActionFloat;
import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.Token;

public class SemanticActionSignError implements SemanticAction {
    private SemanticActionFloat semanticAction;
    public SemanticActionSignError(SemanticActionFloat smf) {
        semanticAction = smf;
    }
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        System.out.println("Error in line: "+ currentLine[0]+". '+' or '-' expected, found '"+lastChar+"' found. The float value will be taken as having exponent value equal to 1");
        currentIndex[0]--;
        currentLexeme.append("+1.0");
        return semanticAction.applyAction(currentLexeme, lastChar, currentIndex, currentLine, symbolTable);
    }
}
