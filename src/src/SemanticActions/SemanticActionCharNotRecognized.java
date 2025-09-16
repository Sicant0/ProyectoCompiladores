package SemanticActions;
import SymbolTable.SymbolTable;
import Token.Token;


public class SemanticActionCharNotRecognized implements SemanticAction {
    public SemanticActionCharNotRecognized() {}
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int CurrentLine, SymbolTable symbolTable) {
        throw new RuntimeException("Error in line "+ CurrentLine + ", the character "+ lastChar + " is not recognized.");
    }
}
