package SemanticActions.CharactersAndKeywords;

import SymbolTable.SymbolTable;
import Token.Token;

import java.util.HashMap;

public class SemanticActionComplexCharactersSec {
    public SemanticActionComplexCharactersSec() {}
    private static class CharactersTable {
        private static HashMap<String, Integer> chars = createKeywordMap();
        private static HashMap<String, Integer> createKeywordMap(){
            HashMap<String, Integer> map = new HashMap<>();
            map.put("==", 257); //llega aca con =, debo consumir el char, y reconocerlo
            map.put("!=", 258); //llega aca con =, debo consumir el char, y reconocerlo
            map.put("<=", 259); //llega aca con =, debo consumir el char, y reconocerlo
            map.put(">=", 260); //llega aca con =, debo consumir el char, y reconocerlo
            map.put("->", 261); //llega aca con >, debo consumir el char, y reconocerlo
            map.put(":=", 262); //llega aca con =, debo consumir el char, y reconocerlo
            return map;
        }
        public static Integer getTokenType(String keyword){
            return chars.get(keyword);
        }
    }

    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        currentLexeme.append(lastChar.toString()); //agrego el char
        //currentIndex[0]--; //agrego el char devuelta
        return new Token(CharactersTable.getTokenType(currentLexeme.toString()),null, true);
    }
}
