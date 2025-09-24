package SemanticActions;

import SymbolTable.SymbolTable;
import Token.Token;

//UTILIZADO PARA CONSTRUIR IDENTIFICADORES, PALABRAS CLAVE, CADENAS MULTILINEA, ESTADO 9
public class SemanticActionBuilder implements SemanticAction {
    public SemanticActionBuilder() {}
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        if (lastChar == '\n') { //solo agregado para el comentario multilinea
            currentLine[0]++;
        } else {
            currentLexeme.append(lastChar);
        }
        return null;
    }
}
