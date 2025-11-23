import lexer.symboltable.Symbol;
import lexer.symboltable.SymbolTable;

import java.util.*;

public class CodeGenerator {
    public SymbolTable st;
    public List<String> polacaInversa;
    public HashMap<String, String> tablaRenombres;
    public Stack<String> operandos = new Stack<>();
    public List<String> registerNames;
    public StringBuilder codeSegment;
    public StringBuilder dataSegment;
    public String currentComparisonOperator;
    public RegisterManager registerManager;
    public int counterAuxVariables;
    public int counterConstInt;
    public int counterConstFloat;

    public CodeGenerator(SymbolTable tablaSimbolos, List<String> polacaInversa) {
        this.st = tablaSimbolos;
        this.polacaInversa = polacaInversa;
        this.codeSegment = new StringBuilder();
        this.dataSegment = new StringBuilder();
        this.registerNames = new ArrayList<>(Arrays.asList("EAX", "ECX", "EDX", "EBX"));
        this.registerManager = new RegisterManager();
        this.counterAuxVariables = this.counterConstFloat = this.counterConstInt = 0;
        this.tablaRenombres = new HashMap<>();
    }

    /*// codigo_label   codigo_polaca
    public void generarLabelErrorOverflow(){
        codeSegment.append("error_overflow:").append(":\n");
        //codigo que imprime por pantalla error de overflow, y termina ejecucion
        codeSegment.append("invoke ExitProcess, 0"),append("\n");
    }

    public void generarLabelDivisionCero(){
        codeSegment.append("error_div_cero:").append(":\n");
        //codigo que imprime por pantalla error de division por cero, y termina ejecucion
    }*/

    //esta funcion se encarga de generar el codigo final en el archivo .ASM
    public void generacionCodigo(){
        //generarLabelErrorOverflow();
        //generarLabelDivisionCero();
        codeSegment.append(".CODE").append("\n");
        for(String parte :  polacaInversa){
            determineOperation(parte);
        }
        dumpTablaSimboloContent();
        //esto es SOLO DE TESTING
        System.out.println(dataSegment.toString());
        System.out.println(codeSegment.toString());
    }


    public void dumpTablaSimboloContent() {
        codeSegment.append(".DATA").append("\n");
        Symbol simbolo;
        for (String key : st.getTable().keySet()) {
            simbolo = st.getSymbol(key);
            if (key.startsWith("int_const")){
                //debo declararlo como 16bits y obtener el valor entero y asignarlo
                dataSegment.append(key).append(" DW ").append(simbolo.getNumericValue().intValue()).append("\n");
            } else if (key.startsWith("fl_const")){
                //debo declararlo como 32bits y obtener el valor flotante y asignarlo
                dataSegment.append(key).append(" DD ").append(simbolo.getNumericValue()).append("\n");
            } else if (key.startsWith("@") || key.startsWith("_")){
                //es variable auxiliar o variable de usuario
                dataSegment.append(key).append(" DW ?").append("\n");
            }
        }
    }

