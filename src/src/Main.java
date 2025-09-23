import SemanticActions.CharactersAndKeywords.SemanticActionSimpleCharacters;
import SemanticActions.SemanticActionBuilder;
import SemanticActions.SemanticActionLineFeed;
import SymbolTable.SymbolTable;
import Token.Token;

import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        int[] index = new int[1];
        int[] currLine = new int[1];
        Token token = null;
        SymbolTable symbolTable = new SymbolTable();
        StringBuilder stringBuilder = new StringBuilder();
        //test para builder en general
        /*SemanticActionBuilder builder =  new SemanticActionBuilder();
        String text = "@esto es un comentario de una linea\n";
        while (index[0] < text.length()) {
            char c = text.charAt(index[0]);
            builder.applyAction(stringBuilder,c,index,currLine,symbolTable);
            index[0]++;
        }
        System.out.println(stringBuilder.toString());*/
        //test para todos los automaticamente reconocibles / WORKS AS INTENDED
        String text = "+/*%(){};_";
        List<Token> tokens = new ArrayList<>();
        SemanticActionSimpleCharacters action = new SemanticActionSimpleCharacters();
        while (index[0] < text.length()) {
            char c = text.charAt(index[0]);
            tokens.add(action.applyAction(stringBuilder,c,index,currLine,symbolTable));
            index[0]++;
        }
        for(Token t: tokens){
            System.out.println("Tipo Identificador: " + t.getType() + ". Lexema: " + t.getLexeme());
        }
    }
}