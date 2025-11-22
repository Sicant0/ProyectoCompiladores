package lexer.symboltable;

import java.util.HashMap;

public class SymbolTable {
    private static HashMap<String, Symbol> table = new HashMap<>();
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
            System.out.println("Lexema: " + symbol.getLexeme() + ". Stringvalue: " + symbol.getStringValue() + ". NumericValue: " + symbol.getNumericValue() + ". Number of instances: " + symbol.getNumberOfInstances());
        }
    }
    public HashMap<String, Symbol> getTable() {
        return table;
    }
}
