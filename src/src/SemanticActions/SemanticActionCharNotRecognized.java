package SemanticActions;

import java.util.concurrent.ExecutionException;

public class SemanticActionCharNotRecognized implements SemanticAction {
    public SemanticActionCharNotRecognized() {}
    @Override
    public void applyAction(String currentLexeme, Character lastChar, int CurrentLine, SymbolTable symbolTable) {
        throw new RuntimeException("Error in line "+CurrentLine + ", the character "+ lastChar+" is not recognized.");
    }
}
