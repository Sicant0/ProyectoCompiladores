package lexer.symboltable;

public class Symbol {
    private String lexeme;
    private float numericValue;
    private boolean isInt;
    private String stringValue;
    private int numberOfInstances;
    //constructors
    public Symbol(String lexeme) {
        this.lexeme = lexeme;
    }

    public Symbol(String lexeme, String stringValue) {
        this.lexeme = lexeme;
        this.stringValue = stringValue;
        this.numberOfInstances = 1;
    }

    public Symbol(String lexeme, float numericValue, boolean isInt) {
        this.lexeme = lexeme;
        this.numericValue = numericValue;
        this.isInt = isInt;
    }
    //getters
    public String getLexeme() {
        return lexeme;
    }
    public boolean isInt() {
        return isInt;
    }
    public int getInt(){
        return (int)numericValue;
    }
    public float getFloat() {
        return numericValue;
    }

    public String getStringValue() {
        return stringValue;
    }

    public int getNumberOfInstances() {
        return numberOfInstances;
    }

    public void incrementNumberOfInstances() {
        this.numberOfInstances++;
    }

    public void decrementNumberOfInstances() {
        this.numberOfInstances--;
    }
}
