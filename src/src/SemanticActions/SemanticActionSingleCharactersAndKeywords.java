package SemanticActions;

import SymbolTable.SymbolTable;
import Token.*;

import java.util.HashMap;

public abstract class SemanticActionSingleCharactersAndKeywords implements SemanticAction {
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
        public static TokenType getTokenType(String keyword){
            return keywords.get(keyword);
        }
    }
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int currentLine, SymbolTable symbolTable) {
        //applied when anything besides a lowercase letter follows a lowercase letter
        //necesito fijarme en algun lugar donde ya esten cargadas todas las palabras reservadas, a ver cual de todas es. Parece que la creacion de cada
        //token a la vez que la insercion en la tabla de simbolos deberia hacerse en cada accion semantica (cuando es necesario). Sino, no habria forma de resolverlo.
        TokenType tokenType = KeywordTable.getTokenType(currentLexeme.toString());
        if (tokenType == null){
            throw new RuntimeException("Error in line "+ currentLine + "; single character/keyword: " + currentLexeme.toString() + " does not exist.");
        } else {
            return new Token(tokenType, null); //cambiar por el registry
        }
    }
}
