package SemanticActions;
import SymbolTable.SymbolTable;
import Token.*;

public interface SemanticAction {
    Token applyAction(StringBuilder currentLexeme, Character lastChar, int currentLine, SymbolTable symbolTable);
}
