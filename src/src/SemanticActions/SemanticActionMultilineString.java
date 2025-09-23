package SemanticActions;

import SymbolTable.SymbolTable;
import Token.*;

public class SemanticActionMultilineString implements SemanticAction {
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        //no hay que devolver char al string, hay que consumir el &
        currentLexeme.append(lastChar);
        //deberia crear symbol y agregarlo a tabla de simbolos
        return new Token(TokenType.MULTI_LINE_STRING, currentLexeme.toString()); //determinar codigo asociado
    }
}
