package SemanticActions;

import SymbolTable.SymbolTable;

public abstract class SemanticActionIdentifiers implements SemanticAction{
    @Override
    public void applyAction(String currentLexeme, Character lastChar, int currentLine, SymbolTable symbolTable) {
        if(currentLexeme.length()>20){
            //
            String supposedLexeme = currentLexeme + lastChar;
            //truncar a 20 char
            currentLexeme = currentLexeme.substring(0,20);
            System.out.println("Warning: the identifier " + supposedLexeme + "was truncated to: "+ currentLexeme);
        }
    }
}
