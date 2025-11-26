import lexer.symboltable.*;
import lexer.lexicalanalyzer.LexicalAnalyzer;
import java.io.IOException;
import java.util.ArrayList;

public class Main {
    public static int[] amountErrors = new int[1];

    public static void main(String[] args) {
        amountErrors[0] = 0;
        LexicalAnalyzer lexer = new LexicalAnalyzer(amountErrors);
        SymbolTable symbolTable = new SymbolTable();
        ArrayList<String> polacaInversa = new ArrayList<>();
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
            System.out.println("Proceso de analisis lexico finalizado, errores encontrados: " + amountErrors[0] + ".\n");
            Parser parser = new Parser (lexer, symbolTable, polacaInversa, amountErrors);
            parser.run();
            //controlar si hay errores.
            //System.out.println("Fin de compilacion");
            symbolTable.cleanSymbolTable();
            symbolTable.printSymbolTable();
            System.out.println("Proceso de analisis semantico finalizado, errores encontrados: " + amountErrors[0] + ".\n");
            System.out.println("Contenido de representacion intermedia de tipo notacion polaca inversa: ");
            for(int i=0; i<polacaInversa.size(); i++){
                System.out.println("Indice: " + i + ". Elemento: " + polacaInversa.get(i));
            }
            if (amountErrors[0] == 0) {
                //genero el código assembler
                CodeGenerator codeGenerator = new CodeGenerator(symbolTable, polacaInversa);
                codeGenerator.generacionCodigo();
                System.out.println("\n");
                symbolTable.printSymbolTable();
            } else {
                System.out.println("Error: generacion de codigo abortada. Se han encontrado " + amountErrors[0] + " errores durante la compilacion.");
            }
        }
    }
}