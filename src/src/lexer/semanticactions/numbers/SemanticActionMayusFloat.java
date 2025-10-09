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
            System.out.println("Error in line: "+ currentLine[0]+". 'F' expected, '"+lastChar+"' found. The float written before the character found will be taken as having no exponent value.");
            currentLexeme.append("F"); //agrego la F
            return smf.applyAction(currentLexeme, lastChar, currentIndex, currentLine, symbolTable);
        } else {
            currentLexeme.append(lastChar); //add 'F' and doesnt affect state
            return null;
        }
    }
}
