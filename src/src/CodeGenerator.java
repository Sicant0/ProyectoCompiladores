import lexer.symboltable.Symbol;
import lexer.symboltable.SymbolTable;

import java.util.*;

public class CodeGenerator {
    public SymbolTable st;
    public List<String> polacaInversa;
    public HashMap<String, String> tablaRenombres;
    public Stack<String> operandos;
    public List<String> registerNames;
    public StringBuilder codeSegment;
    public StringBuilder dataSegment;
    public StringBuilder mainSegment;
    public StringBuilder functionSegment;
    public StringBuilder headerSegment;
    public RegisterManager registerManager;
    public int counterAuxVariables;
    public int counterConstInt;
    public int counterConstFloat;
    public HashMap<String, StringBuilder> funcRecord;
    public Stack<String> stackFunc;
    public List<String> listaComparadores = new ArrayList<>(Arrays.asList("<", ">", "<=", ">=", "=!", "=="));

    public CodeGenerator(SymbolTable tablaSimbolos, List<String> polacaInversa) {
        this.st = tablaSimbolos;
        this.polacaInversa = polacaInversa;
        this.codeSegment = new StringBuilder(".CODE\nstart:\n");
        this.dataSegment = new StringBuilder(".DATA\n");
        this.headerSegment = new StringBuilder();
        headerSegment.append(".386\n")
                .append(".MODEL flat, stdcall\n")
                .append("option casemap:none\n\n")
                .append("include \\masm32\\include\\masm32rt.inc\n")
                .append("includelib \\masm32\\lib\\kernel32.lib\n")
                .append("includelib \\masm32\\lib\\masm32.lib\n");
        this.functionSegment = new StringBuilder();
        this.mainSegment = new StringBuilder();
        this.registerNames = new ArrayList<>(Arrays.asList("EAX", "ECX", "EDX", "EBX"));
        this.registerManager = new RegisterManager();
        this.counterAuxVariables = this.counterConstFloat = this.counterConstInt = 0;
        this.tablaRenombres = new HashMap<>();
        this.stackFunc = new Stack<>();
        this.funcRecord = new HashMap<>();
        this.operandos = new Stack<>();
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
        //agrego antes las rutinas de error que tratamos en el segmento de funciones
        generateErrorRoutines();
        for(String parte :  polacaInversa){
            determineOperation(parte);
        }
        dumpTablaSimboloContent();
        //esto es SOLO DE TESTING
        System.out.println(""); //solo para separarlo de la polaca
        System.out.println(headerSegment.toString());
        System.out.println(dataSegment.toString());
        mainSegment.append("invoke ExitProcess, 0\n");
        codeSegment.append(mainSegment).append("\n");
        codeSegment.append(functionSegment.toString());
        codeSegment.append("END start\n");
        System.out.println(codeSegment);
    }

