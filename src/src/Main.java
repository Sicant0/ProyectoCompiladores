import lexer.symboltable.*;
import lexer.lexicalanalyzer.LexicalAnalyzer;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import lexer.token.Token;

public class Main {
    public static void main(String[] args) {
        System.out.println("Inicio de compilacion...");
        LexicalAnalyzer lexer = new LexicalAnalyzer();
        SymbolTable symbolTable = new SymbolTable();
        try {
            lexer.setFile(args[0]);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        lexer.setSymbolTable(symbolTable);
        Parser parser = new Parser (lexer, symbolTable);
        parser.run();
        System.out.println("Fin de compilacion");
        List<Token> tokens = new ArrayList<>();
        Token t = new Token(300, null, false, 0); //esto es un token q no vale de nada
        while(t != null && t.getType() != 0){ //0 es el nro de token de error
            t = lexer.getToken();
            tokens.add(t);
        }
        for(Token token : tokens){
            if (token.getType() == 274){
                System.out.println("Nro Token: " + token.getType() + ". Lexema: " + token.getLexeme() + ". Valor integer: " + symbolTable.getSymbol(token.getLexeme()).getInt());
            } else if (token.getType() == 275){
                System.out.println("Nro Token: " + token.getType() + ". Lexema: " + token.getLexeme() + ". Valor float: " + symbolTable.getSymbol(token.getLexeme()).getFloat());
            } else {
                System.out.println("Nro Token: " + token.getType() + ". Lexema: " + token.getLexeme());
            }
        }
    }
}