    private void determineOperation(String parte){
        if (parte.startsWith("begin")) {
            //hay que insertar un TAG en el codigo indicando INICIO de funcion
            String nameFunc = parte.substring(parte.indexOf(" ") + 1);
            String nameFuncMASM;
            if (nameFunc.contains("@")){
                nameFuncMASM = nameFunc.replace("@", "").replace(":", "_");
            } else {
                nameFuncMASM = nameFunc.replace(":", "_");
            }
            codeSegment.append(nameFuncMASM).append(":\n");
        } else if (parte.startsWith("end")) {
            //hay que insertar una instruccion de tipo RET de assembler en el codigo
            codeSegment.append("RET\n");
        } else if (parte.startsWith("call")) {
            //hay que generar codigo de llamado de funcion
            String nameFunc = parte.substring(parte.indexOf(" ") + 1);
            Symbol symbol = st.getSymbol(nameFunc);
            String nameFuncMASM;
            if (symbol.getReferenciaLambda() == null){ //es un llamado normal
                String nombreFunc = symbol.getLexeme();
                nameFuncMASM = nombreFunc.replace(":", "_");
                codeSegment.append("CALL ").append(nameFuncMASM).append("\n");
            } else { //es un llamado a funcion lambdaa
                //DEBEMOS INSERTAR ASIGNACION DE PARAM_REAL SOBRE FORMAL DE LAMBDA, PARA ESO, EN CHECK_FUNC_CALL DE GRAMMAR, DEBEMOS AGREGAR EN UNA LISTA DEL SIMBOLO DE LA LAMBDA, EL PARAM_REAL SE BUSCA EN LA TABLA DE RENOMBRADO Y LISTO, SE AGREGAN INSTRUCCIONES, Y SE TERMINA EL PROBLEMA.
                String nombreFunc = symbol.getReferenciaLambda();
                nameFuncMASM = nombreFunc.replace("@", "").replace(":", "_");
                codeSegment.append("CALL ").append(nameFuncMASM).append("\n");
            }
        } else if (parte.startsWith("l")){
            //hay que agregar un label que divide el codigo
            String labelUppercase = parte.toUpperCase();
            codeSegment.append(labelUppercase).append(":\n");
        } else if (parte.equals("bi")) {
            //es un branch incondicional, debo generar un label con el numero que esta en el tope de la pila en este momento
            String posicionSalto = operandos.pop();
            codeSegment.append("JMP ").append("L").append(posicionSalto).append("\n");
        } else if (parte.equals("bf")) {
            //es un branch por false, en teoria, cualquier otra operacion de comparacion que se haya hecho, me guarda en un registro especial el resultado de esa comparacion en ASM
            String posicionSalto = operandos.pop();
            String instruccionSalto = getInstruccionSalto();
            codeSegment.append(instruccionSalto).append(" L").append(posicionSalto).append("\n");
        } else if (parte.startsWith("print")){
            //es una instruccion de print, aun no se como se implementa.
        } else if (parte.matches("\\d+")) {
            //es un numero solo, debo apilarlo en los operandos, sirve para ser consumido por bf o bi.
            operandos.push(parte);
        }else if ( (st.existSymbol(parte)) || (tablaRenombres.get(parte) != null)) {
            //es una constante o variable o variable auxiliar, incluyendo !RET_VALUE, apilar en la pila de operandos
            String nombreParte = tablaRenombres.get(parte);
            if (nombreParte == null) { //si esta en tabla de renombre, ignoro el nombre original y solo agrego a los operandos el nombre nuevo.
                if(parte.contains(":") || (parte.contains("!"))){
                    //es variable
                    parte = getRenamedVariable(parte);
                } else {
                    parte = getRenamedConstant(parte);
                }
            } else {
                parte = nombreParte;
            }
            //habiendo renombrado la parte o no, y habiendo convertido a float, o no, ya se agrega directamente a la pila de operandos.
            operandos.push(parte);
        } else {
            //si no cumple con ninguna de esas posibilidades, es un operador, y por tanto debo hacer operaciones
            //si no entiendo mal, todas las operaciones existentes cuentan con dos operandos, por tanto puedo unificar el desapilado de ambos operandos
            String upperOperand = operandos.pop();
            String lowerOperand = operandos.pop();
            if (parte.equals("+")){
                addOrSubOperation(upperOperand, lowerOperand, "ADD");
            } else if (parte.equals("-")){
                addOrSubOperation(upperOperand, lowerOperand, "SUB");
            } else if (parte.equals("*")){

            } else if (parte.equals("/")){

            } else {
                //es una operacion de asignacion
                assignmentOperation(upperOperand, lowerOperand);
            }
        }
    }

    private String getInstruccionSalto() {
        if (currentComparisonOperator.equals(">")){
            return "JG";
        } else if (currentComparisonOperator.equals("<")){
            return "JL";
        } else if (currentComparisonOperator.equals(">=")){
            return "JGE";
        } else if (currentComparisonOperator.equals("<=")){
            return "JLE";
        } else if (currentComparisonOperator.equals("==")){
            return "JE";
        } else {
            //es "=!"
            return "JNE";
        }
    }

