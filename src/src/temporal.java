import lexer.symboltable.Symbol;
import lexer.symboltable.SymbolTable;
import lexer.token.Token;

import java.util.Stack;

public class temporal {
    public Stack<String> pilaExec = new Stack<>();
    public SymbolTable st;

    // SIEMPRE SE RECIBEN LOS NOMBRE DE VARIABLES, FUNCIONES, PARAMETROS "PELADOS" SIN NAME MANGLING

    //FUNCIÓN QUE SE EJECUTA AL DECLARAR VARIABLES (PREGUNTA: deberia retornar algo?)
    void manageNameMangling(Token variable){ //namemangling de variables normales
        //antes, debo eliminar la variable de la tabla de simbolos
        st.deleteSymbol(variable.getLexeme());
        //ahora chequeo que la variable que se esta declarando no este declarada en el mismo ambito
        if (getLocalVariable(variable) != null){
            //no existe la variable al alcance, debo crearla en el ambito actual
            StringBuilder variableInCurrentScope = new StringBuilder(variable.getLexeme() + ":" + pilaExec.peek());
            st.putSymbol(variableInCurrentScope.toString(), new Symbol(variableInCurrentScope.toString(), "variable")); //CHECK SI ESTO ESTA BIEEEN
            variable.setLexeme(variableInCurrentScope.toString()); //corrige el lexema del token, para que se pueda seguir utilizando en la gramatica
        };
    }

    // FUNCIÓN QUE SE EJECUTA AL DECLARAR FUNCIÓN (primer branch de la función)
    void addScopeToStack(Token funcion){
        // En el primer branch, en func_init, se agrega el nombre de la función (ahora con name mangling) a la pila
        String latestScope = pilaExec.peek();
        StringBuilder newScope =  new StringBuilder(funcion.getLexeme() + ":" + latestScope);
        pilaExec.push(newScope.toString());
        // Eliminar el identificador del identificador solo, crear la funcion (ahora con name mangling, uso y retorno)
        st.deleteSymbol(funcion.getLexeme());
        //agrego la funcion con namemangling correcto a la tabla de simbolo
        st.putSymbol(newScope.toString(), new Symbol(newScope.toString(), "funcion"));
        //le cambio el lexeme al token, para que sea valido de ahi en adelante
        funcion.setLexeme(newScope.toString());
    }

    // FUNCIÓN QUE SE EJECUTA AL DECLARAR FUNCION (segundo branch de la función)
    void deleteScopeFromStack(){
        // En el segundo brancha, en func_final, se elimina el nombre de la función de la pila
        pilaExec.pop();
    }

    // ESTA FUNCION RETORNA EL NOMBRE DE LA VARIABLE LOCAL, PERO CON SU NOMBRE COMPLETO (CON NAME MANGLING) SI EXISTE, SINO DEVUELVE NULL
    String getLocalVariable(Token variable){
        String variableName = variable.getLexeme();
        String latestScope = pilaExec.peek(); //obtengo el ultimo ambito con sus respectivos ámbitos superiores
        StringBuilder nameMangledVariable = new StringBuilder(variableName + ":" + latestScope);
        if (st.existSymbol(nameMangledVariable.toString())){
            return nameMangledVariable.toString();
        } else {
            return null;
        }
    }

    // ESTA FUNCION RETORNA EL NOMBRE DE LA VARIABLE CON PREFIJADO BUSCADA, PERO CON SU NOMBRE COMPLETO (CON NAME MANGLING) SI EXISTE, SINO DEVUELVE NULL
    String getVariableAtScopePrefixed(Token variable){
        String variableName = variable.getLexeme();
        String latestScope = pilaExec.peek(); //obtengo el ultimo ambito con sus respectivos ámbitos superiores
        String prefix = variableName.substring(0, variableName.indexOf("."));
        String bareVariableName = variableName.substring(variableName.indexOf(".")+1);
        String[] parts = latestScope.split(":"); //divido por partes los ambitos
        //ciclo por los ambitos superiores del scope actual para ver si se encuentra
        for(int i=0; i<parts.length; i++){
            if (parts[i].equals(prefix)){ //el prefijo esta dentro del ambito alcanzable
                //for anidado para generar la variable namemangled
                StringBuilder nameMangledVariable = new StringBuilder(bareVariableName);
                for (int j=i; j<parts.length; j++){
                    // Los ámbitos del name mangling son los correspondientes a donde la variable se define, NO donde se usa
                    nameMangledVariable.append(":" + parts[j]);
                }
                //chequea si la variable con name mangle existe en el ambito donde debe buscarla
                if(st.existSymbol(nameMangledVariable.toString())){
                    return nameMangledVariable.toString();
                } else {
                    return null;
                }
            }
        }
        return null;
    }

    //agrega el parametro formal nuevo (SIRVE PARA DEF_PARAM Y LAMBDA_PARAM)
    String addDefaultFormalParameter(Token formalParameter, String tipoParametro){
        //deberia eliminarse el parametro formal de la tabla de simbolos
        st.deleteSymbol(formalParameter.getLexeme());
        //ahora debo agregarlo a la tabla de simbolos, ya tengo el ambito dado el scope, asi que hago lo que tengo que hacer
        String latestScope = pilaExec.peek(); //obtengo el ultimo ambito con sus respectivos ámbitos superiores
        StringBuilder nameMangledFormalParameter =  new StringBuilder(formalParameter.getLexeme() + ":" + latestScope);
        //lo agrego en la tabla de simbolos
        if (tipoParametro.equals("def")){
            st.putSymbol(nameMangledFormalParameter.toString(),  new Symbol(nameMangledFormalParameter.toString(), "int", "parametro_formal", "cv")); //que exista otro constructor para parametro formal default
        } else {
            st.putSymbol(nameMangledFormalParameter.toString(),  new Symbol(nameMangledFormalParameter.toString(), "lambda", "parametro_formal", "cv")); //que exista otro constructor para parametro formal default
        }
        formalParameter.setLexeme(nameMangledFormalParameter.toString()); //corrige el lexeme del token, asi se puede seguir utilizando en el resto de la gramatica
        return  nameMangledFormalParameter.toString(); //NO SE SI DEVOLVERLO O NO? CONSULTAR
    }

    //se ejecuta para cvr param, le cambia el tipo de pasaje de parametros de cv a cvr
    void changeParameterSemantic(Token formalParameter){
        //EL PARAMETRO FORMAL DE TIPO DEF YA EXISTE, SOLO DEBO CAMBIARLE EL TIPO DE PASAJE DE PARAMETRO DE DEFAULT A CVR (DEBERIAMOS CREAR UN CONSTRUCTOR DEFAULT PARA PARAMETROS FORMALES)
        Symbol formalParam = st.getSymbol(formalParameter.getLexeme());
        formalParam.setTipoPasaje("cvr");
    }
}
