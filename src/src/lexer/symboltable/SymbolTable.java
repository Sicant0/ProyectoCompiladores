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
}