    //LUEGO EN EL IF GRANDE, tengo q hacer doble condicion de si esta en la tabla de simbolos o en la tabla de renombre, y distinguir entre los dos.
    private String getRenamedVariable(String originalName){
        //PRIMERO DISTINGO ENTRE !RET_VALUE:F1, y VAR1:F1:ETC
        //LUEGO OBTENGO COPIA DE ESTE, CONFORMO NUEVO NOMBRE, OBTENGO COPIA DEL ORIGINAL, CAMBIO LEXEMA DE LA COPIA, AGREGO COPIA, ELIMINO ORIGINAL, Y AGREGO PAR <ORIGINAL, COPIA> en la tablaRenombre
        String renamedVariable;
        StringBuilder renamedVariableBuilder = new StringBuilder();
        Symbol copyOfOriginalSymbol = (st.getSymbol(originalName)).getCopy();
        if (originalName.contains("!")) {
            //la variable es RET_VALUE
            renamedVariable = originalName.replace("!", "").replace(":", "_");
        } else if (originalName.contains("@")) {
            //es param formal de una lambda
            renamedVariable = originalName.replace("@", "").replace(":", "_");
        } else {
            //la variable es normal
            renamedVariable = originalName.replace(":", "_");
        }
        String renamedVariableLowercase = renamedVariable.toLowerCase();
        renamedVariableBuilder.append("_").append(renamedVariableLowercase);
        copyOfOriginalSymbol.setLexeme(renamedVariableBuilder.toString());
        //elimino el simbolo original
        st.deleteSymbol(originalName);
        //agrego el simbolo nuevo
        st.putSymbol(renamedVariableBuilder.toString(), copyOfOriginalSymbol);
        //agrego los pares <nombreViejo, nombreNuevo> a la tabla de renombre
        tablaRenombres.put(originalName, renamedVariableBuilder.toString());
        return renamedVariableBuilder.toString();
    }

    private String getRenamedConstant(String originalName){
        //PRIMERO DISTINGO ENTRE CONST_INT, y FLOAT_CONST
        //LUEGO OBTENGO COPIA DE ESTE, CONFORMO NUEVO NOMBRE, OBTENGO COPIA DEL ORIGINAL, CAMBIO LEXEMA DE LA COPIA, AGREGO COPIA, ELIMINO ORIGINAL, Y AGREGO PAR <ORIGINAL, COPIA> en la tablaRenombre
        String renamedConstant;
        Symbol copyOfOriginalSymbol = (st.getSymbol(originalName)).getCopy();
        if(originalName.contains("I")){
            renamedConstant = "int_const" + counterConstInt;
            counterConstInt++;
            copyOfOriginalSymbol.setLexeme(renamedConstant);
        } else {
            renamedConstant = "fl_const" + counterConstFloat;
            counterConstFloat++;
            copyOfOriginalSymbol.setLexeme(renamedConstant);
        }
        //elimino el simbolo original
        st.deleteSymbol(originalName);
        //agrego el simbolo nuevo
        st.putSymbol(renamedConstant, copyOfOriginalSymbol);
        //agrego los pares <nombreViejo, nombreNuevo> a la tabla de renombre
        tablaRenombres.put(originalName, renamedConstant);
        return renamedConstant;
    }

    private String getNewAuxVar(){
        String auxVar = "@AUX" + counterAuxVariables;
        st.putSymbol(auxVar, new Symbol(auxVar)); //la agrega a la tabla de simbolos, como corresponde
        counterAuxVariables++;
        return auxVar;
    }

