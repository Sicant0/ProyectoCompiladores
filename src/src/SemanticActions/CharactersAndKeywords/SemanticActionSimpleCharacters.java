package SemanticActions.CharactersAndKeywords;

import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.*;

import java.util.HashMap;

public class SemanticActionSimpleCharacters implements SemanticAction {
    private static class KeywordTable {
        private static HashMap<String, Integer> keywords = createKeywordMap();

        private static HashMap<String, Integer> createKeywordMap() {
            HashMap<String, Integer> map = new HashMap<String, Integer>();
            map.put("+", 43);
            map.put("*", 42);
            map.put("/", 47);
            map.put("%", 37);
            map.put("(", 40);
            map.put(")", 41);
            map.put("{", 123);
            map.put("}", 125);
            map.put(";", 59);
            map.put("_", 95);
            map.put(",", 44);
            map.put(".", 46);
            return map;
        }

        public static Integer getTokenType(String keyword) {
            return keywords.get(keyword);
        }
    }

    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        Integer tokenType = SemanticActionSimpleCharacters.KeywordTable.getTokenType(lastChar.toString());
        if (tokenType == null) {
            throw new RuntimeException("Error in line " + currentLine[0] + "; single character: " + currentLexeme.toString() + " does not exist."); //tambien, deberiamos descartar cualquier cosa que haya leido, y que siga nomas
        } else {
            return new Token(tokenType, lastChar.toString()); //cambiar por el registry
        }
    }

}