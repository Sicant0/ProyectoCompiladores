package lexer.semanticactions.charactersandkeywords;

import lexer.semanticactions.SemanticAction;
import lexer.symboltable.SymbolTable;
import lexer.token.Token;

import java.util.HashMap;

public class SemanticActionComplexCharactersSec implements SemanticAction {
    private final HashMap<String, Integer> chars;

    public SemanticActionComplexCharactersSec() {
        chars = createKeywordMap();
    }

    private HashMap<String, Integer> createKeywordMap(){
        HashMap<String, Integer> map = new HashMap<>();
        map.put("==", 257); //llega aca con =, debo consumir el char, y reconocerlo
        map.put("=!", 258); //llega aca con =, debo consumir el char, y reconocerlo
        map.put("<=", 259); //llega aca con =, debo consumir el char, y reconocerlo
        map.put(">=", 260); //llega aca con =, debo consumir el char, y reconocerlo
        map.put("->", 261); //llega aca con >, debo consumir el char, y reconocerlo
        map.put(":=", 262); //llega aca con =, debo consumir el char, y reconocerlo
        return map;
    }

    public Integer getTokenType(String keyword){
        return chars.get(keyword);
    }

    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        currentLexeme.append(lastChar.toString()); //agrego el char
        return new Token(getTokenType(currentLexeme.toString()),null, true, currentLine[0]);
    }
}
