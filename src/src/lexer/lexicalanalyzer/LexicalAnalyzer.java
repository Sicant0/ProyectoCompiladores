package lexer.lexicalanalyzer;
import lexer.semanticactions.*;
import lexer.semanticactions.charactersandkeywords.*;
import lexer.semanticactions.identifier.SemanticActionIdentifiers;
import lexer.semanticactions.numbers.floaterrors.SemanticActionExponentError;
import lexer.semanticactions.numbers.floaterrors.SemanticActionSignError;
import lexer.semanticactions.numbers.SemanticActionFloat;
import lexer.semanticactions.numbers.SemanticActionInteger;
import lexer.semanticactions.numbers.SemanticActionMayusFloat;
import lexer.symboltable.SymbolTable;
import lexer.token.Token;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;

public class LexicalAnalyzer {
    //private LexicalAnalyzer instance = new LexicalAnalyzer();
    private int[][] stateTransitionMatrix;
    private SemanticAction[][] semanticActionMatrix;
    private SymbolTable symbolTable; //la tabla de simbolos proviene de afuera, debe compartirse entre el AL y el A.S
    private int[] lineCounter; //debemos tener contador de lineas para imprimir errores
    private int[] indexRead;
    private String file;
    private int[] lexicalErrors;

    public LexicalAnalyzer() {
        stateTransitionMatrix = new int[17][28];
        semanticActionMatrix = new SemanticAction[17][28];
        lineCounter = new int[1];
        indexRead = new int[1];

        //creo instancias de SA
        SemanticActionBuilder B = new SemanticActionBuilder();
        SemanticActionSimpleCharacters SC = new SemanticActionSimpleCharacters(lexicalErrors);
        SemanticActionComplexCharactersPrim CCP = new SemanticActionComplexCharactersPrim();
        SemanticActionComplexCharactersSec CCS = new SemanticActionComplexCharactersSec();
        SemanticActionKeywordBuilder KB = new SemanticActionKeywordBuilder(lexicalErrors);
        SemanticActionIdentifiers ID = new SemanticActionIdentifiers();
        SemanticActionLineFeed LF =  new SemanticActionLineFeed();
        SemanticActionDummy D = new SemanticActionDummy();
        SemanticActionMultilineString ME = new SemanticActionMultilineString();
        SemanticActionInteger I = new SemanticActionInteger();
        SemanticActionFloat FL = new SemanticActionFloat();
        SemanticActionMayusFloat MF = new SemanticActionMayusFloat(FL);
        SemanticActionExponentError EE = new SemanticActionExponentError(FL);
        SemanticActionSignError SE = new SemanticActionSignError(FL);
        SemanticActionWalrusAssignmentError EW = new SemanticActionWalrusAssignmentError();
        SemanticActionMultilineStringLF MLF = new SemanticActionMultilineStringLF();

        /*Fill StateTransition Matrix*/
        //State 0 (CHECK)
        fillerST(0, new int[]{2,11,23,24,25,26}, 0);
        fillerST(6, new int[]{23}, 0);

        //State 1 (CHECK)
        fillerST(0, new int[]{12}, 1);

        //State 2 (CHECK)
        fillerST(0, new int[]{8}, 2);

        //State 3 (CHECK)
        fillerST(0, new int[]{9,10}, 3);

        //State 4 (CHECK)
        fillerST(0, new int[]{7}, 4);

        //State 5 (CHECK)
        fillerST(0, new int[]{13}, 5);
        fillerST(5, new int[]{0,1,2,3,4,5,6,7,8,9,10,11,12,14,15,16,17,18,19,20,21,22,23,24,25,26}, 5);

        //State 6 (CHECK)
        fillerST(0, new int[]{14}, 6);
        fillerST(6, new int[]{0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,24,25,26}, 6);

        //State 7 (CHECK)
        fillerST(0, new int[]{0}, 7);
        fillerST(7, new int[]{0}, 7);

        //State 8 (CHECK)
        fillerST(0, new int[]{1}, 8);
        fillerST(8, new int[]{1,2,3}, 8);

        //State 9 (CHECK)
        fillerST(0, new int[]{3}, 9);
        fillerST(9, new int[]{3}, 9);

        //State 10 (CHECK)
        fillerST(0, new int[]{15}, 10);

        //State 11 (CHECK)
        fillerST(1, new int[]{8}, 11);
        fillerST(2, new int[]{8,11}, 11);
        fillerST(3, new int[]{8}, 11);
        fillerST(4, new int[]{10}, 11);

        //State 12 (CHECK)
        fillerST(9, new int[]{15}, 12);

        //State 13 (CHECK)
        fillerST(10, new int[]{3}, 13);
        fillerST(12, new int[]{3}, 13);
        fillerST(13, new int[]{3}, 13);

        //State 14 (CHECK)
        fillerST(12, new int[]{1}, 14);
        fillerST(13, new int[]{1}, 14);

        //State 15 (CHECK)
        fillerST(14, new int[]{6,7}, 15);

        //State 16 (CHECK)
        fillerST(15, new int[]{3}, 16);
        fillerST(16, new int[]{3}, 16);

        //Final State (CHECK)
        fillerST(0, new int[]{4,5,6,16,17,18,19,20,21,22,27}, -1);
        fillerST(1, new int[]{0,1,2,3,4,5,6,7,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27}, -1);
        fillerST(2, new int[]{0,1,2,3,4,5,6,7,9,10,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27}, -1);
        fillerST(3, new int[]{0,1,2,3,4,5,6,7,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27}, -1);
        fillerST(4, new int[]{0,1,2,3,4,5,6,7,8,9,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27}, -1);
        fillerST(5, new int[]{13,27}, -1);
        fillerST(6, new int[]{27}, -1);
        fillerST(7, new int[]{1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27}, -1);
        fillerST(8, new int[]{0,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27}, -1);
        fillerST(9, new int[]{0,1,2,4,5,6,7,8,9,10,11,12,13,14,16,17,18,19,20,21,22,23,24,25,26,27}, -1);
        fillerST(10, new int[]{0,1,2,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27}, -1);
        fillerST(11, new int[]{0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27}, -1);
        fillerST(12, new int[]{0,2,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27}, -1);
        fillerST(13, new int[]{0,2,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27}, -1);
        fillerST(14, new int[]{0,1,2,3,4,5,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27}, -1);
        fillerST(15, new int[]{0,1,2,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27}, -1);
        fillerST(16, new int[]{0,1,2,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27}, -1);

        /*Fill SA Matrix*/
        //Builder (CHECK)
        fillerSA(0, new int[]{0,1,3,7,8,9,10,12,13,14,15}, B);
        fillerSA(5, new int[]{0,1,2,3,4,5,6,7,8,9,10,11,12,14,15,16,17,18,19,20,21,22,24,25,26}, B);
        fillerSA(8, new int[]{1,2,3}, B);
        fillerSA(9, new int[]{3,15}, B);
        fillerSA(10, new int[]{3}, B);
        fillerSA(12, new int[]{3}, B);
        fillerSA(13, new int[]{3}, B);
        fillerSA(14, new int[]{6,7}, B);
        fillerSA(15, new int[]{3}, B);
        fillerSA(16, new int[]{3}, B);

        //Simple Characters (CHECK)
        fillerSA(0, new int[]{2,4,5,6,11,16,17,18,19,20,21,22,26}, SC);

        //Line feed (CHECK)
        fillerSA(0, new int[]{23}, LF);
        fillerSA(5, new int[]{23}, LF);
        fillerSA(6, new int[]{23}, LF);

        //ComplexCharPrim (CHECK)
        fillerSA(2, new int[]{0,1,2,3,4,5,6,7,9,10,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26}, CCP);
        fillerSA(3, new int[]{0,1,2,3,4,5,6,7,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26}, CCP);
        fillerSA(4, new int[]{0,1,2,3,4,5,6,7,8,9,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26}, CCP);
        fillerSA(10, new int[]{0,1,2,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26}, CCP);

        //ComplexCharSecondary (CHECK)
        fillerSA(1, new int[]{8}, CCS);
        fillerSA(2, new int[]{8,11}, CCS);
        fillerSA(3, new int[]{8}, CCS);
        fillerSA(4, new int[]{10}, CCS);

        //Error Walrus (CHECK)
        fillerSA(1, new int[]{0,1,2,3,4,5,6,7,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26}, EW);

        //MultilineString (CHECK)
        fillerSA(5, new int[]{13}, ME);

        //Keyword Builder (CHECK)
        fillerSA(7, new int[]{0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26}, KB);

        //Identifier (CHECK)
        fillerSA(8, new int[]{0,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26}, ID);

        //Integer (CHECK)
        fillerSA(9, new int[]{0,1,2,4,5,6,7,8,9,10,11,12,13,14,16,17,18,19,20,21,22,23,24,25,26}, I);

        //Float (CHECK)
        fillerSA(12, new int[]{0,2,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26}, FL);
        fillerSA(13, new int[]{0,2,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26}, FL);
        fillerSA(16, new int[]{0,1,2,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26}, FL);

        //MayusFloat (CHECK)
        fillerSA(12, new int[]{1}, MF);
        fillerSA(13, new int[]{1}, MF);

        //SignError (CHECK)
        fillerSA(14, new int[]{0,1,2,3,4,5,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26}, SE);

        //Exponent Error (CHECK)
        fillerSA(15, new int[]{0,1,2,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26}, EE);

        //Dummy (CHECK)
        fillerSA(0, new int[]{14,24,25,27}, D);
        fillerSA(1, new int[]{27}, D);
        fillerSA(2, new int[]{27}, D);
        fillerSA(3, new int[]{27}, D);
        fillerSA(4, new int[]{27}, D);
        fillerSA(5, new int[]{27}, D);
        fillerSA(6, new int[]{0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,24,25,26,27}, D);
        fillerSA(7, new int[]{27}, D);
        fillerSA(8, new int[]{27}, D);
        fillerSA(9, new int[]{27}, D);
        fillerSA(10, new int[]{27}, D);
        fillerSA(11, new int[]{27}, D);
        fillerSA(12, new int[]{27}, D);
        fillerSA(13, new int[]{27}, D);
        fillerSA(14, new int[]{27}, D);
        fillerSA(15, new int[]{27}, D);
        fillerSA(16, new int[]{27}, D);

        //MultilineStringLF
        fillerSA(5, new int[]{23}, MLF);

        indexRead[0] = 0;
        lineCounter[0] = 1;
    }
    private void fillerSA(int row, int[] cols, SemanticAction s){
        for(int i=0; i<cols.length; i++){
            semanticActionMatrix[row][cols[i]] = s;
        }
    }

