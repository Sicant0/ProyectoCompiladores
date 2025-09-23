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
            map.put("-", 257);
            map.put(":=", 258);
            map.put("=", 259);
            map.put("==", 260);
            map.put("!=", 261);
            map.put(">", 262);
            map.put("<", 263);
            map.put("<=", 264);
            map.put(">=", 265);
            map.put("->", 266);
            return map;
        }
        public static TokenType getTokenType(String keyword){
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
        TokenType tokenType = CharactersTable.getTokenType(currentLexeme.toString());
        if (tokenType == null){
            throw new RuntimeException("Error in line "+ currentLine[0] + "; character/keyword: " + currentLexeme.toString() + " does not exist.");
        } else {
            return new Token(tokenType, null); //cambiar por el registry
        }
    }
}
