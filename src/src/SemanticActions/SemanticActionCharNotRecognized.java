package SemanticActions;
import SymbolTable.SymbolTable;
import Token.Token;


public class SemanticActionCharNotRecognized implements SemanticAction {
    public SemanticActionCharNotRecognized() {}
    @Override
    public Token applyAction(StringBuilder currentLexeme, Character lastChar,int[] currentIndex, int[] currentLine, SymbolTable symbolTable) {
        System.out.println("Error in line "+ currentLine[0] + ", the character '"+ lastChar + "' is not recognized. The character will be discarded");
        return null;
        //throw new RuntimeException("Error in line "+ currentLine[0] + ", the character '"+ lastChar + "' is not recognized.");
    }
}
