package SemanticActions.CharactersAndKeywords;

import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.Token;

import java.util.HashMap;
import java.util.Iterator;

public class SemanticActionKeywordBuilder implements SemanticAction {
        private static class KeywordTable {
            private static HashMap<String, Integer> keywords = createKeywordMap();
            private static HashMap<String, Integer> createKeywordMap(){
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

            public static Integer getTokenType(String keyword){
                return keywords.get(keyword);
            }

            public static int isLexemeContent(String lexeme){
                String keyword;
                Iterator<String> iterator = keywords.keySet().iterator();
                while(iterator.hasNext()){
                    keyword = iterator.next();
                    if (keyword.contains(lexeme)) {
                        if (keyword.equals(lexeme)) {
                            return keywords.get(keyword);
                        }
                        return 0; //Esto implica que al menos de momento el lexema actual esta contenido en alguna palabra reservada.
                    }
                }
                return -1; //Esto implica que el lexema actual no esta contenido en ninguna palabra reservada, por lo cual se debe tomar una acción.
            }
        }
        public SemanticActionKeywordBuilder() {}

        @Override
        public Token applyAction(StringBuilder currentLexeme, Character lastChar, int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
            currentLexeme.append(lastChar);
            int lexemeContent = KeywordTable.isLexemeContent(currentLexeme.toString());
            if (lexemeContent == -1) {
                currentLexeme.setLength(0); //Tomamos la acción de borrar el contenido del lexema actual.
                System.out.println("Error in line: " + currentLine[0] + ". Current lexeme " + currentLexeme.toString() + " does not match with any keyword. Characters will be discarded");
                return new Token(-1, "", false);
            } else if (lexemeContent == 0) {
                return null;
            } else {
                return new Token(lexemeContent, currentLexeme.toString(), true);
            }
        }
}
