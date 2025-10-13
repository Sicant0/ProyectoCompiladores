package lexer.symboltable;

public class Symbol {
    private String lexeme;
    private Float numericValue;
    private String stringValue;
    private int numberOfInstances;
    //constructors
    public Symbol(String lexeme) {
        //constructor para variables, funciones, etc.
        this.lexeme = lexeme;
        this.numericValue = null;
        this.stringValue = null;
        this.numberOfInstances = 1;
    }

    public Symbol(String lexeme, String stringValue, Float numericValue) {
        //constructor para cadenas multilinea y constantes
        this.lexeme = lexeme;
        this.stringValue = stringValue;
        this.numericValue = numericValue;
        this.numberOfInstances = 1;
    }

    //getters
    public String getLexeme() {
        return lexeme;
    }

    public Float getNumericValue(){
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
