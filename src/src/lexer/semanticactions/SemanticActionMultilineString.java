package lexer.semanticactions;

import lexer.symboltable.*;
import lexer.token.Token;

public class SemanticActionMultilineString implements SemanticAction {
    public SemanticActionMultilineString() {}
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        //deberia crear symbol y agregarlo a tabla de simbolos
        currentLexeme.append(lastChar);
        String lexemeString = currentLexeme.toString();
        symbolTable.putSymbol(lexemeString, new Symbol(lexemeString, lexemeString, null));
        return new Token(276, lexemeString, true, currentLine[0]); //determinar codigo asociado
    }
}
