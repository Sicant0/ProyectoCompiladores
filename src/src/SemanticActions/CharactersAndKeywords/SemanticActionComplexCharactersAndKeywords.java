package SemanticActions;

import SymbolTable.SymbolTable;
import Token.*;

import java.util.HashMap;

public abstract class SemanticActionComplexCharactersAndKeywords implements SemanticAction {
    private static class KeywordTable {
        private static HashMap<String, TokenType> keywords = createKeywordMap();
        private static HashMap<String, TokenType> createKeywordMap(){
            HashMap<String, TokenType> map = new HashMap<String, TokenType>();
            map.put("if", TokenType.IF);
            map.put("else", TokenType.ELSE);
            map.put("endif", TokenType.ENDIF);
            map.put("print", TokenType.PRINT);
            map.put("return", TokenType.RETURN);
            map.put("for", TokenType.FOR);
            map.put("from", TokenType.FROM);
            map.put("to", TokenType.TO);
            map.put("lambda", TokenType.LAMBDA);
            map.put(";=", TokenType.WALRUS_ASSIGN);
            map.put("=", TokenType.ASSIGN);
            map.put("==", TokenType.EQUALS);
            map.put("!=", TokenType.NOT_EQUALS);
            map.put(">", TokenType.GREATER_THAN);
            map.put("<", TokenType.LESS_THAN);
            map.put("<=", TokenType.LESS_OR_EQUAL);
            map.put(">=", TokenType.GREATER_OR_EQUAL);
            return map;
        }
        public static TokenType getTokenType(String keyword){
            return keywords.get(keyword);
        }
    }
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        //tengo que devolver char a string y check salto linea
        if (lastChar == '\n') {
            currentLine[0]++;
        }
        currentIndex[0]--; //agrego el char devuelta
        TokenType tokenType = KeywordTable.getTokenType(currentLexeme.toString());
        if (tokenType == null){
            throw new RuntimeException("Error in line "+ currentLine[0] + "; single character/keyword: " + currentLexeme.toString() + " does not exist.");
        } else {
            return new Token(tokenType, null); //cambiar por el registry
        }
    }
}
