package SemanticActions.SimpleCharacters;

import SemanticActions.SemanticAction;
import SemanticActions.SemanticActionComplexCharactersAndKeywords;
import SymbolTable.SymbolTable;
import Token.*;

import java.util.HashMap;

public class SemanticActionSimpleCharacters implements SemanticAction {
    private static class KeywordTable {
        private static HashMap<String, TokenType> keywords = createKeywordMap();

        private static HashMap<String, TokenType> createKeywordMap() {
            HashMap<String, TokenType> map = new HashMap<String, TokenType>();
            map.put("+", TokenType.PLUS);
            map.put("*", TokenType.ASTERISK);
            map.put("/", TokenType.FORWARD_SLASH);
            map.put("%", TokenType.PERCENTAGE);
            map.put("(", TokenType.LEFT_PAREN);
            map.put(")", TokenType.RIGHT_PAREN);
            map.put("{", TokenType.LEFT_CURLY_BRACKET);
            map.put("}", TokenType.RIGHT_CURLY_BRACKET);
            map.put(";", TokenType.SEMICOLON);
            map.put("_", TokenType.UNDERSCORE);
            return map;
        }
    }

    public static TokenType getTokenType(String keyword) {
        return keywords.get(keyword);
    }

    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        TokenType tokenType = SemanticActionSimpleCharacters.KeywordTable.getTokenType(currentLexeme.toString());
        if (tokenType == null) {
            throw new RuntimeException("Error in line " + currentLine[0] + "; single character: " + currentLexeme.toString() + " does not exist.");
        } else {
            return new Token(tokenType, null); //cambiar por el registry
        }
    }
    
}