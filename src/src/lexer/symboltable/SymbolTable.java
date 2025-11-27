package lexer.symboltable;

import java.util.HashMap;
import java.util.Iterator;

public class SymbolTable {
    private HashMap<String, Symbol> table;
    public SymbolTable() {
        table = new HashMap<>();
    }
    public Symbol getSymbol(String symbolName) {
        return table.get(symbolName);
    }
    public void putSymbol(String symbolName, Symbol symbol) {
        table.put(symbolName, symbol);
    }
    public boolean existSymbol(String symbolName) {
        return table.containsKey(symbolName);
    }
    public void deleteSymbol(String symbolName){
        table.remove(symbolName);
    }
    public void printSymbolTable(){
        System.out.println("Contenido de la tabla de simbolos:");
        for (String key : table.keySet()) {
            Symbol symbol = table.get(key);
            if (symbol.getStringValue() != null) {
                //es una cadena de caracteres
                System.out.println("Lexema: " + symbol.getLexeme() + " | StringValue: " + symbol.getStringValue() + " | Number of instances: " + symbol.getNumberOfInstances());
            } else if (symbol.getNumericValue() != null) {
                //es una constante
                System.out.println("Lexema: " + symbol.getLexeme() + " | NumericValue: " + symbol.getNumericValue() + " | Number of instances: " + symbol.getNumberOfInstances());
            } else {
                //es una variable, parametro formal o funcion.
                if (symbol.getTipoPasaje() != null) {
                    //es un parametro formal
                    System.out.println("Lexema: " + symbol.getLexeme() + " | Tipo: " + symbol.getType() + " | Uso: " + symbol.getUse() + " | Tipo pasaje: " + symbol.getTipoPasaje());
                } else if (symbol.getTipoDevuelto() != null){
                    //es una funcion
                    System.out.println("Lexema: " + symbol.getLexeme() + " | Tipo: " + symbol.getType() + " | Uso: " + symbol.getUse() + " | Tipo devuelto: " + symbol.getTipoDevuelto());
                } else {
                    System.out.println("Lexema: " + symbol.getLexeme() + " | Tipo: " + symbol.getType() + " | Uso: " + symbol.getUse());
                }
            }
            //System.out.println("Lexema: " + symbol.getLexeme() + ". Stringvalue: " + symbol.getStringValue() + ". NumericValue: " + symbol.getNumericValue() + ". Number of instances: " + symbol.getNumberOfInstances());
        }
    }

    public HashMap<String, Symbol> getTable() {
        return table;
    }

    public void cleanSymbolTable() {
        Iterator<String> it = table.keySet().iterator();
        while (it.hasNext()) {
            String key = it.next();
            Symbol symbol = table.get(key);

            if (symbol.getUse() != null && symbol.getUse().equals("var") && !symbol.getLexeme().contains(":")) {
                it.remove();
            }
        }
    }

}
