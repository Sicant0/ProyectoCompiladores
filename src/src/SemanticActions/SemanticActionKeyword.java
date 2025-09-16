package SemanticActions;

import SymbolTable.SymbolTable;
import Token.*;

public abstract class SemanticActionKeyword implements SemanticAction {
    @Override
    public Token applyAction(String currentLexeme, Character lastChar, int currentLine, SymbolTable symbolTable) {
        //applied when anything besides a lowercase letter follows a lowercase letter
        //necesito fijarme en algun lugar donde ya esten cargadas todas las palabras reservadas, a ver cual de todas es. Parece que la creacion de cada
        //token a la vez que la insercion en la tabla de simbolos deberia hacerse en cada accion semantica (cuando es necesario). Sino, no habria forma de resolverlo.
    }
}
