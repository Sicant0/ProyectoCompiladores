package SemanticActions;
import SymbolTable.SymbolTable;
import Token.*;

@FunctionalInterface
public interface SemanticAction {
    Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable);
}
