package SemanticActions.Identifier;

import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.Token;

public class SemanticActionIdentifierError implements SemanticAction {
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int currentLine, SymbolTable symbolTable) {
        throw new RuntimeException("Error in line "+ currentLine + ", expected '%', 'digit' or 'uppercase_letter'. Found: "+ lastChar + ".");
    }
}