    private String getConvertedFloat(String varFloat){
        String newAuxVar = getNewAuxVar();
        codeSegment.append("FLD ").append(varFloat).append("\n"); //agrego al tope de la pila la const_float
        codeSegment.append("FLD ST(0)").append("\n"); //agrega el float nuevamente a la pila [ST(0), ST(1)]
        codeSegment.append("FRNDINT").append("\n"); //redondea el float original (ST(0))
        codeSegment.append("FCOMIP ST(0), ST(1)").append("\n"); //compara el float redondeado con el original
        codeSegment.append("JNE error_perdida_info");
        codeSegment.append("FISTP ").append(newAuxVar).append("\n"); //conversion real de float a entero
        codeSegment.append("FSTP ST(0)").append("\n");
        return newAuxVar;
    }

    String getAuxVarConvertedIfFloatOperand(String operand){
        if (operand.startsWith("fl_const")){
            return getConvertedFloat(operand);
        } else {
            return null;
        }
    }

    //Sirve tanto suma como resta, MASMOperator puede ser "SUB" o "ADD", debe mandarse desde el IF de arriba
    private void addOrSubOperation(String upperOperand, String lowerOperand, String MASMOperator) {
        String auxVarFloatUpper = getAuxVarConvertedIfFloatOperand(upperOperand);
        String auxVarFloatLower = getAuxVarConvertedIfFloatOperand(lowerOperand);

        //CARGAR LOWER_OPERAND EN AX
        //chequeo si debo agregar variable convertida o no
        if (auxVarFloatLower != null){
            codeSegment.append("MOV AX").append(", ").append(auxVarFloatLower).append("\n");
        } else {
            codeSegment.append("MOV AX").append(", ").append(lowerOperand).append("\n");
        }

        //REALIZAR OPERACION CON AX Y UPPER_OPERAND
        //chequeo si debo usar la variable convertida o no
        if (auxVarFloatUpper != null){
            codeSegment.append(MASMOperator).append(" AX").append(", ").append(auxVarFloatUpper).append("\n");
        } else {
            codeSegment.append(MASMOperator).append(" AX").append(", ").append(upperOperand).append("\n");
        }

        //GUARDAR RESULTADO EN VARIABLE AUXILIAR, Y CARGAR VARAUX EN PILA DE OPERANDOS
        String newVarAux =  getNewAuxVar();
        codeSegment.append("MOV ").append(newVarAux).append(", ").append("AX").append("\n");
        operandos.push(newVarAux);
    }

    private void divOperation(String upperOperand, String lowerOperand){ //al lower le tengo q restar el upper
        //aca ya llegan los operandos en formato entero, asi que me despreocupo de hacer cualquier tipo de conversion
        String newVarAux = getNewAuxVar();
        if (!lowerOperand.startsWith("@")){
            codeSegment.append("CMP _").append(lowerOperand).append(", 0").append("\n"); //pregunto si el divisor es cero
            codeSegment.append("JE error_div_cero").append("\n"); //CREAR ESTE CODIGO DONDE TERMINA LA EJECUCION DEL PROGRAMA, TIRANDO POR PANTALLA QUE HUBO DIVISION POR ZERO.
            codeSegment.append("MOV EAX").append(", _").append(lowerOperand).append("\n"); //en teoria, debo agregarle ese "_" adelante
        } else {
            codeSegment.append("CMP ").append(lowerOperand).append(", 0").append("\n"); //pregunto si el divisor es cero
            codeSegment.append("JE error_div_cero").append("\n"); //CREAR ESTE CODIGO DONDE TERMINA LA EJECUCION DEL PROGRAMA, TIRANDO POR PANTALLA QUE HUBO DIVISION POR ZERO.
            codeSegment.append("MOV EAX").append(", _").append(lowerOperand).append("\n"); //en teoria, debo agregarle ese "_" adelante
        }
        if (upperOperand.startsWith("@")){
            codeSegment.append("IDIV EAX").append(", ").append(upperOperand).append("\n");
        } else {
            codeSegment.append("IDIV EAX").append(", _").append(upperOperand).append("\n");
        }
        //FALTAN CONTROLES DE OVERFLOW ACAAAA!!!!
        codeSegment.append("MOV ").append(newVarAux).append(", ").append("EAX").append("\n");
        operandos.push(newVarAux);
    }

