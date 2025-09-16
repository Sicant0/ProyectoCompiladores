import SemanticActions.SemanticAction;
import SymbolTable.SymbolTable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;

public class LexicalAnalyzer {
    private LexicalAnalyzer instance = new LexicalAnalyzer();
    private int[][] stateTransitionMatrix;
    private SemanticAction[][] semanticActionMatrix;
    private SymbolTable symbolTable; //la tabla de simbolos proviene de afuera, debe compartirse entre el AL y el A.S
    private int lineCounter = 0; //debemos tener contador de lineas para imprimir errores
    private String file;
    private int indexRead;

    private LexicalAnalyzer() {
        stateTransitionMatrix = new int[16][27];
        semanticActionMatrix = new SemanticAction[16][27];
    }

    public void setSymbolTable(SymbolTable symbolTable) {
        synchronized(symbolTable) {
            this.symbolTable = symbolTable;
        }
    }

    public void setFile(String pathFile) {
        synchronized(file) {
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
            indexRead = 0;
        }
    }

    public LexicalAnalyzer getInstance(){
        return instance;
    }

    public int getToken(Character c){
        int state = 0;
        int columnIndex = 0;
        String currentString;
        while(state >= 0){
            columnIndex = mapper.getColumIndexFromChar(c);
        }
    }

    private class EntryMapper {
        private static HashMap<Character, Integer> symbolMap;
        private EntryMapper(){
            symbolMap = new HashMap<>();
            symbolMap.put('%',2);
            symbolMap.put('/',4);
            symbolMap.put('*',5);
            symbolMap.put('+',6);
            symbolMap.put('-',7);
            symbolMap.put('=',8);
            symbolMap.put('<',9);
            symbolMap.put('>',10);
            symbolMap.put('!',11);
            symbolMap.put(':',12);
            symbolMap.put('&',13);
            symbolMap.put('@',14);
            symbolMap.put('.',15);
            symbolMap.put('_',16);
            symbolMap.put('(',17);
            symbolMap.put(')',18);
            symbolMap.put('{',19);
            symbolMap.put('}',20);
            symbolMap.put(';',21);
            symbolMap.put('$',26);
        }

        public int getColumIndexFromChar(Character c) {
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
