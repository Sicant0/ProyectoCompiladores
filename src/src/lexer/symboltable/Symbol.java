package lexer.symboltable;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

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
    private List<String> referenciaLambda;
    private List<String> parametrosRealesLambda;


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
        this.type = "int";
        this.use = "var";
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
        this.type = null;
    }

    private Symbol (String lexeme, Float numericValue, String stringValue, int numberOfInstances, String type, String use, String tipoDevuelto, String tipoPasaje, List<String>parametrosFunc, List<String>referenciaLambda, List<String>parametrosRealesLambda) {
        this.lexeme = lexeme;
        this.numericValue = numericValue;
        this.stringValue = stringValue;
        this.numberOfInstances = numberOfInstances;
        this.type = type;
        this.use = use;
        this.tipoDevuelto = tipoDevuelto;
        this.tipoPasaje = tipoPasaje;
        this.parametrosFunc = parametrosFunc;
        this.referenciaLambda = referenciaLambda;
        this.parametrosRealesLambda = parametrosRealesLambda;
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

    public String getType() {
        if (type == null){
            return null;
        } else {
        return type;
    }}

    /*public String getReferenciaLambda() {
        if (referenciaLambda != null) {
            if (!referenciaLambda.isEmpty()) {
                //System.out.println("No esta vacio, remuevo el nombre que deberia estar aca");
                return referenciaLambda.removeFirst();
            } else {
                //System.out.println("Esta vacio, no se porque");
                return null;
            }
        } else {
            //System.out.println("Directamente es null la lista de referencias");
            return null;
        }
    }*/

    public String getReferenciaLambda(){
        if (referenciaLambda != null) {
            if (!referenciaLambda.isEmpty()) {
                //System.out.println("No esta vacio, remuevo el nombre que deberia estar aca");
                return referenciaLambda.getFirst();
            } else {
                //System.out.println("Esta vacio, no se porque");
                return null;
            }
        } else {
            //System.out.println("Directamente es null la lista de referencias");
            return null;
        }
    }
    
    public String removeReferenciaLambda(){
        if (referenciaLambda != null) {
            return referenciaLambda.removeFirst();
        } else {
            return null;
        }
    }

    public String getParameterRealLambda() {
        if (parametrosRealesLambda != null) {
            if (!parametrosRealesLambda.isEmpty()) {
                //System.out.println("No esta vacio, remuevo el nombre que deberia estar aca");
                return parametrosRealesLambda.removeFirst();
            } else {
                //System.out.println("Esta vacio, no se porque");
                return null;
            }
        } else {
            //System.out.println("Directamente es null la lista referencias a los parametros reales de la lambda");
            return null;
        }
    }

    public Symbol getCopy() {
        List<String> copiaParametros =
                (parametrosFunc == null) ? new ArrayList<>() : new ArrayList<>(parametrosFunc);

        List<String> copiaReferencias =
                (referenciaLambda == null) ? new ArrayList<>() : new ArrayList<>(referenciaLambda);

        List<String> copiaParametrosRealesLambda =
                (referenciaLambda == null) ? new ArrayList<>() : new ArrayList<>(parametrosRealesLambda);

        return new Symbol(lexeme, numericValue, stringValue, numberOfInstances, type, use, tipoDevuelto, tipoPasaje, copiaParametros, copiaReferencias, copiaParametrosRealesLambda);
    }

    // Setters
    public void setTipoPasaje (String tipoPasaje) {
        this.tipoPasaje = tipoPasaje;
    }

    public void setTipoDevuelto(String tipoDevuelto) {
        this.tipoDevuelto = tipoDevuelto;
    }

    public void setReferenciaLambda(String referenciaLambda) {
        /*if (referenciaLambda == null) {
            System.out.println("Aca llega null aunque por fuera es distinto de null");
        } else {
            System.out.println("Aca llega distinto de null, es " + referenciaLambda);
        }*/

        if (this.referenciaLambda == null){
            this.referenciaLambda = new ArrayList<>();
            this.referenciaLambda.add(referenciaLambda);
        } else {
            this.referenciaLambda.add(referenciaLambda);
        }
    }

    public void setLexeme(String lexeme) {
        this.lexeme = lexeme;
    }

    // Otros
    public void addParameter(String parameter) {
        this.parametrosFunc.add(parameter);
    }

    //esto agrega un param real que debe darse a una funcion lambda, y se aloja en un parametro formal de tipo lambda
    public void addParameterRealLambda(String parameter) {
        if (this.parametrosRealesLambda == null) {
            this.parametrosRealesLambda = new ArrayList<>();
        }
        //System.out.println("Llega este parametro real que debe darse a lambda: " + parameter);
        this.parametrosRealesLambda.add(parameter);
    }

    public List<String> getListReferenciaLambda(){
        /*if (referenciaLambda == null) {
            System.out.println("Esta vacia la lista de referencias a lambda de este simbolo: " + this.lexeme);
        } else {
            System.out.println("No esta vacia, la devuelvo");
        }*/
        return new ArrayList<>(this.referenciaLambda);
    }

    public List<String> getListaRealParamsLambda(){
        return new ArrayList<>(this.parametrosRealesLambda);
    }

    public String getTipoDevuelto() {
        return tipoDevuelto;
    }
}
