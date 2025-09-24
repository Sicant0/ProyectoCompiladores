package SemanticActions.CharactersAndKeywords;

import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.*;

import java.util.HashMap;

public class SemanticActionComplexCharactersPrim implements SemanticAction {
    public SemanticActionComplexCharactersPrim() {}
    private static class CharactersTable {
        private static HashMap<String, Integer> chars = createKeywordMap();
        private static HashMap<String, Integer> createKeywordMap(){
            HashMap<String, Integer> map = new HashMap<>();
            map.put(".", 46); //llega cualquier cosa, lo mando aca, descarto el otro char (que no sea digito o F)
            map.put("-", 45); //llega cualquier cosa q no es lo mando aca, descarto el otro char
            map.put("=", 61); //llega cualquier cosa q no es lo mando aca, descarto el otro char
            map.put(">", 62); //llega cualquier cosa lo mando aca, descarto el otro char
            map.put("<", 60); //llega cualquier cosa lo mando aca, descarto el otro char
            return map;
        }
        public static Integer getTokenType(String keyword){
            return chars.get(keyword);
        }
    }
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        currentIndex[0]--; //agrego el char devuelta
        Integer tokenType = CharactersTable.getTokenType(currentLexeme.toString());
        return new Token(tokenType, null, true); //cambiar por el registry
    }
}