    public void dumpTablaSimboloContent() {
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
                if (simbolo.getType() == null || simbolo.getType().equals("int")){
                    dataSegment.append(key).append(" DW ?").append("\n");
                }
            }
        }
    }

    private void determineOperation(String parte){
        StringBuilder currentSegment = obtainCurrentSegment();
        if (parte.startsWith("begin")) {
            generateBeginOfFunc(parte);
        } else if (parte.startsWith("end")) {
            //hay que insertar una instruccion de tipo RET de assembler en el codigo de la funcion actual
            generateEndOfFunc();
        } else if (parte.startsWith("call")) {
            //hay que generar codigo de llamado de funcion
            String nameFunc = parte.substring(parte.indexOf(" ") + 1);
            Symbol symbol = st.getSymbol(nameFunc);
            String nameFuncMASM;
            if (symbol.getReferenciaLambda() == null){ //es un llamado normal
                String nombreFunc = symbol.getLexeme();
                nameFuncMASM = nombreFunc.replace(":", "_");
                currentSegment.append("CALL ").append(nameFuncMASM.toLowerCase()).append("\n");
            } else { //es un llamado a funcion lambdaa
                //DEBEMOS INSERTAR ASIGNACION DE PARAM_REAL SOBRE FORMAL DE LAMBDA, PARA ESO, EN CHECK_FUNC_CALL DE GRAMMAR, DEBEMOS AGREGAR EN UNA LISTA DEL SIMBOLO DE LA LAMBDA, EL PARAM_REAL SE BUSCA EN LA TABLA DE RENOMBRADO Y LISTO, SE AGREGAN INSTRUCCIONES, Y SE TERMINA EL PROBLEMA.
                String nombreFunc = symbol.getReferenciaLambda();
                nameFuncMASM = nombreFunc.replace("@", "").replace(":", "_");
                currentSegment.append("CALL ").append(nameFuncMASM).append("\n");
            }
        } else if (parte.startsWith("l")){
            //hay que agregar un label que divide el codigo
            String labelUppercase = parte.toUpperCase();
            currentSegment.append(labelUppercase).append(":\n");
        } else if (parte.equals("bi")) {
            //es un branch incondicional, debo generar un label con el numero que esta en el tope de la pila en este momento
            String posicionSalto = operandos.pop();
            currentSegment.append("JMP ").append("L").append(posicionSalto).append("\n");
        } else if (parte.equals("bf")) {
            generateFalseIfJump(currentSegment);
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
        } else if (listaComparadores.contains(parte)) {
            operandos.add(parte);}
        else {
            //si no cumple con ninguna de esas posibilidades, es un operador, y por tanto debo hacer operaciones
            //si no entiendo mal, todas las operaciones existentes cuentan con dos operandos, por tanto puedo unificar el desapilado de ambos operandos
            String upperOperand = operandos.pop();
            String lowerOperand = operandos.pop();
            if (parte.equals("+")){
                addOrSubOperation(upperOperand, lowerOperand, "ADD", currentSegment);
            } else if (parte.equals("-")){
                addOrSubOperation(upperOperand, lowerOperand, "SUB", currentSegment);
            } else if (parte.equals("*")){
                mulOperation(upperOperand, lowerOperand, currentSegment);
            } else if (parte.equals("/")){
                divOperation(upperOperand, lowerOperand, currentSegment);
            } else {
                //es una operacion de asignacion
                assignmentOperation(upperOperand, lowerOperand, currentSegment);
            }
        }
    }

    private void generateBeginOfFunc(String funcCallLabel){
        //hay que insertar un TAG en el codigo indicando INICIO de funcion
        String nameFunc = funcCallLabel.substring(funcCallLabel.indexOf(" ") + 1); //nombre pelado de funcion
        String nameFuncMASM;
        //Aqui debajo normalizo el nombre de funcion; si tengo F1:F2:MAIN, quedaria f1_f2_,main
        if (nameFunc.contains("@")){
            nameFuncMASM = nameFunc.replace("@", "").replace(":", "_");
        } else {
            nameFuncMASM = nameFunc.replace(":", "_");
        }
        String nameFuncMASMLowercase = nameFuncMASM.toLowerCase();
        StringBuilder codigoFuncion = new StringBuilder();
        //AQUI CREO EL CODIGO DE LA FUNCION, CON LA ETIQUETA Y EL PROLOGO CORRECTO
        codigoFuncion.append(nameFuncMASMLowercase).append(":\n");
        codigoFuncion.append("PUSH EBP\n");
        codigoFuncion.append("MOV EBP, ESP\n");
        codigoFuncion.append("SUB ESP, 4\n");
        codigoFuncion.append("PUSH EDI\n");
        codigoFuncion.append("PUSH ESI\n");
        //ahora debo crear un par en el funcRecord, para luego ver en donde incorporar instrucciones
        funcRecord.put(nameFuncMASMLowercase, codigoFuncion);
        stackFunc.push(nameFuncMASMLowercase);
    }

    private void generateEndOfFunc(){
        String nameFuncMASM = stackFunc.pop(); //saco del stack la funcion que termino
        StringBuilder codigoFuncionActual = funcRecord.get(nameFuncMASM); //obtengo el codigo pertenciente a la funcion actual
        //ACA DEBO INSERTAR EL EPILOGUE PARA QUE SI HAYA PRINT, NO GENERE PROBLEMAS
        codigoFuncionActual.append("POP ESI\n");
        codigoFuncionActual.append("POP EDI\n");
        codigoFuncionActual.append("MOV ESP, EBP\n");
        codigoFuncionActual.append("POP EBP\n");
        //ahora inserto el RET
        codigoFuncionActual.append("RET\n");
        //ahora que agrego el RET, debo incluir esta parte en el funcSegment
        functionSegment.append(codigoFuncionActual).append("\n");
    }

    private String getInstruccionSalto(String comparador) {
        //ESTA INVERTIDO PORQUE LOS SALTOS SON POR FALSO, NO POR TRUE
        if (comparador.equals(">")){
            return "JLE";
        } else if (comparador.equals("<")){
            return "JGE";
        } else if (comparador.equals(">=")){
            return "JL";
        } else if (comparador.equals("<=")){
            return "JG";
        } else if (comparador.equals("==")){
            return "JNE";
        } else {
            //es "=!"
            return "JE";
        }
    }

    private void generateFalseIfJump(StringBuilder currentSegment) {
        //es un branch por false, en teoria, cualquier otra operacion de comparacion que se haya hecho, me guarda en un registro especial el resultado de esa comparacion en ASM
        String posicionSalto = operandos.pop();
        String operadorComparacion =  operandos.pop();
        String operando2 =  operandos.pop();
        String operando1 =  operandos.pop();
        String instruccionSalto = getInstruccionSalto(operadorComparacion);

        //antes debo ver si son float, y convertirlos en tal caso.
        String auxVarFloatOP1 = getAuxVarConvertedIfFloatOperand(operando1);
        String auxVarFloatOP2 = getAuxVarConvertedIfFloatOperand(operando2);

        if (auxVarFloatOP1 != null){
            operando1 = auxVarFloatOP1;
        }
        if (auxVarFloatOP2 != null){
            operando2 = auxVarFloatOP2;
        }

        //genero la instruccion de comparacion
        currentSegment.append("CMP ").append(operando1).append(", ").append(operando2).append("\n");
        //genero la instruccion de salto a la etiqueta correspondiente
        currentSegment.append(instruccionSalto).append(" L").append(posicionSalto).append("\n");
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

    private StringBuilder obtainCurrentSegment(){
        StringBuilder segmentoActual;
        if (stackFunc.isEmpty()){
            //estoy en main
            return mainSegment;
        } else {
            //estoy en una funcion
            String nameFuncMASM = stackFunc.peek();
            return funcRecord.get(nameFuncMASM);
        }
    }

    private String getConvertedFloat(String varFloat){
        StringBuilder currentSegment = obtainCurrentSegment();
        String newAuxVar = getNewAuxVar();
        currentSegment.append("FLD ").append(varFloat).append("\n"); //agrego al tope de la pila la const_float
        currentSegment.append("FLD ST(0)").append("\n"); //agrega el float nuevamente a la pila [ST(0), ST(1)]
        currentSegment.append("FRNDINT").append("\n"); //redondea el float original (ST(0))
        currentSegment.append("FCOMIP ST(0), ST(1)").append("\n"); //compara el float redondeado con el original
        currentSegment.append("JNE error_perdida_info").append("\n");
        currentSegment.append("FISTP ").append(newAuxVar).append("\n"); //conversion real de float a entero
        currentSegment.append("FSTP ST(0)").append("\n");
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
    private void addOrSubOperation(String upperOperand, String lowerOperand, String MASMOperator, StringBuilder currentSegment) {
        String auxVarFloatUpper = getAuxVarConvertedIfFloatOperand(upperOperand);
        String auxVarFloatLower = getAuxVarConvertedIfFloatOperand(lowerOperand);

        //CARGAR LOWER_OPERAND EN AX
        //chequeo si debo agregar variable convertida o no
        if (auxVarFloatLower != null){
            currentSegment.append("MOV AX").append(", ").append(auxVarFloatLower).append("\n");
        } else {
            currentSegment.append("MOV AX").append(", ").append(lowerOperand).append("\n");
        }

        //REALIZAR OPERACION CON AX Y UPPER_OPERAND
        //chequeo si debo usar la variable convertida o no
        if (auxVarFloatUpper != null){
            currentSegment.append(MASMOperator).append(" AX").append(", ").append(auxVarFloatUpper).append("\n");
        } else {
            currentSegment.append(MASMOperator).append(" AX").append(", ").append(upperOperand).append("\n");
        }

        //GUARDAR RESULTADO EN VARIABLE AUXILIAR, Y CARGAR VARAUX EN PILA DE OPERANDOS
        String newVarAux =  getNewAuxVar();
        currentSegment.append("MOV ").append(newVarAux).append(", ").append("AX").append("\n");
        operandos.push(newVarAux);
    }

    private void divOperation(String upperOperand, String lowerOperand, StringBuilder currentSegment){
        //debo chequear si debo hacer conversiones
        String varFloatConvertedUpper = getAuxVarConvertedIfFloatOperand(upperOperand);
        String varFloatConvertedLower = getAuxVarConvertedIfFloatOperand(lowerOperand);
        String divisor, dividendo;
        if (varFloatConvertedUpper != null){
            divisor = varFloatConvertedUpper;
        } else {
            divisor = upperOperand;
        }
        if (varFloatConvertedLower != null){
            dividendo = varFloatConvertedLower;
        } else {
            dividendo = lowerOperand;
        }

        //PRIMERO HAGO COMPARACION DE SI EL DIVISOR
        currentSegment.append("CMP ").append(divisor).append(", 0\n"); //pregunto si el divisor es cero
        currentSegment.append("JE error_div_cero").append("\n"); //CREAR ESTE CODIGO DONDE TERMINA LA EJECUCION DEL PROGRAMA, TIRANDO POR PANTALLA QUE HUBO DIVISION POR ZERO.

        //cargo el dividendo (numerador) en AX
        currentSegment.append("MOV AX").append(", ").append(dividendo).append("\n"); //en teoria, debo agregarle ese "_" adelante

        //extension de signo
        currentSegment.append("CWD\n");

        //Luego hago la operacion misma, en teoria, el resultado deberia estar en AX:DX.
        currentSegment.append("IDIV ").append(divisor).append("\n");

        //finalmente muevo el resultado a la variable auxiliar
        String newVarAux = getNewAuxVar();
        currentSegment.append("MOV ").append(newVarAux).append(", ").append("AX").append("\n");
        operandos.push(newVarAux);
    }

    private void mulOperation(String upperOperand, String lowerOperand, StringBuilder currentSegment){
        //debo chequear si debo hacer conversiones
        String varFloatConvertedUpper = getAuxVarConvertedIfFloatOperand(upperOperand);
        String varFloatConvertedLower = getAuxVarConvertedIfFloatOperand(lowerOperand);
        String mul1, mul2;
        if (varFloatConvertedUpper != null){
            mul1 = varFloatConvertedUpper;
        } else {
            mul1 = upperOperand;
        }
        if (varFloatConvertedLower != null){
            mul2 = varFloatConvertedLower;
        } else {
            mul2 = lowerOperand;
        }

        //CARGO EL MUL2 EN AX
        currentSegment.append("MOV AX").append(", ").append(mul2).append("\n"); //en teoria, debo agregarle ese "_" adelante

        //HAGO OPERACION DE MULTIPLICACION ENTRE AX (mul2) Y mul1
        currentSegment.append("IMUL ").append(mul1).append("\n");

        //CONTROLES DE OVERFLOW
        currentSegment.append("JO error_overflow").append("\n");
        currentSegment.append("JC error_overflow").append("\n");

        //GUARDO RESULTADO EN VARAUX e INSERTO EN PILA DE OPERANDOS
        String newVarAux = getNewAuxVar();
        currentSegment.append("MOV ").append(newVarAux).append(", ").append("AX").append("\n");
        operandos.push(newVarAux);
    }

    private void assignmentOperation(String upperOperand, String lowerOperand, StringBuilder currentSegment){
        //aca el upper operand puede ser int_const, float_const, @AUX, o una variable normal
        //el lower operand solo puede ser una variable declarada por usuario
        String convFloatConstName = getAuxVarConvertedIfFloatOperand(upperOperand);
        String value;
        if (convFloatConstName != null){
            //era una constante flotante
            value = convFloatConstName;
        } else {
            //es una int_const, variable auxiliar o variable de usuario
            value = upperOperand;
        }

        //MUEVO EL VALOR DEL OPERANDO A AX
        currentSegment.append("MOV AX, ").append(value).append("\n");

        //HAGO LA OPERACION DE ASIGNACION SOBRE EL LOWEROPERAND
        currentSegment.append("MOV ").append(lowerOperand).append(", AX").append("\n");
    }

    private void generateErrorRoutines(){
        generateErrorDivZero();
        generateErrorMulOverflow();
        generateFloatLostInfoError();
    }

    private void generateErrorDivZero(){
        functionSegment.append("error_div_cero:\n");
        functionSegment.append("INVOKE STDOUT, ADDR msg_div_zero:\n");
        functionSegment.append("INVOKE EXITPROCESS, 1:\n\n");
        //agregar en el data segment el mensaje
        dataSegment.append("msg_div_zero DB \"Error: division por cero\", 0\n");
    }

    private void generateErrorMulOverflow(){
        functionSegment.append("error_overflow:\n");
        functionSegment.append("INVOKE STDOUT, ADDR msg_overflow:\n");
        functionSegment.append("INVOKE EXITPROCESS, 1:\n\n");
        //agregar en el data_segment el mensaje
        dataSegment.append("msg_overflow DB \"Error: overflow en operacion de multiplicacion\", 0\n");
    }

    private void generateFloatLostInfoError(){
        functionSegment.append("error_perdida_info:\n");
        functionSegment.append("INVOKE STDOUT, ADDR msg_lost_info:\n");
        functionSegment.append("INVOKE EXITPROCESS, 1:\n\n");
        //agregar en el data_segment el mensaje
        dataSegment.append("msg_lost_info DB \"Error: ha habido perdida de informacion en la conversion de una constante flotante a una constante entera\", 0\n");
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
