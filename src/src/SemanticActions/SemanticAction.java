package SemanticActions;
import SymbolTable.SymbolTable;
import Token.*;

public interface SemanticAction {
    Token applyAction(String currentLexeme, Character lastChar, int currentLine, SymbolTable symbolTable);
}
