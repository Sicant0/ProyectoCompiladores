import lexer.symboltable.Symbol;
import lexer.symboltable.SymbolTable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Stack;

public class CodeGenerator {
    public SymbolTable st;
    public List<String> polacaInversa;
    public List<String> operadores = new ArrayList<>(Arrays.asList("+", "-", "*", "/", ":=", "<", ">", "<=", ">=", "=!")); //creo no me olvido ninguno je
    public Stack<String> operadandos = new Stack<>();

    public CodeGenerator(SymbolTable tablaSimbolos, List<String> polacaInversa) {
        this.st = tablaSimbolos;
        this.polacaInversa = polacaInversa;
    }

    //esta funcion se encarga de generar el codigo final en el archivo .ASM
    public void generacionCodigo(){

    }

    private void addOperation(String op1, String op2){
        Symbol symbolOp1 = st.getSymbol(op1);
        Symbol symbolOp2 = st.getSymbol(op2);
        if (symbolOp2.getType().equals("float")){

        }
    }
}