    private void mulOperation(String upperOperand, String lowerOperand){
        //aca ya llegan los operandos en formato entero, asi que me despreocupo de hacer cualquier tipo de conversion
        String newVarAux = getNewAuxVar();
        if (!lowerOperand.startsWith("@")){
            codeSegment.append("MOV EAX").append(", _").append(lowerOperand).append("\n"); //en teoria, debo agregarle ese "_" adelante
        } else {
            codeSegment.append("MOV EAX").append(", _").append(lowerOperand).append("\n"); //en teoria, debo agregarle ese "_" adelante
        }
        if (upperOperand.startsWith("@")){
            codeSegment.append("IMUL EAX").append(", ").append(upperOperand).append("\n");
        } else {
            codeSegment.append("IMUL EAX").append(", _").append(upperOperand).append("\n");
        }
        //FALTAN CONTROLES DE OVERFLOW ACAAAA!!!!
        codeSegment.append("JO error_overflow").append("\n");
        codeSegment.append("JC error_overflow").append("\n");
        codeSegment.append("MOV ").append(newVarAux).append(", ").append("EAX").append("\n");
        operandos.push(newVarAux);
    }

    private void assignmentOperation(String upperOperand, String lowerOperand){
        //aca el upper operand puede ser int_const, float_const, @AUX, o una variable normal
        //el lower operand solo puede ser una variable declarada por usuario
        String convFloatConstName = getAuxVarConvertedIfFloatOperand(upperOperand);
        if (convFloatConstName != null){
            //era una constante flotante
            codeSegment.append("MOV AX, ").append(convFloatConstName).append("\n");
        } else {
            //es una int_const, variable auxiliar o variable de usuario
            codeSegment.append("MOV AX, ").append(upperOperand).append("\n");
        }
        //hago la operacion de asignacion sobre el lowerOperand
        codeSegment.append("MOV ").append(lowerOperand).append(", AX").append("\n");
    }

