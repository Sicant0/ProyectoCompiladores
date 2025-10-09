package lexer.semanticactions.charactersandkeywords;
import lexer.semanticactions.SemanticAction;
import lexer.symboltable.SymbolTable;
import lexer.token.Token;

import java.util.HashMap;

public class SemanticActionSimpleCharacters implements SemanticAction {
    private final HashMap<String, Integer> keywords;

    private HashMap<String, Integer> createKeywordMap() {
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
        return map;
    }

    public SemanticActionSimpleCharacters() {
        this.keywords = createKeywordMap();
    }

    public Integer getTokenType(String keyword) {
            return keywords.get(keyword);
        }

    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        Integer tokenType = getTokenType(lastChar.toString());
        if (tokenType == null) {
            if (lastChar != '$') {
                System.out.println("Error in line " + currentLine[0] + "; single character: '" + lastChar + "' does not exist. The character will be discarded.");
            }
            return null;
        }
        return new Token(tokenType, null, true, currentLine[0]); //cambiar por el registry
    }
}