    private void fillerST(int row, int[] cols, int state){
        for(int i=0; i<cols.length; i++){
            stateTransitionMatrix[row][cols[i]] = state;
        }
    }

    public void setErrorLexical(int[] amountErrors){
        lexicalErrors = amountErrors;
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

        // Normalizar: reemplazar \r\n (Windows) o \r (Mac viejo) por \n. Guardo el contenido del archivo normalizado
        file = contenido.replace("\r\n", "\n")
                .replace("\r", "\n") + '$';

        //System.out.print(file);
    }

    /*public LexicalAnalyzer getInstance(){
        return instance;
    }*/

    public Token getToken(){
        int state = 0;
        int columnIndex = 0;
        Token token = null;
        StringBuilder currentString = new StringBuilder();
        Character lastChar;
        while (indexRead[0] < file.length()) { //aca deberiamos controlar solo que el indice este dentro de los bounds del file nada mas
            lastChar = file.charAt(indexRead[0]);
            columnIndex = EntryMapper.getColumIndexFromChar(lastChar);
            //System.out.println(lastChar + " " + columnIndex);
            token = semanticActionMatrix[state][columnIndex].applyAction(currentString, lastChar , indexRead, lineCounter, symbolTable);
            state = stateTransitionMatrix[state][columnIndex];
            indexRead[0]++;
            if (token != null) {
                if (token.isValid()){
                    return token;
                } else {
                    state = 0;
                }
            }
        }
        return new Token(0, null, false, 0);
    }

    public int getLineNumber(){
        return lineCounter[0];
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
            mapa.put(',', 22);
            mapa.put('\n', 23);
            mapa.put('\t', 24);
            mapa.put(' ', 25);
            //mapa.put('$',27); ver si lo dejamos, yo lo sacaria ya que nunca llega a esto
            return mapa;
        }

        public static int getColumIndexFromChar(Character c) {
            int ret = symbolMap.getOrDefault(c, -1);
            if (ret == -1) {
                if(Character.isLowerCase(c)){
                    return 0;
                } else if (Character.isUpperCase(c)){
                    return 1;
                } else if  (Character.isDigit(c)) {
                    return 3;
                } else {
                    return 26; //return 'Otro' column index
                }
            }
            return ret;
        }
    }
}
