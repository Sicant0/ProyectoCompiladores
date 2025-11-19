package lexer.symboltable;

import java.util.ArrayList;
import java.util.List;

public class Symbol {
    private String lexeme;
    private Float numericValue;
    private String stringValue;
    private int numberOfInstances;
    private String type;
    private String use;
    //atributos solo para funciones y/o parametros
    private String tipoDevuelto;
    private String tipoPasaje;
    private List<String> parametrosFunc;
    private String referenciaLambda;


    // Constructores

    // Constructor para parámetros
    public Symbol (String lexeme, String type, String use, String tipoPasaje) {
        this.lexeme = lexeme;
        this.type = type;
        this.use = use;
        this.tipoPasaje = tipoPasaje;
    }

    // Constructor para identificadores (sin saber que son aún)
    public Symbol (String lexeme) {
        this.lexeme = lexeme;
        this.numericValue = null;
        this.stringValue = null;
        this.numberOfInstances = 1;
    }

    // Constructor para cadenas multilinea y constantes
    public Symbol (String lexeme, String stringValue, Float numericValue) {
        this.lexeme = lexeme;
        this.stringValue = stringValue;
        this.numericValue = numericValue;
        this.numberOfInstances = 1;
        if (stringValue != null) {
            this.type = "string";
        }
        if (numericValue != null) {
            String num = numericValue.toString();
            if (num.contains("F")) {
                this.type = "float";
            } else if (num.contains("I")) {
                this.type = "int";
            }
        }
    }

    // Constructor para funciones
    public Symbol (String lexeme, String use) {
        this.lexeme = lexeme;
        this.use = use;
        this.tipoDevuelto = "int";
        this.parametrosFunc = new ArrayList<>();
    }

    // Getters
    public String getLexeme() {
        return lexeme;
    }

    public String getUse() {
        return use;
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

    public List<String> getParametersFunc() {
        return parametrosFunc;
    }

    public String getTipoPasaje() {
        return tipoPasaje;
    }

    public String getType() {return type;}

    public String getReferenciaLambda() {return referenciaLambda;}

    // Setters
    public void setTipoPasaje (String tipoPasaje) {
        this.tipoPasaje = tipoPasaje;
    }

    public void setTipoDevuelto(String tipoDevuelto) {
        this.tipoDevuelto = tipoDevuelto;
    }

    public void setReferenciaLambda(String referenciaLambda) {
        this.referenciaLambda = referenciaLambda;
    }

    // Otros
    public void addParameter(String parameter) {
        this.parametrosFunc.add(parameter);
    }
}
