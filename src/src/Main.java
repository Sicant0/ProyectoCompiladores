import lexer.symboltable.*;
import lexer.lexicalanalyzer.LexicalAnalyzer;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        LexicalAnalyzer lexer = new LexicalAnalyzer();
        SymbolTable symbolTable = new SymbolTable();
        if (args.length == 0){
            System.out.println("Error: falta de archivo fuente como argumento del programa.");
        } else {
            System.out.println("Inicio de compilacion...");
            try {
                lexer.setFile(args[0]);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            lexer.setSymbolTable(symbolTable);
            Parser parser = new Parser (lexer, symbolTable);
            parser.run();
            System.out.println("Fin de compilacion");
            symbolTable.printSymbolTable();
        }
    }
}