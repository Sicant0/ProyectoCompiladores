package SemanticActions;

public class SemanticActionIdentifiers implements SemanticAction{
    public SemanticActionIdentifiers(){
    }

    @Override
    public void applyAction(String currentLexem, Character lastChar, int currentLine, SymbolTable symbolTable) {
        if(currentLexem.length()>20){
            //
            String supposedLexeme = currentLexem + lastChar;
            //truncar a 20 char
            currentLexem = currentLexem.substring(0,20);
            System.out.println("Warning: the identifier " + supposedLexeme + "was truncated to: "+ currentLexem);
        }
        int lastKey = symbolTable.getLastTokenNumber();
        Symbol nuevoIdentificador =
        symbolTable.addSymbol
    }
}
