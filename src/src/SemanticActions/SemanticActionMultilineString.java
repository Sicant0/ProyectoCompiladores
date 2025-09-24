package SemanticActions;

import SymbolTable.*;
import Token.*;

public class SemanticActionMultilineString implements SemanticAction {
    public SemanticActionMultilineString() {}
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        //no hay que devolver char al string, hay que consumir el &
        if (lastChar != '\n') {
            currentLexeme.append(lastChar);
        } else {
            currentLine[0]++;
        }
        //deberia crear symbol y agregarlo a tabla de simbolos
        String lexemeString = currentLexeme.toString();
        symbolTable.putSymbol(lexemeString, new Symbol(lexemeString, lexemeString));
        return new Token(277, lexemeString, true); //determinar codigo asociado
    }
}
