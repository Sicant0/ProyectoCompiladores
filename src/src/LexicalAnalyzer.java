import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;
import Token.Token;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;

public class LexicalAnalyzer {
    private LexicalAnalyzer instance = new LexicalAnalyzer();
    private int[][] stateTransitionMatrix;
    private SemanticAction[][] semanticActionMatrix;
    private SymbolTable symbolTable; //la tabla de simbolos proviene de afuera, debe compartirse entre el AL y el A.S
    private int[] lineCounter; //debemos tener contador de lineas para imprimir errores
    private int[] indexRead;
    private String file;

    private LexicalAnalyzer() {
        stateTransitionMatrix = new int[17][27];
        semanticActionMatrix = new SemanticAction[17][27];
        lineCounter = new int[1];
        indexRead = new int[1];
    }

    public void setSymbolTable(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
    }

    public void setFile(String pathFile) throws IOException {
        // Leer el contenido del archivo completo y guardarlo en un string
        String contenido = null;
        try {
            contenido = Files.readString(Path.of(pathFile));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        // Normalizar: reemplazar \r\n (Windows) o \r (Mac viejo) por \n
        String normalizado = contenido.replace("\r\n", "\n")
                                      .replace("\r", "\n");

        // Guardo el contenido del archivo normalizado
        file = normalizado;

        // Fijo el índice de lectura en el comienzo
        indexRead[0] = 0;
    }

    public LexicalAnalyzer getInstance(){
        return instance;
    }

    public Token getToken(){
        int state = 0;
        int columnIndex = 0;
        Token token = null;
        StringBuilder currentString = new StringBuilder();
        Character lastChar = file.charAt(indexRead[0]);
        while (state >= 0 && lastChar != '$') {
            indexRead[0]++;
            columnIndex = EntryMapper.getColumIndexFromChar(lastChar);
            state = stateTransitionMatrix[state][columnIndex];
            token = semanticActionMatrix[state][columnIndex].applyAction(currentString, lastChar , lineCounter, indexRead, symbolTable);
            lastChar = file.charAt(indexRead[0]);
            if (!token.isValid()){
                state = 0;
            }
        }
        //
        return token;
    }

    private static class EntryMapper {
        private static HashMap<Character, Integer> symbolMap = createMapper();
        private static HashMap<Character, Integer> createMapper() {
            HashMap<Character, Integer> mapa = new HashMap<>();
            mapa.put('%',2);
            mapa.put('/',4);
            mapa.put('*',5);
            mapa.put('+',6);
            mapa.put('-',7);
            mapa.put('=',8);
            mapa.put('<',9);
            mapa.put('>',10);
            mapa.put('!',11);
            mapa.put(':',12);
            mapa.put('&',13);
            mapa.put('@',14);
            mapa.put('.',15);
            mapa.put('_',16);
            mapa.put('(',17);
            mapa.put(')',18);
            mapa.put('{',19);
            mapa.put('}',20);
            mapa.put(';',21);
            mapa.put('$',27);
            mapa.put(',', 26);
            return mapa;
        }

        public static int getColumIndexFromChar(Character c) {
            int ret = symbolMap.getOrDefault(c, -1);
            if (ret == -1) {
                if (Character.isLowerCase(c)) {
                    return 0;
                } else if (Character.isUpperCase(c)) {
                    return 1;
                }else if (Character.isDigit(c)) {
                    return 3;
                } else if(c == ' '){
                    return 24;
                } else if(c == '\t'){
                    return 23;
                } else if (c == '\n'){
                    return 22;
                } else {
                    return 26;
                }
            }
            return ret;
        }
    }
}
