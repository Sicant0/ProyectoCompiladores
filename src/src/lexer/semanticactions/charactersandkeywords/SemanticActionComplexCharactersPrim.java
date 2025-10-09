package lexer.semanticactions.charactersandkeywords;

import lexer.semanticactions.SemanticAction;
import lexer.symboltable.SymbolTable;
import lexer.token.Token;

import java.util.HashMap;

public class SemanticActionComplexCharactersPrim implements SemanticAction {
    private final HashMap<String, Integer> chars;

    public SemanticActionComplexCharactersPrim() {
        chars = createKeywordMap();
    }

    private HashMap<String, Integer> createKeywordMap(){
        HashMap<String, Integer> map = new HashMap<>();
        map.put(".", 46); //llega cualquier cosa, lo mando aca, devuelvo el otro char (que no sea digito o F)
        map.put("-", 45); //llega cualquier cosa q no es lo mando aca, devuelvo el otro char
        map.put("=", 61); //llega cualquier cosa q no es lo mando aca, devuelvo el otro char
        map.put(">", 62); //llega cualquier cosa lo mando aca, devuelvo el otro char
        map.put("<", 60); //llega cualquier cosa lo mando aca, devuelvo el otro char
        return map;
    }

    public Integer getTokenType(String keyword){
        return chars.get(keyword);
    }

    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        currentIndex[0]--; //agrego el char devuelta
        Integer tokenType = getTokenType(currentLexeme.toString());
        return new Token(tokenType, null, true, currentLine[0]); //cambiar por el registry
    }
}
