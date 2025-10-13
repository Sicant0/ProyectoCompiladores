package lexer.semanticactions.charactersandkeywords;
import lexer.semanticactions.SemanticAction;
import lexer.symboltable.SymbolTable;
import lexer.token.Token;

public class SemanticActionWalrusAssignmentError implements SemanticAction {
    public SemanticActionWalrusAssignmentError() {}
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        System.out.println("Linea " + currentLine[0] + ": Error: '=' esperado, se encontro '" +lastChar+"'. El caracter encontrado se descartara y el operador de asignacion ':=' sera reconocido como tal.");
        return new Token(262, null, true, currentLine[0]);
    }
}
