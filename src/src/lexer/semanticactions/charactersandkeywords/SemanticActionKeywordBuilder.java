package lexer.semanticactions.charactersandkeywords;

import lexer.semanticactions.SemanticAction;
import lexer.symboltable.SymbolTable;
import lexer.token.Token;


import java.util.HashMap;
import java.util.Iterator;

public class SemanticActionKeywordBuilder implements SemanticAction {
    private final HashMap<String, Integer> keywords;
    private int[] error;

    private HashMap<String, Integer> createKeywordMap(){
        HashMap<String, Integer> map = new HashMap<>();
        map.put("if", 263);
        map.put("else", 264);
        map.put("endif", 265);
        map.put("print", 266);
        map.put("return", 267);
        map.put("for", 268);
        map.put("from", 269);
        map.put("to", 270);
        map.put("lambda", 271);
        map.put("int", 272);
        map.put("cvr", 273);
        return map;
    }

    public SemanticActionKeywordBuilder(int[] error) {
        this.keywords = createKeywordMap();
        this.error = error;
    }

    public Integer getTokenType(String keyword){
        return this.keywords.get(keyword);
    }

    public int isLexemeContent(String lexeme){
        String keyword;
        Iterator<String> iterator = this.keywords.keySet().iterator();
        while(iterator.hasNext()){
            keyword = iterator.next();
            if (keyword.startsWith(lexeme)) {
                if (keyword.equals(lexeme)) {
                    return this.keywords.get(keyword);
                }
                return 0; //Esto implica que al menos de momento el lexema actual esta contenido en alguna palabra reservada.
            }
        }
        return -1; //Esto implica que el lexema actual no esta contenido en ninguna palabra reservada, por lo cual se debe tomar una acción.
    }

    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        currentLexeme.append(lastChar);
        //System.out.println(currentLexeme.toString());
        int lexemeContent = isLexemeContent(currentLexeme.toString());
        if (lexemeContent == -1) {
            System.out.println("Linea " + currentLine[0] + ": Error: el lexema actual '"+currentLexeme.toString()+"' no se corresponde con ninguna palabra reservada. Los caracteres leidos seran descartados.");
            error[0] = error[0] + 1;
            currentIndex[0]--;
            currentLexeme.setLength(0); //Tomamos la acción de borrar el contenido del lexema actual.
            return new Token(-1, "", false, currentLine[0]);
        } else if (lexemeContent == 0) {
            return null;
        } else {
            return new Token(lexemeContent, currentLexeme.toString(), true, currentLine[0]);
        }
    }
}
