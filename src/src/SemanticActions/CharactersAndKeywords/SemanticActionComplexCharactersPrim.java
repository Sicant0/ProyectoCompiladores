package SemanticActions.CharactersAndKeywords;

import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.*;

import java.util.HashMap;

public abstract class SemanticActionComplexCharacters implements SemanticAction {
    private static class CharactersTable {
        private static HashMap<String, Integer> chars = createKeywordMap();
        private static HashMap<String, Integer> createKeywordMap(){
            HashMap<String, Integer> map = new HashMap<>();
            map.put(".", 46); //llega cualquier cosa, lo mando aca, descarto el otro char (que no sea digito o F)
            map.put("-", 45); //llega cualquier cosa q no es menos lo mando aca, descarto el otro char
            map.put("=", 61); //llega cualquier cosa q no es menos lo mando aca, descarto el otro char
            map.put(">", 62); //llega cualquier cosa lo mando aca, descarto el otro char
            map.put("<", 60); //llega cualquier cosa lo mando aca, descarto el otro char
            map.put("==", ); //llega aca con =, debo consumir el char, y reconocerlo
            map.put("!=", ); //llega aca con =, debo consumir el char, y reconocerlo
            map.put("<=", ); //llega aca con =, debo consumir el char, y reconocerlo
            map.put(">=", ); //llega aca con =, debo consumir el char, y reconocerlo
            map.put("->", ); //llega aca con >, debo consumir el char, y reconocerlo
            map.put(":=", ); //llega aca con =, debo consumir el char, y reconocerlo
            return map;
        }
        public static Integer getTokenType(String keyword){
            return chars.get(keyword);
        }
    }
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        //tengo que devolver char a string y check salto linea
        if (lastChar == '\n') {
            currentLine[0]++;
        }
        currentIndex[0]--; //agrego el char devuelta
        Integer tokenType = CharactersTable.getTokenType(currentLexeme.toString());
        if (tokenType == null){
            throw new RuntimeException("Error in line "+ currentLine[0] + "; character/keyword: " + currentLexeme.toString() + " does not exist.");
        } else {
            return new Token(tokenType, null); //cambiar por el registry
        }
    }
}