    //FALTA CHECKS DE CONSTANTES FLOTANTES A ENTERAS, CHECK DE OVERFLOW, Y CREO Q NADA MAS
    /*private void addOperation(String upperOperand, String lowerOperand) {
        int situation = determineSituationRegisters(lowerOperand, upperOperand, false);
        if (situation == 1){
            Symbol varUpper = st.getSymbol(upperOperand);
            Symbol varLower = st.getSymbol(lowerOperand);
            if (!varUpper.getType().equals("int")) {
                if(!varLower.getType().equals("int")) {
                    //debo convertir ambas a flotante
                } else {
                    //debo convertir solo la primera a flotante
                }
            } else {
                if(!varLower.getType().equals("int")) {
                    //debo convertir solo la segunda a flotante
                } else {
                    //no debo convertir ninguna a flotante
                    String register = registerManager.getAvailableRegister();
                    int intValue1 = 0; int intValue2 = 0;
                    if (varUpper.getLexeme().contains("I")) {
                        intValue1 = varUpper.getNumericValue().intValue();
                        if (varLower.getLexeme().contains("I")){
                            //ambas son constantes
                            intValue2 =  varLower.getNumericValue().intValue();
                        } else {
                            //solo la primera es constante
                        }
                    } else {
                        if (varLower.getLexeme().contains("I")){
                            //solo la segunda es constante
                            intValue2 =  varLower.getNumericValue().intValue();
                        } else {
                            //ninguna es constante
                            //HAY QUE HACER UN IF PARA CHEQUER SI NO HAY REGISTROS DISPONIBLESSSSSSS
                            codeSegment.append("MOV ").append(register).append(", _").append(lowerOperand).append("\n"); //en teoria, debo agregarle ese "_" adelante
                            codeSegment.append("ADD ").append(register).append(", _").append(upperOperand).append("\n");
                        }
                    }
                }
            }
        } else if (situation == 2) {
            Symbol var = st.getSymbol(upperOperand);
            if (!var.getType().equals("int")){
                //debo convertir la variable a entero
            } else {
                //tanto la variable como el registro son enteros, solo genero las operaciones
                codeSegment.append("ADD ").append(lowerOperand).append(", _").append(upperOperand).append("\n");
            }
        } else if (situation == 3){
            codeSegment.append("ADD ").append(lowerOperand).append(", _").append(upperOperand).append("\n");
            registerManager.freeRegister(upperOperand); //libero el de arriba
        } else {
            //el upper es registro, el lower es variable
            Symbol var = st.getSymbol(lowerOperand);
            if (!var.getType().equals("int")) {
                //debo hacer conversiones
            } else {
                codeSegment.append("ADD ").append(upperOperand).append(", _").append(lowerOperand).append("\n");
            }
        }
    }

    //FALTAN CHECKS DE CONSTANTES FLOTANTES A ENTERAS, CHECK DE OVERFLOW, Y CREO Q NADA MAS
    private void substractOperation(String upperOperand, String lowerOperand) {
        int situation = determineSituationRegisters(lowerOperand, upperOperand, true);
        if (situation == 1){
            Symbol var1 = st.getSymbol(upperOperand);
            Symbol var2 = st.getSymbol(lowerOperand);
            if (!var1.getType().equals("int")) {
                if(!var2.getType().equals("int")) {
                    //debo convertir ambas a flotante
                } else {
                    //debo convertir solo la primera a flotante
                }
            } else {
                if(!var2.getType().equals("int")) {
                    //debo convertir solo la segunda a flotante
                } else {
                    //no debo convertir ninguna a flotante, al lower se le resta el upper
                    String register = registerManager.getAvailableRegister();
                    //HAY QUE HACER UN IF PARA CHEQUER SI NO HAY REGISTROS DISPONIBLESSSSSSS
                    codeSegment.append("MOV ").append(register).append(", _").append(lowerOperand).append("\n"); //en teoria, debo agregarle ese "_" adelante
                    codeSegment.append("SUB ").append(register).append(", _").append(upperOperand).append("\n");
                }
            }
        } else if (situation == 2) {
            Symbol var = st.getSymbol(upperOperand);
            if (!var.getType().equals("int")){
                //debo convertir la variable a entero
            } else {
                //tanto la variable como el registro son enteros, solo genero las operaciones.
                codeSegment.append("SUB ").append(lowerOperand).append(", _").append(upperOperand).append("\n");
            }
        } else if (situation == 3){
            codeSegment.append("SUB ").append(lowerOperand).append(", _").append(upperOperand).append("\n");
            registerManager.freeRegister(upperOperand); //libero el de arriba
        } else {
            //el upper es registro, el lower es variable
            Symbol var = st.getSymbol(lowerOperand);
            if (!var.getType().equals("int")) {
                //debo hacer conversiones
            } else {
                codeSegment.append("SUB ").append(lowerOperand).append(", _").append(upperOperand).append("\n");
            }
        }
    }

    private boolean isRegister(String nameOperand){
        return (registerNames.contains(nameOperand));
    }

    //1: ambos variables; 2: [var, registro]; 3: [registro, registro]; 4. [registro variable] y operacion es conmutativa; 5. [registro variable] y operacion no es conmutativa
    private int determineSituationRegisters(String upperOperand,  String lowerOperand, boolean isCommutative){
        if (st.existSymbol(upperOperand)) {
            if (st.existSymbol(lowerOperand)) {
                //ambas son variables, situacion 1
                return 1;
            } else {
                //el de arriba es variable, el segundo es registro
                return 2;
            }
        } else {
            //el de arriba es registro
            if (st.existSymbol(lowerOperand)) {
                //el de abajo es variable
                if (isCommutative){
                    return 4;
                } else {
                    return 5;
                }
            } else {
                //ambos son registros
                return 3;
            }
        }
    }*/
}
