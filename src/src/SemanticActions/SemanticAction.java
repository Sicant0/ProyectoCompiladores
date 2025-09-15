package SemanticActions;

public interface SemanticAction {
    void applyAction(String currentLexem, Character lastChar, int currentLine, SymbolTable symbolTable);
}
