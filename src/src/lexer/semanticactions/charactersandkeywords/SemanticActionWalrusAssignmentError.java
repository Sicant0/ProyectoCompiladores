package lexer.semanticactions.charactersandkeywords;
import lexer.semanticactions.SemanticAction;
import lexer.symboltable.SymbolTable;
import lexer.token.Token;

public class SemanticActionWalrusAssignmentError implements SemanticAction {
    public SemanticActionWalrusAssignmentError() {}
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        System.out.println("Error in line: "+ currentLine[0]+". '=' expected, found '"+lastChar+"' found. The character found will be discarded and the walrus assignment will be recognized as such.");
        return new Token(262, null, true, currentLine[0]);
    }
}
