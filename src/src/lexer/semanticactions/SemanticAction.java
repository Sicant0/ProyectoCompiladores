package lexer.semanticactions;
import lexer.symboltable.SymbolTable;
import lexer.token.Token;

@FunctionalInterface
public interface SemanticAction {
    Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable);
}
