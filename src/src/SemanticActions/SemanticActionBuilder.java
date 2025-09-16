package SemanticActions;

import SymbolTable.SymbolTable;
import Token.Token;

//UTILIZADO PARA CONSTRUIR IDENTIFICADORES, PALABRAS CLAVE, CADENAS MULTILINEA, ESTADO 9
public abstract class SemanticActionBuilder implements SemanticAction {
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int currentLine, SymbolTable symbolTable) {
        //actualizar el currentLexeme como currentLexeme + lastChar
        currentLexeme.append(lastChar);

        //si viene salto de línea, lo registro con la accion semantica correspondiente
        if (lastChar == '\n') {
            return SemanticActionLineFeed.applyAction();
        } else {
            return null;
        }
    }
}
