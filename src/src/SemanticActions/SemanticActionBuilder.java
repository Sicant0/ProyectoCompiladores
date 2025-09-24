package SemanticActions;

import SymbolTable.SymbolTable;
import Token.Token;

//UTILIZADO PARA CONSTRUIR IDENTIFICADORES, PALABRAS CLAVE, CADENAS MULTILINEA, ESTADO 9
public class SemanticActionBuilder implements SemanticAction {
    public SemanticActionBuilder() {}
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        currentLexeme.append(lastChar);
        if (lastChar == '\n') {
            currentLine[0]++;
        }
        return null;
    }
}
