import lexer.symboltable.Symbol;
import lexer.symboltable.SymbolTable;

import javax.print.DocFlavor;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLOutput;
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
    public int counterString;
    public HashMap<String, StringBuilder> funcRecord;
    public Stack<String> stackFunc;
    public HashMap<String, List<String>> lambdaPrep;
    public HashMap<String, HashMap<String, List<String>>> lambdaExec;
    public HashMap<String, HashMap<String, List<String>>> lambdaRealParams;
    public List<String> listaComparadores = new ArrayList<>(Arrays.asList("<", ">", "<=", ">=", "=!", "=="));

    public CodeGenerator(SymbolTable tablaSimbolos, List<String> polacaInversa) {
        this.st = tablaSimbolos;
        this.polacaInversa = polacaInversa;
        this.codeSegment = new StringBuilder(".CODE\nstart:\n");
        this.dataSegment = new StringBuilder(".DATA\n");
        this.headerSegment = new StringBuilder();
        headerSegment.append("include \\masm32\\include\\masm32rt.inc\n")
                .append("includelib \\masm32\\lib\\kernel32.lib\n")
                .append("includelib \\masm32\\lib\\masm32.lib\n")
                .append("printf PROTO C : VARARG\n");
        this.functionSegment = new StringBuilder();
        this.mainSegment = new StringBuilder();
        this.registerNames = new ArrayList<>(Arrays.asList("EAX", "ECX", "EDX", "EBX"));
        this.registerManager = new RegisterManager();
        this.counterAuxVariables = this.counterConstFloat = this.counterConstInt = 0;
        this.tablaRenombres = new HashMap<>();
        this.stackFunc = new Stack<>();
        this.funcRecord = new HashMap<>();
        this.operandos = new Stack<>();
        this.lambdaPrep = new HashMap<>();
        this.lambdaExec = new HashMap<>();
        this.lambdaRealParams = new HashMap<>();
    }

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
        dataSegment.append("buffer DB 4 DUP(?)");
        System.out.println(dataSegment.toString());
        mainSegment.append("INVOKE StdIn, addr buffer, 1\n");
        mainSegment.append("INVOKE ExitProcess, 0\n");
        //aca agrego cosas al codeSegment
        //codeSegment.append(headerSegment).append("\n");
        codeSegment.append(mainSegment).append("\n");
        codeSegment.append(functionSegment.toString());
        codeSegment.append("END start\n");
        //aca el codeSegment tendria que contener todo, falta el header
        System.out.println(codeSegment);
        //generar el .asm
        generateASMFile();
    }

    private void generateASMFile(){
        StringBuilder programSB = new StringBuilder();
        //unifico todas las partes
        programSB.append(headerSegment).append("\n").append(dataSegment).append("\n").append(codeSegment);
        //creo el archivo (y la carpeta cuando se da por primera vez)
        try {
            //se debe guaardar en la carpeta llamada "asmCode"
            String folderPath = "asmCode";
            File folder = new File(folderPath);

            // Si la carpeta no existe, la creo
            if (!folder.exists()) {
                folder.mkdirs();
            }
            //nombre de archivo "program.asm"
            File asmFile = new File(folder, "program.asm");

            //el FileWriter escribe sobre el archivo
            try (FileWriter fw = new FileWriter(asmFile)) {
                fw.write(programSB.toString());
            }

            System.out.println("Fin de compilacion. Archivo generado en: " + asmFile.getAbsolutePath());

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void dumpTablaSimboloContent() {
        Symbol simbolo;
        for (String key : st.getTable().keySet()) {
            simbolo = st.getSymbol(key);
            if (key.startsWith("int_const")){
                //debo declararlo como 16bits y obtener el valor entero y asignarlo
                dataSegment.append(key).append(" DW ").append(simbolo.getNumericValue().intValue()).append("\n");
            } else if (key.startsWith("fl_const")) {
                //debo declararlo como 32bits y obtener el valor flotante y asignarlo
                dataSegment.append(key).append(" DD ").append(simbolo.getNumericValue()).append("\n");
            }else if (key.startsWith("string_seq")){
                //es una cadena de caracteres
                Symbol symbol = st.getSymbol(key);
                String stringValue = "\"" + symbol.getStringValue() + "\"";
                dataSegment.append(key).append(" DB ").append(stringValue).append(", 0\n");
            } else if (key.equals("Aux_Print_Int") || key.equals("Aux_Print_Float")){
                if (key.equals("Aux_Print_Int")){
                    dataSegment.append("Aux_Print_Int").append(" DD ?").append("\n");
                } else {
                    dataSegment.append("Aux_Print_Float").append(" DQ ?").append("\n");
                }
            } else if (key.endsWith("_pointer")) {
                //para punteros a funciones lambda
                dataSegment.append(key).append(" DD ?").append("\n");
            } else if (key.endsWith("_data")){
                //para data de funciones lambda
                //dataSegment.append(key).append(" DW ?").append("\n");
                dataSegment.append(key).append(" DD ?").append("\n");
            } else if (key.startsWith("_") || key.startsWith("AuxVar")){
                //es variable auxiliar o variable de usuario
                if (simbolo.getType() == null || simbolo.getType().equals("int")){
                    dataSegment.append(key).append(" DW ?").append("\n");
                }
            }
        }
    }

    private void determineOperation(String parte){
        System.out.println("Este es el nombre de la parte: " + parte);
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
            System.out.println("EL simbolo se llama " + symbol.getLexeme());
            //String nombreRefALambda = symbol.getReferenciaLambda();
            //System.out.println("La referecia a lambda es: " +  nombreRefALambda);
            //aca puede llegar uno que sea parametro de tipo lambda
            if (symbol.getType() == null || !symbol.getType().equals("lambda")){ //es un llamado normal

                System.out.println("ENTRO POR ACA PORQUE " + parte + "ES UN LLAMADO A FUNCION NORMAL");

                String nombreFunc = symbol.getLexeme();
                nameFuncMASM = nombreFunc.replace(":", "_");
                //ACA DEBO AGREGAR LO NUEVO
                List<String> listParametrosFuncionNoLambda = symbol.getParametersFunc();
                for (String parametro : listParametrosFuncionNoLambda) {
                    if (tablaRenombres.get(parametro) != null){
                        //es una constante, debe ignorarse
                    } else {
                        Symbol simboloParametro = st.getSymbol(parametro);
                        if (simboloParametro.getType() != null && simboloParametro.getType().equals("lambda")) {
                            //tiene un parametro lambda, debo generar las instrucciones para que el pointer del parametro lambda y el param real de lamba queden correctos
                            String nombreParametroRenamed = simboloParametro.getLexeme().replace("@", "").replace(":", "_").toLowerCase();
                            String lambdaPointer = nombreParametroRenamed + "_pointer";
                            if (st.getSymbol(lambdaPointer) == null) {
                                //no se declaro aun, creo simbolo, lo meto en la tabla de simbolos
                                Symbol newSymbolPointer = new Symbol(lambdaPointer);
                                st.putSymbol(lambdaPointer, newSymbolPointer);
                            }

                            System.out.println("ESTE ES EL NOMBRE POR EL QUE ACCEDO A LA ESTRUCTURA: " + nombreFunc);
                            System.out.println("ESTE ES EL NOMBRE POR EL QUE ACCEDO A LA ESTRUCTURA (param formal): " + simboloParametro.getLexeme());

                            List<String> listaReferenciasLambda = lambdaExec.get(nombreFunc).get(simboloParametro.getLexeme());
                            List<String> listaParametrosReales = lambdaRealParams.get(nombreFunc).get(simboloParametro.getLexeme());
                            //ACA YA LOS DEBERIA CONSUMIR
                            String proximoLlamadoALambda = listaReferenciasLambda.remove(0);
                            String nombreParamReal = listaParametrosReales.remove(0);
                        /*
                        //ESTO ES SOLO PARA OBTENER LA LISTA DE LLAMADOS DE CADA FUNCION LAMBDA POR PARAMETRO LAMBDA
                        HashMap<String, List<String>> hashMapPorFuncion = lambdaExec.get(nombreFunc);
                        List<String> listaPorLambda;
                        if(hashMapPorFuncion == null){
                            System.out.println("No tiene entrada por funcion, entra aca por primera vez, y el nombre del parametro es: " + simboloParametro.getLexeme());
                            //no hay entrada por funcion, debo hacer una entrada por funcion y darle una entrada por parametro formal a este
                            listaPorLambda = simboloParametro.getListReferenciaLambda();
                            HashMap<String, List<String>> hashMapPorParametroFormal = new HashMap<>();
                            hashMapPorParametroFormal.put(simboloParametro.getLexeme(), listaPorLambda);
                            lambdaExec.put(nombreFunc, hashMapPorParametroFormal);
                        } else {
                            System.out.println("Tiene entrada por funcion, entra por segunda o mas veces");
                            //hay hashmapPorFuncion, debo chequear si tiene entrada por el parametro lambda, si no tiene, insertarla y consumir, si tiene, solo consumir
                            listaPorLambda = hashMapPorFuncion.get(simboloParametro.getLexeme());
                            if (listaPorLambda == null){
                                System.out.println("No tiene entrada por este parametro formal, entra aca por primera vez");
                                //no existe el del paramLambda, debo crearlo y agregarlo al hashmap de la funcion
                                listaPorLambda = simboloParametro.getListReferenciaLambda();
                                hashMapPorFuncion.put(simboloParametro.getLexeme(), listaPorLambda);
                            }
                        }
                        //aca afuera, ya podria consumir del hashMap del parametro lambda, que es por copia, puedo consumir en orden en teoria
                        //String proximoLlamadoALambda = listaPorLambda.remove(0);

                        //LO QUE SIGUE ES SOLO PARA OBTENER LA LISTA DE PARAMETROS REALES POR PARAMETRO LAMBDA
                        HashMap<String, List<String>> hashMapPorFuncionParamReal = lambdaRealParams.get(nombreFunc);
                        List<String> listaRealParamsPorLambda;
                        if(hashMapPorFuncionParamReal == null){
                            //no hay entrada por funcion, debo hacer una entrada por funcion y darle una entrada por parametro formal a este
                            listaRealParamsPorLambda = simboloParametro.getListaRealParamsLambda();
                            HashMap<String, List<String>> hashMapPorParametrosReales = new HashMap<>();
                            hashMapPorParametrosReales.put(simboloParametro.getLexeme(), listaRealParamsPorLambda);
                            lambdaExec.put(nombreFunc, hashMapPorParametrosReales);
                        } else {
                            //hay hashmapPorFuncion, debo chequear si tiene entrada por el parametro lambda, si no tiene, insertarla y consumir, si tiene, solo consumir
                            listaRealParamsPorLambda = hashMapPorFuncionParamReal.get(simboloParametro.getLexeme());
                            if (listaRealParamsPorLambda == null){
                                //no existe el del paramLambda, debo crearlo y agregarlo al hashmap de la funcion
                                listaRealParamsPorLambda = simboloParametro.getListaRealParamsLambda();
                                hashMapPorFuncionParamReal.put(simboloParametro.getLexeme(), listaRealParamsPorLambda);
                            }
                        } */
                            //ahora deberia poder obtener cada real_param correctamente
                            //String nombreParamReal = listaRealParamsPorLambda.remove(0);
                        /*
                        //ahora que guarde el pointer, debo generar las instrucciones, pero antes requiero del nombre de la lambda, renombrado
                        String nombreLambda = simboloParametro.getReferenciaLambda().replace("@", "").replace(":", "_");
                        if (hashmapLambda.get(nombreParametroRenamed) == null) {
                            //no existe, lo creo
                            List<String> listLambda = new ArrayList<>();
                            listLambda.add(nombreLambda);
                            hashmapLambda.put(nombreParametroRenamed, listLambda);
                        } else {
                            hashmapLambda.get(nombreParametroRenamed).add(nombreLambda);
                        }*/
                            //ahora genero instrucciones
                            String llamadoLambdaRenombrado = proximoLlamadoALambda.replace("@", "").replace(":", "_").toLowerCase();
                            currentSegment.append("MOV ").append(lambdaPointer).append(", OFFSET ").append(llamadoLambdaRenombrado).append("\n");
                            //me falta mover el parametro real para que lo pueda usar el llamado de lambda
                            String lambdaData = nombreParametroRenamed + "_data";
                            if (st.getSymbol(lambdaData) == null) {
                                Symbol symbolLambdaData = new Symbol(lambdaData);
                                st.putSymbol(lambdaData, symbolLambdaData);
                            }
                            String auxVar;
                            System.out.println("Este es el param_real que tengo que usar: " + nombreParamReal);
                            for (Map.Entry<String, String> entry : tablaRenombres.entrySet()) {
                                String key = entry.getKey();
                                String value = entry.getValue();
                                System.out.println(key + " → " + value);
                            }
                            if (tablaRenombres.get(nombreParamReal) == null) {
                                //no se renombro todavia, en realidad si puede haber sido renombrada, porque puede o no haber aparecido en la polaca.
                                if (nombreParamReal.contains(":") || nombreParamReal.endsWith("I")) {
                                    if (nombreParamReal.contains(":")) {
                                        auxVar = getRenamedVariable(nombreParamReal);
                                    } else {
                                        auxVar = getRenamedConstant(nombreParamReal);
                                    }
                                } else {
                                    String float_const = getRenamedConstant(nombreParamReal);
                                    auxVar = getConvertedFloat(float_const);
                                }
                            } else {
                                auxVar = tablaRenombres.get(nombreParamReal);
                            }
                            /*currentSegment.append("MOV AX, ").append(auxVar).append("\n");
                            currentSegment.append("MOV ").append(lambdaData).append(", AX").append("\n");*/
                            currentSegment.append("MOV ").append(lambdaData).append(", OFFSET ").append(auxVar).append("\n");
                        }
                    }
                }
                currentSegment.append("CALL ").append(nameFuncMASM.toLowerCase()).append("\n");
            } else { //es un llamado a funcion lambda

                System.out.println("ENTRO POR ACA PORQUE " + parte + "ES UN LLAMADO A LAMBDA");

                String nombreFunc = nameFunc.substring(nameFunc.indexOf(":") + 1);
                System.out.println("ESTE ES EL NOMBRE QUE FORME PARA LA ESTRUCTURA: " + nombreFunc);
                System.out.println("ESTE ES EL NOMBRE QUE FORME PARA LA ESTRUCTURA (el param formal): " + nameFunc);


                Symbol simboloParametro = st.getSymbol(nameFunc);

                //ESTO GENERA ESTRUCTURAS PARA LA FUNCION
                HashMap<String, List<String>> hashMapPorFuncion = lambdaExec.get(nombreFunc);
                List<String> listaPorLambda;
                if(hashMapPorFuncion == null){
                    System.out.println("No tiene entrada por funcion, entra aca por primera vez, y el nombre del parametro es: " + simboloParametro.getLexeme());
                    //no hay entrada por funcion, debo hacer una entrada por funcion y darle una entrada por parametro formal a este
                    listaPorLambda = simboloParametro.getListReferenciaLambda();
                    HashMap<String, List<String>> hashMapPorParametroFormal = new HashMap<>();
                    hashMapPorParametroFormal.put(simboloParametro.getLexeme(), listaPorLambda);
                    lambdaExec.put(nombreFunc, hashMapPorParametroFormal);
                } else {
                    System.out.println("Tiene entrada por funcion, entra por segunda o mas veces");
                    //hay hashmapPorFuncion, debo chequear si tiene entrada por el parametro lambda, si no tiene, insertarla y consumir, si tiene, solo consumir
                    listaPorLambda = hashMapPorFuncion.get(simboloParametro.getLexeme());
                    if (listaPorLambda == null){
                        System.out.println("No tiene entrada por este parametro formal, entra aca por primera vez");
                        //no existe el del paramLambda, debo crearlo y agregarlo al hashmap de la funcion
                        listaPorLambda = simboloParametro.getListReferenciaLambda();
                        hashMapPorFuncion.put(simboloParametro.getLexeme(), listaPorLambda);
                    }
                }

                HashMap<String, List<String>> hashMapPorFuncionParamReal = lambdaRealParams.get(nombreFunc);
                List<String> listaRealParamsPorLambda;
                if(hashMapPorFuncionParamReal == null){
                    //no hay entrada por funcion, debo hacer una entrada por funcion y darle una entrada por parametro formal a este
                    listaRealParamsPorLambda = simboloParametro.getListaRealParamsLambda();
                    HashMap<String, List<String>> hashMapPorParametrosReales = new HashMap<>();
                    hashMapPorParametrosReales.put(simboloParametro.getLexeme(), listaRealParamsPorLambda);
                    lambdaRealParams.put(nombreFunc, hashMapPorParametrosReales);
                } else {
                    //hay hashmapPorFuncion, debo chequear si tiene entrada por el parametro lambda, si no tiene, insertarla y consumir, si tiene, solo consumir
                    listaRealParamsPorLambda = hashMapPorFuncionParamReal.get(simboloParametro.getLexeme());
                    if (listaRealParamsPorLambda == null){
                        //no existe el del paramLambda, debo crearlo y agregarlo al hashmap de la funcion
                        listaRealParamsPorLambda = simboloParametro.getListaRealParamsLambda();
                        hashMapPorFuncionParamReal.put(simboloParametro.getLexeme(), listaRealParamsPorLambda);
                    }
                }

                //ESTO ES PROPIO DEL LLAMADO LAMBDA, ANTES, DEBO GENERAR ESTRUCTURAS PARA CUANDO LLAME A LA FUNCION.

                // 1. pasar del param_formal_data a param_formal_lambda el dato 2. poner el pointer en EAX 3. llamar a funcion lambda
                String nombreParametroLambdaRenamed = nameFunc.replace(":", "_").toLowerCase();
                //tengo la referencia a lambda, osea, puedo
                System.out.println("El nombreParametroLambdaRenamed es: "  + nombreParametroLambdaRenamed);
                String primerReferenciaLambda = symbol.getReferenciaLambda();
                //ahora deberia tener la referencia a lambda correspondiente al primer llamado sobre este parametro formal lambda (es el nombre ya directo de la lambda)
                //genero las instrucciones para cargar la data en el parametro formal de la lambda, desde el parametro formal de tipo lambda
                String nombreDataLambda = nombreParametroLambdaRenamed + "_data";
                //currentSegment.append("MOV AX, ").append(nombreDataLambda).append("\n");
                //esto es nuevo
                currentSegment.append("MOV EAX, ").append(nombreDataLambda).append("\n");
                currentSegment.append("MOV AX, [EAX]").append("\n");
                //aca termina lo nuevo
                //ahora necesito el nombre del parametro formal de la funcion lambda (a_lambda0, por ejemplo)
                String nombreParamFormalDeLambda =  st.getSymbol(primerReferenciaLambda).getParametersFunc().getFirst();
                String renamedFormalParamLambda = getRenamedVariable(nombreParamFormalDeLambda);
                //currentSegment.append("MOV ").append(renamedFormalParamLambda).append(", AX").append("\n");
                currentSegment.append("MOV ").append(renamedFormalParamLambda).append(", AX").append("\n");
                //AHORA DEBO CARGAR EL POINTER DEL PARAMETRO TIPO LAMBDA EN EAX, Y LLAMAR EAX
                String nombrePointerToLambda = nombreParametroLambdaRenamed + "_pointer";
                currentSegment.append("MOV EAX, ").append(nombrePointerToLambda).append("\n");
                currentSegment.append("CALL EAX\n");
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
            printFunc(currentSegment);
        } else if (parte.matches("\\d+")) {
            //es un numero solo, debo apilarlo en los operandos, sirve para ser consumido por bf o bi.
            operandos.push(parte);
        }else if ( (st.existSymbol(parte)) || (tablaRenombres.get(parte) != null)) {
            //es una constante o variable o variable auxiliar, incluyendo !RET_VALUE, apilar en la pila de operandos
            String nombreParte = tablaRenombres.get(parte);
            if (nombreParte == null) { //si esta en tabla de renombre, ignoro el nombre original y solo agrego a los operandos el nombre nuevo.
                if(parte.contains(":") || (parte.startsWith("!"))){
                    //es variable
                    parte = getRenamedVariable(parte);
                } else if (parte.startsWith("&")) {
                    //es una cadena de caracteres
                    System.out.println("Entra por aca, " + parte + " es cadena de caracteres");
                    parte = getRenamedStringChar(parte);
                } else {
                    parte = getRenamedConstant(parte);
                }
            } else {
                parte = nombreParte;
            }
            //habiendo renombrado la parte o no, y habiendo convertido a float, o no, ya se agrega directamente a la pila de operandos.
            System.out.println("Agrego este renombrado a la pila de operandos: ");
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
        boolean esLambda = false;
        Symbol funcionSymbol = st.getSymbol(nameFunc);
        if (!funcionSymbol.getUse().equals("funcion")){
            esLambda = true;
        }
        //Aqui debajo normalizo el nombre de funcion; si tengo F1:F2:MAIN, quedaria f1_f2_main
        nameFuncMASM = nameFunc.replace(":", "_").replace("@", "");

        String nameFuncMASMLowercase = nameFuncMASM.toLowerCase();
        StringBuilder codigoFuncion = new StringBuilder();
        //AQUI CREO EL CODIGO DE LA FUNCION, CON LA ETIQUETA Y EL PROLOGO CORRECTO
        codigoFuncion.append(nameFuncMASMLowercase).append(":\n");
        codigoFuncion.append("PUSH EBP\n");
        codigoFuncion.append("MOV EBP, ESP\n");
        codigoFuncion.append("SUB ESP, 4\n");
        codigoFuncion.append("PUSH EDI\n");
        codigoFuncion.append("PUSH ESI\n");
        //antes, le inserto a lambda su instruccion de asignacion a parametro lambda
        /*if (esLambda){
            String paramFormalDeLambda = funcionSymbol.getParametersFunc().removeFirst();
            String paramFormalDeLambdaRenombrado = tablaRenombres.get(paramFormalDeLambda);
            if (paramFormalDeLambdaRenombrado != null){
                paramFormalDeLambdaRenombrado = paramFormalDeLambda.replace(":", "_").replace("@", "_");
                Symbol copiaFormalParamLambda = st.getSymbol(paramFormalDeLambda).getCopy();
                copiaFormalParamLambda.setLexeme(paramFormalDeLambdaRenombrado);
                st.deleteSymbol(paramFormalDeLambda);
                st.putSymbol(copiaFormalParamLambda.getLexeme(), copiaFormalParamLambda);
            }
            codigoFuncion.append("MOV ").append(paramFormalDeLambdaRenombrado).append(", AX");
        }*/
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
        currentSegment.append("MOV AX, ").append(operando1).append("\n");
        currentSegment.append("CMP AX, ").append(operando2).append("\n");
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

    private String getRenamedStringChar(String originalStringName){
        String newNameString = "string_seq" + counterString;
        counterString++;
        //hago copia y cambio lexema sobre copia
        Symbol copyOfOriginalSymbol = st.getSymbol(originalStringName).getCopy();
        copyOfOriginalSymbol.setLexeme(newNameString);
        //elimino original
        st.deleteSymbol(originalStringName);
        //inserto el nuevo
        st.putSymbol(newNameString, copyOfOriginalSymbol);
        tablaRenombres.put(originalStringName, newNameString); //lo agrego por si acaso llega una nueva cadena exactamente igual, no sucederia muy a menudo
        return newNameString;
    }

    private String getNewAuxVar(){
        String auxVar = "AuxVar" + counterAuxVariables;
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
        String auxInt = getNewAuxVar();
        String auxState = getNewAuxVar();
        currentSegment.append("FLD ").append(varFloat).append("\n"); //agrego al tope de la pila la const_float
        currentSegment.append("FLD ST(0)").append("\n"); //agrega el float nuevamente a la pila [ST(0), ST(1)]
        //ACA EMPIEZA LA VERSION NUEVA
        currentSegment.append("FISTP ").append(auxInt).append("\n"); //trunca a entero de 16bit y guarda en auxInt
        currentSegment.append("FILD ").append(auxInt).append("\n"); //reconvierte el entero de 16bit (que venia de float) y lo pone en la pila
        //ahora hace la comparacion correcta (aca debo agregar flags de explicacion)
        currentSegment.append("FCOM ST(1)").append("\n"); //hace la comparacion entre el float original (ST[0]) y el float convertido desde el int casteado (ST(1))
        currentSegment.append("FSTSW ").append(auxState).append("\n"); //copia toda la palabra de estado del FPU a una variable auxiliar
        currentSegment.append("MOV AX, ").append(auxState).append("\n"); //mueve a AX el contenido de la palabra de estado
        currentSegment.append("SAHF").append("\n"); //copia los flags de AH (parte superior de AX) para poder hacer la comparacion
        currentSegment.append("JNE error_perdida_info").append("\n");
        //si no hubo error, guarda en newAuxVar
        currentSegment.append("MOV AX, ").append(auxInt).append("\n"); //ahora que se chequeo que auxInt es valido (no se perdio info en la conversion), se asigna
        currentSegment.append("MOV ").append(newAuxVar).append(", AX").append("\n");
        //limpio pila
        currentSegment.append("FSTP ST(0)").append("\n");
        //retorno la variable
        return newAuxVar;
        /*
        currentSegment.append("FRNDINT").append("\n"); //redondea el float original (ST(0))
        //currentSegment.append("FCOMIP ST(0), ST(1)").append("\n"); //compara el float redondeado con el original
        currentSegment.append("FCOMI ST(1)").append("\n");                // compara ST0 con ST1
        currentSegment.append("FSTP ST(0)").append("\n");
        currentSegment.append("JNE error_perdida_info").append("\n");
        currentSegment.append("FISTP ").append(newAuxVar).append("\n"); //conversion real de float a entero
        currentSegment.append("FSTP ST(0)").append("\n");
        return newAuxVar;*/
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
        String op1;
        if (auxVarFloatLower != null){
            op1 = auxVarFloatLower;
        } else {
            op1 = lowerOperand;
        }

        currentSegment.append("MOV AX").append(", ").append(op1).append("\n");
        //CARGAR UPPER OPERAND EN DX
        String op2;
        if (auxVarFloatUpper != null){
            op2 = auxVarFloatUpper;
        } else {
            op2 = upperOperand;
        }
        currentSegment.append("MOV DX, ").append(op2).append("\n");

        //hago operacion
        currentSegment.append(MASMOperator).append(" AX, DX").append("\n");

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

    private void printFunc(StringBuilder currentSegment){
        //consume un solo operando, esta justo arriba
        String contenidoImpresion = operandos.pop();
        if (contenidoImpresion.startsWith("string_seq")){
            //es una cadena de caracteres
            currentSegment.append("INVOKE printf, ADDR ").append(contenidoImpresion).append("\n");
        } else if (contenidoImpresion.startsWith("fl_const")){
            //es una constante flotante, debo promocionarlo a 64bit y pasarle el nombre de la variable auxiliar que hace eso
            if (!st.existSymbol("Aux_Print_Float")){
                Symbol nuevoSymbol = new Symbol("Aux_Print_Float");
                st.putSymbol("Aux_Print_Float", nuevoSymbol);
            }
            //debo hacer la conversion de fl de 32bit a 64bit
            currentSegment.append("SUB ESP, 8\n");
            currentSegment.append("FLD ").append(contenidoImpresion).append("\n"); //agrego al tope de la pila la const_float
            currentSegment.append("FSTP qword ptr [esp]").append("\n");

            //ahora imprimo
            currentSegment.append("INVOKE printf, cfm$(\"%f\\n\")\n"); //IMPRIMO RESULTADO CORRECTO
            currentSegment.append("ADD ESP, 8\n");
        } else {
            //es una constante entera o una variable de usuario
            /*if (!st.existSymbol("Aux_Print_Int")){
                Symbol nuevoSymbol = new Symbol("Aux_Print_Int");
                st.putSymbol("Aux_Print_Int", nuevoSymbol);
            }*/
            currentSegment.append("MOV AX, ").append(contenidoImpresion).append("\n"); //MUEVE A AX EL CONTENIDO DE LA VAR O CONST
            currentSegment.append("CWDE").append("\n"); //LO LLEVA A 32 BITS Y ESTA EN EAX
            //currentSegment.append("MOV Aux_Print_Int, EAX").append("\n"); //MUEVO ESE RESULTADO A @AUX_PRINT_INT
            //currentSegment.append("INVOKE printf, cfm$(\"%d\", 10), Aux_Print_Int").append("\n"); //IMPRIMO RESULTADO CORRECTO*/
            currentSegment.append("INVOKE printf, cfm$(\"%d\", 10), EAX\n"); //imprimo el contenido de EAX
        }
    }

    private void generateErrorRoutines(){
        generateErrorDivZero();
        generateErrorMulOverflow();
        generateFloatLostInfoError();
    }

    private void generateErrorDivZero(){
        functionSegment.append("error_div_cero:\n");
        functionSegment.append("INVOKE StdOut, ADDR msg_div_zero\n");
        functionSegment.append("INVOKE StdIn, addr buffer, 1\n");
        functionSegment.append("INVOKE ExitProcess, 1\n\n");
        //agregar en el data segment el mensaje
        dataSegment.append("msg_div_zero DB \"Error: division por cero\", 0\n");
    }

    private void generateErrorMulOverflow(){
        functionSegment.append("error_overflow:\n");
        functionSegment.append("INVOKE StdOut, ADDR msg_overflow\n");
        functionSegment.append("INVOKE StdIn, addr buffer, 1\n");
        functionSegment.append("INVOKE ExitProcess, 1\n\n");
        //agregar en el data_segment el mensaje
        dataSegment.append("msg_overflow DB \"Error: overflow en operacion de multiplicacion\", 0\n");
    }

    private void generateFloatLostInfoError(){
        functionSegment.append("error_perdida_info:\n");
        functionSegment.append("INVOKE StdOut, ADDR msg_lost_info\n");
        functionSegment.append("INVOKE StdIn, addr buffer, 1\n");
        functionSegment.append("INVOKE ExitProcess, 1\n\n");
        //agregar en el data_segment el mensaje
        dataSegment.append("msg_lost_info DB \"Error: ha habido perdida de informacion en la conversion de una constante flotante a una constante entera\", 0\n");
    }

    private String renameFormalParamLambda(String originalFormalParamLambda){
        //debo copiar el simbolo, renombrarlo y ponerlo nuevamente en la tabla de simbolos
        Symbol copySymbol = st.getSymbol(originalFormalParamLambda).getCopy();
        String renamedFormalLambdaParam = originalFormalParamLambda.replace("@", "_").replace(":", "_");
        copySymbol.setLexeme(renamedFormalLambdaParam);
        //elimino el viejo simbolo
        st.deleteSymbol(originalFormalParamLambda);
        //agrego el nuevo simbolo
        st.putSymbol(renamedFormalLambdaParam, copySymbol);
        return renamedFormalLambdaParam;
    }

    private String renameRealParam(String originalNameRealParam){
        String renamedRealParam = tablaRenombres.get(originalNameRealParam);
        if (renamedRealParam != null){ //SI POR ALGUNA RAZON ESTA EN LA TABLA DE RENOMBRES, EN EL CASO DE QUE SE REPITA UNA CONSTANTE FL O CONSTANTE ENTERA.
            return renamedRealParam;
        } else {
            if (originalNameRealParam.contains(":")) {
                //es una variable de usuario
                return getRenamedVariable(originalNameRealParam);
            } else {
                //es una constante flotante o constante entera
                return getRenamedConstant(originalNameRealParam);
            }
        }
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
