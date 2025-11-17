%{
    import lexer.lexicalanalyzer.LexicalAnalyzer;
    import lexer.symboltable.*;
    import lexer.token.Token;
    import java.util.ArrayList;
    import java.util.Arrays;
    import java.util.Stack;
    import java.util.List;
%}


%token EQ N_EQ LT_OR_EQ GT_OR_EQ ARROW WA_ASSIGN IF ELSE ENDIF PRINT RETURN FOR FROM TO LAMBDA INT_TYPE CVR INT_CONST FL_CONST M_STRING ID

%%
program         : ID '{' l_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": inicio de programa");}
                | '{' l_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de identificador de programa");}
                | ID l_sent '}' {System.out.println("Linea " + (((Token)$1.obj).getNumberLine()+1) + ": Error: falta de llave de inicio de programa");}
                | ID '{' l_sent {System.out.println("Linea " + (((Token)$3.obj).getNumberLine()+1) + ": Error: falta de llave de cierre de programa");}
                | ID l_sent {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de ambos delimitadores de programa");}
                ;

l_sent          : l_sent sent
                | sent
                ;

sent            : exec_sent
                | decl_sent
                | error ';' {System.out.println("Error en la sintaxis de la sentencia. Sincronizo con token ';' en linea: " + ((Token)$2.obj).getNumberLine());}
                ;

decl_sent       : var_decl
                | func_decl
                ;

var_decl        : INT_TYPE l_var ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": declaracion de variable/s"); restartLvarList();}
                ;

func_decl       : func_init func_final {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": declaracion de funcion");}
                ;

func_init       : INT_TYPE ID {addScopeToStack((Token)$2.obj, lexer.getLineNumber());}
                | INT_TYPE {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de identificador de funcion");}
                ;

func_final      : '(' l_form_param ')' '{' func_body '}' {deleteScopeFromStack();}
                ;


l_form_param    : l_form_param ',' form_param
                | form_param
                ;

form_param      : def_param {addFormalParameter((Token)$1.obj);}
                | cvr_param {addFormalParameter((Token)$1.obj);}
                | lambda_param {addFormalParameter((Token)$1.obj);}
                | ID {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de tipo de parametro formal");}
                ;

def_param       : INT_TYPE ID {addDefaultFormalParameter(((Token)$2.obj), "def"); $$ = $2;}
                | INT_TYPE {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal");}
                ;

cvr_param       : CVR def_param {changeParameterSemantic(((Token)$2.obj));}
                ;

lambda_param    : LAMBDA ID {addDefaultFormalParameter(((Token)$2.obj), "lambda"); $$ = $2;}
                | LAMBDA {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal lambda");}
                ;

func_body       : l_sent_func ret_sent
                | ret_sent
                ;

l_sent_func     : l_sent_func func_sent
                | func_sent
                ;

func_sent       : sent
                | lambda_stmt
                ;

ret_sent        : RETURN '(' expr ')' ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia return");}
                | RETURN '(' expr ')'  {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia return");}
                ;

exec_sent       : if_stmt
                | assign_stmt
                | m_assign_stmt
                | for_stmt
                | func_call_stmt
                | print_stmt
                ;

l_exec_sent     : l_exec_sent exec_sent
                | exec_sent
                ;

assign_stmt     : ID WA_ASSIGN expr ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": sentencia de asignacion"); addAssignmentOperation( getVariable( ((Token)$1.obj).getLexeme(), false) );}
                | prefix_var WA_ASSIGN expr ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": sentencia de asignacion"); addAssignmentOperation( getVariable( ((Token)$1.obj).getLexeme(), true) );}
                | ID WA_ASSIGN expr error ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
                | prefix_var WA_ASSIGN expr error ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
                ;

m_assign_stmt   : l_var '=' l_const ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": sentencia de asignacion multiple"); checkMassign(); restartLvarList(); restartLconstList();}
                | l_var '=' l_const {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": Error: falta de ';' en sentencia multiple_assign");}
                ;

if_stmt         : IF cond cpo_if {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": sentencia de IF");}
                ;

cpo_if          : cpo_then ENDIF ';' {thirdPartOfIf();}
                | cpo_then ELSE cpo_else ENDIF ';'
                | cpo_then ';' {System.out.println("Linea " + ((Token)$2.obj).getNumberLine() + ": Error: falta de ENDIF en IF sin rama ELSE");}
                | cpo_then ELSE cpo_else ';' {System.out.println("Linea " + ((Token)$4.obj).getNumberLine() + ": Error: falta de ENDIF en IF con rama ELSE");}
                | cpo_then ELSE cpo_else ENDIF {System.out.println("Linea " + ((Token)$4.obj).getNumberLine() + ": Error: falta de ';' en IF con rama ELSE");}
                | cpo_then ENDIF {System.out.println("Linea " + ((Token)$2.obj).getNumberLine() + ": Error: falta de ';' en IF sin rama ELSE");}
                | cpo_then error '}' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: en uno o ambos cuerpos de IF");}
                ;

cpo_then        : '{' l_exec_sent '}' {secondPartOfIf();}
                | '{' '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de cuerpo en rama de IF");}
                | error '}' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: en cuerpo THEN de IF");}
                ;

cpo_else        : '{' l_exec_sent '}' {thirdPartOfIf();}
                | '{' '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de cuerpo en rama de IF");}
                | error '}' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: en cuerpo ELSE de IF");}
                ;

cond            : '(' expr comparator expr ')' {firstPartOfIf();}
                | '(' expr comparator expr {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de inicio en condicion de IF");}
                | expr comparator expr ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de cierre en condicion de IF");}
                | expr comparator expr {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ambos parentesis en condicion de IF");}
                | '(' expr term_simple ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en condicion de if");}
                | '(' expr term_simple {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de inicio y de operador en condicion de if");}
                | expr term_simple ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de cierre y de operador en condicion de if");}
                | expr term_simple {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ambos parentesis y de operador en condicion de if");}
                | error '{' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: en la condición de IF");}
                ;

comparator      : EQ {assignComparator((Token)$1.obj);}
                | N_EQ {assignComparator((Token)$1.obj);}
                | LT_OR_EQ {assignComparator((Token)$1.obj);}
                | GT_OR_EQ {assignComparator((Token)$1.obj);}
                | '>' { operadorComparacion = ">" ;}
                | '<' { operadorComparacion = "<" ;}
                ;

l_var           : l_var ',' ID {manageNameMangling((Token)$3.obj); addLvarList(getVariable( ((Token)$3.obj).getLexeme(), false ), false);}
                | l_var ID {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre variables en declaracion de variables");}
                | ID {manageNameMangling((Token)$1.obj); addLvarList( getVariable( ((Token)$1.obj).getLexeme(), false), true);}
                ;

l_const         : l_const ',' int_const { addLconstList((Token)$3.obj, false); }
                | l_const int_const {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre constantes en declaracion de constantes");}
                | int_const {addLconstList((Token)$1.obj, true); }
                ;

func_call_stmt  : ID '(' l_real_param ')' ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion");}
                | ID '(' l_real_param ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ';' en sentencia de llamado a funcion");}
                ;

n_func_call     : ID '(' l_real_param ')' {System.out.println("Linea " + lexer.getLineNumber() + ": llamado a funcion");} {checkFunction((Token)$1.obj);}
                ;

l_real_param    : l_real_param ',' real_param
                | real_param
                ;

real_param      : expr ARROW ID {checkParameters((String)$1.obj, (String)$3.obj);}
                | lambda_decl ARROW ID {checkParameters((String)$1.obj, (String)$3.obj);}
                | expr ARROW {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
                | lambda_decl ARROW {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
                ;

lambda_decl     :  lambda_first lambda_cont {System.out.println("Linea " + lexer.getLineNumber() + ": definicion de funcion lambda"); $$.obj = $1;}
                ;

lambda_first    : '(' def_param ')' { $$.obj = renameLambda(); }
                ;

lambda_cont     : '{' l_exec_sent '}' { addFinishLabelToLambdaDecl(); }
                | l_exec_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de llave de inicio en declaracion de lambda");}
                | '{' l_exec_sent {System.out.println("Linea " + (((Token)$1.obj).getNumberLine()) + ": Error: falta de llave de cierre en declaracion de lambda");};
                | l_exec_sent {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de ambas llaves de declaracion de lambda");}
                ;

lamb_func_call  : ID '(' ID ')'
                | ID '(' prefix_var ')'
                | ID '(' int_const ')'
                | ID '(' neg_fl_const ')'
                | ID '(' FL_CONST ')'
                ;

lambda_stmt     : lamb_func_call ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion lambda");}
                | lamb_func_call {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de llamado a funcion lambda");}
                ;

print_stmt      : PRINT '(' expr ')' ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
                | PRINT '(' M_STRING ')' ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
                | PRINT '(' expr ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
                | PRINT '(' M_STRING ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
                | PRINT '(' ')' ';' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de argumento en sentencia de PRINT");}
                ;

for_stmt        : inicio_for cond_for cpo_for {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": sentencia de FOR");}
                ;

inicio_for      : FOR
                ;

cond_for        : '(' ID FROM int_const TO int_const ')' {conditionOfFor( ((Token)$2.obj), ((Token)$4.obj), ((Token)$6.obj) );}
                | ID FROM int_const TO int_const {System.out.println("Linea " + lexer.getLineNumber() + ": falta de ambos parentesis en condicion de FOR");}
                | ID FROM int_const TO int_const ')' {System.out.println("Linea " + lexer.getLineNumber() + ": falta de parentesis de inicio en condicion de FOR");}
                | '(' ID FROM int_const TO int_const {System.out.println("Linea " + lexer.getLineNumber() + ": falta de parentesis de cierre en condicion de FOR");}
                | '(' FROM int_const TO int_const ')' {System.out.println("Linea " + lexer.getLineNumber() + ": falta de identificador de variable en condicion de FOR");}
                | '(' ID int_const TO int_const ')' {System.out.println("Linea " + lexer.getLineNumber() + ": falta de FROM en condicion de FOR");}
                | '(' ID FROM int_const int_const ')' {System.out.println("Linea " + lexer.getLineNumber() + ": falta de TO en condicion de FOR");}
                | '(' ID FROM TO int_const ')' {System.out.println("Linea " + lexer.getLineNumber() + ": falta de primera constante en condicion de FOR");}
                | '(' ID FROM int_const TO ')' {System.out.println("Linea " + lexer.getLineNumber() + ": falta de segunda constante en condicion de FOR");}
                | '(' ID FROM TO ')' {System.out.println("Linea " + lexer.getLineNumber() + ": falta de ambas constantes en condicion de FOR");}
                | error '{' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: en la condición de FOR");}
                ;

cpo_for         : '{' l_exec_sent '}' {bodyOfFor();}
                | '{' '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de cuerpo de FOR");}
                |  error '}' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: cuerpo de FOR");}
                ;

prefix_var      : ID '.' ID { $$.obj = getVariable( ((Token)$1.obj).getLexeme() + "." + ((Token)$3.obj).getLexeme(), true); }
                ;

int_const       : INT_CONST {check_integer_const_bounds_positive( ((Token)$1.obj).getLexeme(), ((Token)$1.obj).getNumberLine()); $$.obj = (Token)$1.obj;}
                | neg_i_const {$$.obj = (Token)$1.obj;}
                ;

neg_fl_const    : '-' FL_CONST {check_float_const_bounds( ((Token)$2.obj), ((Token)$2.obj).getNumberLine()); $$.obj = (Token)$2.obj;}
                ;

neg_i_const     : '-' INT_CONST {check_integer_const_bounds_negative( ((Token)$2.obj), ((Token)$2.obj).getNumberLine()); $$.obj = (Token)$2.obj;}
                ;

factor          : neg_fl_const {$$.obj = null; addFactor((Token)$1.obj);}
                | neg_i_const {$$.obj = null; addFactor((Token)$1.obj);}
                | factor_simple {$$.obj = $1;}
                ;

operador_term   : '*' {addOperatorToPolaca("*");}
                | '/' {addOperatorToPolaca("/");}
                ;

operador_expr   : '+' {addOperatorToPolaca("+");}
                | '-' {addOperatorToPolaca("-");}
                ;

term            : term operador_term factor {$$.obj = null;}
                | term operador_term error {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
                | factor
                ;

expr            : expr operador_expr term {$$.obj = null;}
                | expr term_simple {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en expresion");}
                | expr operador_expr error {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
                | term
                ;

term_simple     : term_simple operador_term factor_simple
                | factor_simple
                ;

factor_simple   : INT_CONST {check_integer_const_bounds_positive( ((Token)$1.obj).getLexeme(), ((Token)$1.obj).getNumberLine()); $$.obj = null; addFactor(((Token)$1.obj));}
                | FL_CONST {$$.obj = null; addFactor(((Token)$1.obj));}
                | ID { $$.obj = addVariableToPolaca( getVariable( ((Token)$1.obj).getLexeme(), false) ); }
                | prefix_var { $$.obj = addVariableToPolaca((Token)$1.obj); }
                | n_func_call { $$.obj = null;}
                ;
%%
    private LexicalAnalyzer lexer;
    private SymbolTable st;
    public Stack<String> pilaExec = new Stack<>();
    public ArrayList<String> polacaInversa;
    public String operadorComparacion;
    //pilas para branching x falso e incondicional para ifs (uso pilas por si hay ifs anidados)
    public Stack<Integer> pilaBF = new Stack<>();
    public Stack<Integer> pilaBIFor = new Stack<>();
    public Stack<Integer> pilaBFFor = new Stack<>();
    public Stack<Integer> pilaBI = new Stack<>();
    public Stack<String> currentForVar = new Stack<>();
    public Stack<Boolean> incrementFlag = new Stack<>();
    public int currentLambdaCounter;
    public String currentLambdaName;
    String returnValue;
    StringBuilder parameterList;
    StringBuilder l_varList;
    StringBuilder l_constList;

    public Parser(LexicalAnalyzer lexer, SymbolTable symboltable, ArrayList<String> polacaInversa){
        this.lexer = lexer;
        this.st = symboltable;
        this.pilaExec.push("MAIN");
        this.polacaInversa = polacaInversa;
    }

    public int yylex(){
        Token token = lexer.getToken();
        yylval = new ParserVal(token); //asignamos token a yllval
        //System.out.println("tipo: " + token.getType() + ". lexema: " + token.getLexeme());
        return token.getType();
    }

    public void yyerror(String s){
            System.out.println("Ha ocurrido un error al intentar reconocer una regla valida del lenguaje.");
    }

    public void check_integer_const_bounds_positive(String intLexeme, int line){
        final double upperBound = (Math.pow(2, 15) - 1);
        //chequear si se pasa de largo, si no se pasa, no pasa nada. Si se pasa de largo: 1. eliminamos 2.acotamos 3.chequeamos si el acotado esta (si esta, le sumamos 1, sino lo agregamos)
        //creo la version sin la I, para parsear
        StringBuilder numberWithoutI = new StringBuilder(intLexeme);
        numberWithoutI.deleteCharAt(numberWithoutI.length()-1);
        int intValue = Integer.parseInt(numberWithoutI.toString());
        if (intValue > upperBound){
            //se paso de largo, elimino el valor agregado mal
            st.deleteSymbol(intLexeme);
            intValue = (int) upperBound;
            StringBuilder maxIntWithI = new StringBuilder(intValue + "I");
            Symbol simboloIntMaximo = st.getSymbol(maxIntWithI.toString());
            //chequeo si la const int casteada ya existe
            if(simboloIntMaximo != null){
                simboloIntMaximo.incrementNumberOfInstances(); //existe, agrego nro instancia
            } else {
                st.putSymbol(maxIntWithI.toString(), new Symbol(maxIntWithI.toString(), null, (float)intValue)); //no existe, la creo
            }
        }
    }

    public void check_integer_const_bounds_negative(Token intToken, int line){
        final double lowerbound = -(Math.pow(2, 15));

        //CHECK DE SI EL OPUESTO POSITIVO ES EL UNICO EXISTENTE (ENTONCES, LO ELIMINA SI ES EL CASO)
        Symbol positiveInt = st.getSymbol(intToken.getLexeme());
        if(positiveInt != null){
            if(positiveInt.getNumberOfInstances() == 1){
                st.deleteSymbol(intToken.getLexeme());
            } else {
                positiveInt.decrementNumberOfInstances();
            }
        }
        StringBuilder negLexeme = new StringBuilder(intToken.getLexeme());
        negLexeme.insert(0, "-");
        Symbol neg_integer_symbol = st.getSymbol(negLexeme.toString());
        //CHECKEO SI EXISTE YA LA CONSTANTE NEGATIVA EN LA TABLA DE SIMBOLOS. Si EXISTE, INCREMENTO INSTANCIAS; SINO, CHECKEO BOUNDS.
        if (neg_integer_symbol != null){
            neg_integer_symbol.incrementNumberOfInstances();
        } else {
            StringBuilder neg_lexeme_without_I = new StringBuilder(negLexeme);
            neg_lexeme_without_I.deleteCharAt(neg_lexeme_without_I.length()-1);
            int negIntValue = Integer.parseInt(neg_lexeme_without_I.toString());
            if (negIntValue < lowerbound){
                System.out.println("Linea " + line + ". Warning: la constante entera se encontraba por fuera del rango de valores válidos. Sera acotada al valor válido más cercano");
                negIntValue = (int) lowerbound;
                negLexeme = new StringBuilder(negIntValue + "I");
                //COMO PUEDE HABER CAMBIADO EL LEXEMA PORQUE SE ACOTO LA CONSTANTE, CHEQUEO SI EXISTE EN LA TABLA DE SIMBOLOS. SI EXISTE, INCREMENTO INSTANCIAS, SINO LA CREO.
                neg_integer_symbol = st.getSymbol(negLexeme.toString());
                if(neg_integer_symbol != null){
                    neg_integer_symbol.incrementNumberOfInstances();
                } else {
                    st.putSymbol(negLexeme.toString(),new Symbol(negLexeme.toString(), null, (float)negIntValue));
                }
            } else {
                //SI NO EXCEDE BOUNDS, NO PUEDE CAMBIAR DE LEXEMA, Y COMO YA CHEQUE SI EXISTE O NO, SIMPLEMENTE LO AGREGO A LA TABLA DE SIMBOLOS
                st.putSymbol(negLexeme.toString(),new Symbol(negLexeme.toString(), null, (float)negIntValue));
            }
            intToken.setLexeme("-" + intToken.getLexeme());
        }
    }

    public void check_float_const_bounds(Token floatToken, int line){
        final double minMantisse = -3.40282347;
        final double maxMantisse = -1.17549435;
        final int minExponent = -38;
        final int maxExponent = 38;
        final double minFloat = -1.17549435e-38;
        final double maxFloat = -3.40282347e+38;
        //CHECK DE SI EL OPUESTO POSITIVO ES EL UNICO EXISTENTE (ENTONCES, LO ELIMINA SI ES EL CASO)
        Symbol positiveFloat = st.getSymbol(floatToken.getLexeme());
        if (positiveFloat.getNumberOfInstances() == 1){
            st.deleteSymbol(positiveFloat.getLexeme());
        } else {
            positiveFloat.decrementNumberOfInstances();
        }
        StringBuilder floatBuilt = new StringBuilder(floatToken.getLexeme()); //hay q importar StringBuilder
        floatBuilt.insert(0, "-"); //le agrego el negativo adelante
        Symbol existingSymbol = st.getSymbol(floatBuilt.toString());
        //CHECKEO SI EXISTE YA LA CONSTANTE NEGATIVA EN LA TABLA DE SIMBOLOS. Si EXISTE, INCREMENTO INSTANCIAS; SINO, CHECKEO BOUNDS.
        if (existingSymbol != null){
            existingSymbol.incrementNumberOfInstances(); //el negativo existe, le aumento la cantidad de instancias
        } else {
            int indexSeparation = floatBuilt.indexOf("F");
            double doubleValue;
            double mantisse = Double.parseDouble(floatBuilt.substring(0, indexSeparation));
            int exponent =  Integer.parseInt(floatBuilt.substring(indexSeparation + 1));
            if (indexSeparation != -1) {
                if (mantisse > minMantisse && exponent <= minExponent) {
                    //se paso de minimo
                    System.out.println("Linea " + line + ". Warning: la constante flotante se encontraba por fuera del rango de valores válidos. Sera acotada al valor válido más cercano");
                    doubleValue = minFloat;
                    floatBuilt = new StringBuilder("-1.17549435F-38");
                } else if (mantisse > maxMantisse && exponent >= maxExponent) {
                    System.out.println("Linea " + line + ". Warning: la constante flotante se encontraba por fuera del rango de valores válidos. Sera acotada al valor válido más cercano");
                    doubleValue = maxFloat;
                    floatBuilt = new StringBuilder("-3.40282347F+38");
                } else {
                    doubleValue = mantisse * Math.pow(10, exponent);
                    if (doubleValue > minFloat && doubleValue != 0.0){
                        System.out.println("Linea " + line + ". Warning: la constante flotante se encontraba por fuera del rango de valores válidos. Sera acotada al valor válido más cercano");
                        doubleValue = minFloat;
                        floatBuilt = new StringBuilder("-1.17549435F-38");
                    } else if (doubleValue < maxFloat){
                        System.out.println("Linea " + line + ". Warning: la constante flotante se encontraba por fuera del rango de valores válidos. Sera acotada al valor válido más cercano");
                        doubleValue = maxFloat;
                        floatBuilt = new StringBuilder("-3.40282347F+38");
                    }
                }
                //COMO PUEDE HABER CAMBIADO EL LEXEMA PORQUE SE ACOTO LA CONSTANTE, CHEQUEO SI EXISTE EN LA TABLA DE SIMBOLOS. SI EXISTE, INCREMENTO INSTANCIAS, SINO LA CREO.
                float floatValue = (float) doubleValue;
                //chequeo si hay que sumar nro instancias de const negativa
                existingSymbol = st.getSymbol(floatBuilt.toString());
                if (existingSymbol != null){
                    existingSymbol.incrementNumberOfInstances();
                } else {
                    st.putSymbol(floatBuilt.toString(), new Symbol(floatBuilt.toString(), null, floatValue));
                }
            } else {
                //LA CONSTANTE NO TIENE EXPONENTE, LA CREO YA QUE NO CAMBIO DE LEXEMA, Y YA CHEQUEE ANTES QUE NO EXISTIA
                doubleValue = Float.parseFloat(floatBuilt.toString());
                float floatValue = (float) doubleValue;
                st.putSymbol(floatBuilt.toString(), new Symbol(floatBuilt.toString(), null, floatValue));
            }
            floatToken.setLexeme("-" + floatToken.getLexeme());
        }
    }

    //FUNCIÓN QUE SE EJECUTA AL DECLARAR VARIABLES (PREGUNTA: deberia retornar algo?)
    void manageNameMangling(Token variable){ //namemangling de variables normales
        //antes, debo eliminar la variable de la tabla de simbolos
        st.deleteSymbol(variable.getLexeme());
        StringBuilder variableInCurrentScope = new StringBuilder(variable.getLexeme() + ":" + pilaExec.peek());
        //ahora chequeo que la variable que se esta declarando no este declarada en el mismo ambito
        if (!st.existSymbol(variableInCurrentScope.toString())){
            //no existe la variable al alcance, debo crearla en el ambito actual
            st.putSymbol(variableInCurrentScope.toString(), new Symbol(variableInCurrentScope.toString(), "variable")); //CHECK SI ESTO ESTA BIEEEN
            if (st.existSymbol(variableInCurrentScope.toString())){
                System.out.println("La variable se agrego correctamente a la tabla de simbolos");
            } else {
                System.out.println("La variable no se agrega con el mismo String, algo raro hay");
            }
            variable.setLexeme(variableInCurrentScope.toString()); //corrige el lexema del token, para que se pueda seguir utilizando en la gramatica
            System.out.println("el manage devuelve: " + variable.getLexeme());
            //System.out.println("Nombre variable: " + variableInCurrentScope);
            //System.out.println("Nombre en token: " + variable.getLexeme());
        } else {
            variable.setLexeme(variableInCurrentScope.toString());
        }
    }

    // FUNCIÓN QUE SE EJECUTA AL DECLARAR FUNCIÓN (primer branch de la función)
    void addScopeToStack(Token funcion, int lineNumber){
        // En el primer branch, en func_init, se agrega el nombre de la función (ahora con name mangling) a la pila
        String latestScope = pilaExec.peek();
        StringBuilder functionName =  new StringBuilder(funcion.getLexeme() + ":" + latestScope);
        parameterList = new StringBuilder();
        if (st.existSymbol(functionName.toString())){
            System.out.println("Linea " + lineNumber  + ": ya existe una función en el mismo ámbito con el nombre: " + funcion.getLexeme());
        } else {
            pilaExec.push(functionName.toString());
            // Eliminar el identificador del identificador solo, crear la funcion (ahora con name mangling, uso y retorno)
            st.deleteSymbol(funcion.getLexeme());
            //agrego la funcion con namemangling correcto a la tabla de simbolo
            st.putSymbol(functionName.toString(), new Symbol(functionName.toString(), "funcion"));
            //le cambio el lexeme al token, para que sea valido de ahi en adelante
            funcion.setLexeme(functionName.toString());
            System.out.println("Cantidad de elementos en la pila: " + pilaExec.size());
            //NUEVO
            //DEBO AGREGAR UN DELIMITADOR DE COMIENZO DE LA FUNCION A LA POLACA INVERSA
            polacaInversa.add(functionName.toString());
        }
    }

    // FUNCIÓN QUE SE EJECUTA AL DECLARAR FUNCION (segundo branch de la función)
    void deleteScopeFromStack(){
        // En el segundo branch, en func_final, se elimina el nombre de la función de la pila
        polacaInversa.add("END " + pilaExec.pop()); //agrego delimitador de fin de funcion
        System.out.println("Cantidad de elementos en la pila: " + pilaExec.size());
    }

    //agrega el parametro formal nuevo (SIRVE PARA DEF_PARAM Y LAMBDA_PARAM)
    String addDefaultFormalParameter(Token formalParameter, String tipoParametro){
        //deberia eliminarse el parametro formal de la tabla de simbolos
        System.out.println("Se borra el parametro: " + formalParameter.getLexeme());
        st.deleteSymbol(formalParameter.getLexeme());
        System.out.println("Elimine el simbolo: " + formalParameter.getLexeme() + st.existSymbol(formalParameter.getLexeme()));
        //ahora debo agregarlo a la tabla de simbolos, ya tengo el ambito dado el scope, asi que hago lo que tengo que hacer
        String latestScope = pilaExec.peek(); //obtengo el ultimo ambito con sus respectivos ámbitos superiores
        StringBuilder nameMangledFormalParameter =  new StringBuilder(formalParameter.getLexeme() + ":" + latestScope);
        //lo agrego en la tabla de simbolos
        if (tipoParametro.equals("def")){
            st.putSymbol(nameMangledFormalParameter.toString(),  new Symbol(nameMangledFormalParameter.toString(), "int", "parametro_formal", "cv")); //que exista otro constructor para parametro formal default
            System.out.println("Se agrego el parametro: " + nameMangledFormalParameter);
        } else {
            st.putSymbol(nameMangledFormalParameter.toString(),  new Symbol(nameMangledFormalParameter.toString(), "lambda", "parametro_formal", "cv")); //que exista otro constructor para parametro formal default
            System.out.println("Se agrego el parametro: " + nameMangledFormalParameter);
        }
        formalParameter.setLexeme(nameMangledFormalParameter.toString()); //corrige el lexeme del token, asi se puede seguir utilizando en el resto de la gramatica
        return  nameMangledFormalParameter.toString(); //NO SE SI DEVOLVERLO O NO? CONSULTAR
    }

    //se ejecuta para CVR PARAM, le cambia el tipo de pasaje de parametros de cv a cvr
    void changeParameterSemantic(Token formalParameter){
        //EL PARAMETRO FORMAL DE TIPO DEF YA EXISTE, SOLO DEBO CAMBIARLE EL TIPO DE PASAJE DE PARAMETRO DE DEFAULT A CVR (DEBERIAMOS CREAR UN CONSTRUCTOR DEFAULT PARA PARAMETROS FORMALES)
        Symbol formalParam = st.getSymbol(formalParameter.getLexeme());
        formalParam.setTipoPasaje("cvr");
    }

    //me debo guardar la posicion cuando inicia la condicion del for, me mandan los tres parametros: ID, const inicio y const final (cond_for)
    void conditionOfFor(Token variable, Token const1, Token const2){
        //primero debo chequear si la variable esta ya existe, no viene prefijada, asi que debe estar declarada localmente.
        String currentScope = pilaExec.peek();
        StringBuilder nombreVariableNameMangled = new StringBuilder(variable.getLexeme() + ":" + currentScope);
        Token tokenVariable = getLocalVariable(nombreVariableNameMangled.toString());
        if (tokenVariable == null){
            //no existe la variable, debo crear
            //ahora debo eliminar ese ID que acaba de ser agregado, y agregar el nuevo namemangleado
            st.deleteSymbol(variable.getLexeme());
            st.putSymbol(nombreVariableNameMangled.toString(), new Symbol(nombreVariableNameMangled.toString(), "variable"));
            //agrego la variable del FOR a la variable global currentForVar, para poder accederla mas tarde.
            currentForVar.push(nombreVariableNameMangled.toString());
            //ahora debo generar las instrucciones de asignacion de la const1 al ID, sin antes, chequear cual es mayor que la otra.
            String nameInitialConstant;
            String nameConditionConstant;
            System.out.println("este es el valor numerico de la constante1: " + st.getSymbol(const1.getLexeme()).getNumericValue());
            System.out.println("este es el valor numerico de la constante2: " + st.getSymbol(const2.getLexeme()).getNumericValue());
            if (st.getSymbol(const1.getLexeme()).getNumericValue() <= st.getSymbol(const2.getLexeme()).getNumericValue()){
                incrementFlag.push(true);
            } else {
                incrementFlag.push(false);
            }
            //ahora al poner la constante, solo utilizo la que es inicial
            polacaInversa.add(const1.getLexeme());
            polacaInversa.add(nombreVariableNameMangled.toString());
            polacaInversa.add(":=");
            //ahora debo guardar la proxima posicion que es cuando empieza la comparacion del FOR, ya que debo volver con salto incondicional cada vez que termina el cuerpo.
            polacaInversa.add(nombreVariableNameMangled.toString());
            pilaBIFor.push(polacaInversa.lastIndexOf(nombreVariableNameMangled.toString())); //me guardo la posicion para el salto incondicional
            polacaInversa.add(const2.getLexeme());
            if (incrementFlag.peek()){
                //debo comparar que const1 sea menor a const2
                polacaInversa.add("<");
            } else {
                //debo comparar que const1 sea mayor a const2
                polacaInversa.add(">");
            }
            polacaInversa.add("");
            pilaBFFor.push(polacaInversa.lastIndexOf("")); //me guardo la posicion para el salto por falso para salir del for cuando sucede
            polacaInversa.add("BF");
        } else {
            System.out.println("Linea " + variable.getNumberLine() + ": Error: redeclaracion de variable local en unidad FOR");
        }
    }

    //se ejecuta cuando se termina de reconocer la regla del for
    void bodyOfFor(){
        //se termina el for, debo sumarle 1 al ID del for, y hacer un salto incondicional al principio del FOR (lo tengo en la pilaBI)
        //genero las instrucciones de la polaca inversa para la suma de la variable del FOR
        String variableAIncrementar = currentForVar.pop();
        polacaInversa.add(variableAIncrementar);
        polacaInversa.add("1I");
        boolean increment = incrementFlag.pop();
        if(increment){
            polacaInversa.add("+");
        }else {
            polacaInversa.add("-");
        }
        polacaInversa.add(variableAIncrementar);
        polacaInversa.add(":=");
        //genero las instrucciones del salto incondicional al inicio de la comparacion del FOR
        polacaInversa.add(String.valueOf(pilaBIFor.pop()));
        polacaInversa.add("BI");
        //genero las instrucciones para rellenar el BF que me quedo suelto (para hacer salto incondicional correctamente)
        int posicionIndiceSalto = pilaBFFor.pop();
        polacaInversa.set(posicionIndiceSalto, String.valueOf(polacaInversa.lastIndexOf("BI")+1));
    }

    //agregar operador de comparacion del if a la polaca inversa
    void firstPartOfIf(){
        //agrego el operador de comparacion del if (la operacion lo precede, asi que la comparacion se daria correctamente)
        polacaInversa.add(operadorComparacion);
        //debo generar el espacio para el branch condicional por falso (BF)
        polacaInversa.add("");
        //antes de agregar el "BF", debo guardar el espacio de branching de la polaca actualmente
        pilaBF.push(polacaInversa.lastIndexOf(""));
        polacaInversa.add("BF");
    }

    //segunda parte del  if
    void secondPartOfIf(){
        //generar espacio para salto incondicional de la segunda rama del IF
        polacaInversa.add("");
        //antes de agregar el "BI", debo guardar el espacio de branching de la polaca actualmente.
        pilaBI.push(polacaInversa.lastIndexOf(""));
        //agrego BI
        polacaInversa.add("BI");
        //relleno el BF anterior ()
        polacaInversa.set(pilaBF.pop(), String.valueOf(polacaInversa.lastIndexOf("BI")+1));
    }

    //tercera parte del if
    void thirdPartOfIf(){
        //debo rellenar el salto incondicional dejado antes en el BI
        polacaInversa.set(pilaBI.pop(), String.valueOf(polacaInversa.size()));
    }

    //ejecutada en la regla return_stmt
    void addFunctionResult(){
        polacaInversa.add("func_result");
        polacaInversa.add(":=");
    }

    //se ejecuta cuando se hace una asignacion de parametro real a parametro formal
    void checkParameters(String parameterReal, String parameterFormal) {
        //si el parametro formal referenciado existe, lo quito de la lista para asegurar que no es referenciado mas de una vez
        //ademas verifico que el parametro real se asignable respecto del tipo de pasaje del parametro formal
        addParameterList(parameterReal, parameterFormal);
        Symbol formalParameterSymbol = st.getSymbol(parameterFormal);
        Symbol realParameterSymbol = st.getSymbol(parameterReal);
        if ( realParameterSymbol.getLexeme().equals("null") && formalParameterSymbol.getTipoPasaje().equals("cvr") ) {
            //si el parametro real que referencia al parametro formal, no es compatible con su tipo de pasaje da error
            System.out.println("Error: el parametro real que referencia al parametro formal: " + formalParameterSymbol.getLexeme() + ", no es compatible con el tipo de pasaje del mismo (cvr).");
        } else if ( !(realParameterSymbol.getLexeme().startsWith("@")) && formalParameterSymbol.getTipoPasaje().equals("lambda")) {
            //si el parametro real que referencia al parametro formal, no es compatible con su tipo de pasaje da error
            System.out.println("Error: el parametro real que referencia al parametro formal: " + formalParameterSymbol.getLexeme() + ", no es compatible con el tipo de pasaje del mismo (lambda).");
        } else if ( realParameterSymbol.getLexeme().startsWith("@") && !(formalParameterSymbol.getTipoPasaje().equals("lambda")) ) {
            //si el parametro real es una lambda pero el formal no es de tipo lambda
            System.out.println("Error: el parametro real es una función lambda que referencia al parametro formal: " + formalParameterSymbol.getLexeme() + ", el cual no es de tipo lambda.");
        } else {
            //construir codigo de polaca, i
            polacaInversa.add(formalParameterSymbol.getLexeme());
            polacaInversa.add(":=");
        }
    }

    //se ejecuta cuando se hace un llamado de funcion
    void checkFunction(Token funcion) {
        Symbol functionSymbol = checkFunctionScope(funcion);
        if (functionSymbol == null) { //si la función no está al alcance da error
            System.out.println("Error: la funcion: " + funcion.getLexeme() + " no está al alcance del ámbito: " + pilaExec.peek());
        } else {
            polacaInversa.add("call " + funcion.getLexeme());
            List<String> parametrosFormales = new ArrayList<>(functionSymbol.getParametersFunc());
            String[] pairs = parameterList.toString().split(";");
            for (String pair : pairs) {
                if (!pair.isEmpty()) { // último split queda vacío
                    String[] parts = pair.split("\\."); // ["a", "x"]
                    String real = parts[0];
                    String formal = parts[1];
                    if (!parametrosFormales.remove(formal)) {
                        //si el parametro formal referenciado no existe en la función entonces da error
                        System.out.println("Error: el parametro formal: " + formal + " no es parte de la funcion: " + funcion.getLexeme() + " o es referenciado por más de un parametro real.");
                    } else {
                        //preguntar si es cvr, si es cvr, hacer asignacion de vuelta.
                        Symbol paramFormal =  st.getSymbol(formal);
                        if (paramFormal.getTipoPasaje().equals("cvr")){
                            polacaInversa.add(formal);
                            polacaInversa.add(real);
                            polacaInversa.add(":=");
                        }
                    }
                }
            }
            if (!parametrosFormales.isEmpty()) {
                System.out.println("Error: se pasaron menos parametros reales de la cantidad de parametros formales que tiene la función");
            } else {
                //esta bien
                polacaInversa.add("func_result"); //se agrega solo el nombre, porque puede ser usado en una asignacion o como parte de una expresion.
            }
        }
    }

    //esta funcion se ejecuta cuando tenemos el return de una funcion (HACER DE NUEVO)
    void saveReturnValueOfFunction(Token expr){
        //debo guardar el valor de retorno de la expresion, si es una variable prefijada o una variable normal (ya en teoria se chequea q este al alcance en niveles inferiores de reglas), debo agregarlo asi nomas. Si es expr compuesta, debo guardarme el valor de esa expresion de alguna manera.
        if (expr.getLexeme() != null){
            //es una variable prefijada o variable sin prefijar, simplemente me guardo el lexema en returnValue
            returnValue = expr.getLexeme();
        } else {
            //
        }
    }

    //es invocada por la funcion checkFunction y se ejecuta al hacer un llamado de funcion
    Symbol checkFunctionScope(Token funcion) {
        StringBuilder funcionAlAlcance = new StringBuilder(funcion.getLexeme());
        String latestScope = pilaExec.peek(); //obtengo el ultimo ambito con sus respectivos ámbitos superiores
        String[] parts = latestScope.split(":"); //divido por partes los ambitos
        Symbol funcionObtenida;
        //ciclo por los ambitos superiores del scope actual para ver si la función esta al alcance
        for(int i=0; i<parts.length; i++){
            funcionAlAlcance.append(parts[i]);
            funcionObtenida = st.getSymbol(funcionAlAlcance.toString());
            if (funcionObtenida != null){ //la funcion esta dentro del ambito alcanzable
                return funcionObtenida;
            }
        }
        //si llego hasta significa que la función que se queria llamar no estaba al alcance
        return null;
    }

    //funcion que se ejecuta al asignar un parametro real a un parametro formal
    void addParameterList(String parametroReal, String parametroFormal) {
        //uso el string parameterList para tener los parametros con el formato: parametroReal1.parametroFormal1;parametroReal2.parametroFormal2; etc
        parameterList.append(parametroReal).append(".").append(parametroFormal).append(";");
    }

    //funcion que se ejecuta en la regla de lista de variables
    void addLvarList(Token variable, boolean first){
        //uso el string l_varList para tener las variables con el formato: variable1.variable2.etc
        if (first) {
            l_varList = new StringBuilder();
        }
        l_varList.append(variable.getLexeme()).append(".");
    }

    //funcion que se ejecuta en la regla de lista de constantes
    void addLconstList(Token constante, boolean first){
        //uso el string l_constList para tener las constantes con el formato: constante1.constante2.etc
        if (first) {
            l_constList = new StringBuilder();
        }
        l_constList.append(constante.getLexeme()).append(".");
    }

    //funcion que se ejecuta al hacer una asignacion multiple
    void checkMassign(){
        //quito los elementos vacios de los string builder
        l_varList.deleteCharAt(l_varList.length() - 1);
        l_constList.deleteCharAt(l_constList.length() - 1);

        //hago arreglos de strings con cada variable separada
        String[] vars = l_varList.toString().split("\\.");
        String[] consts = l_constList.toString().split("\\.");

        // convertimos a ArrayLists
        ArrayList<String> vbles = new ArrayList<>(Arrays.asList(vars));
        ArrayList<String> ctes = new ArrayList<>(Arrays.asList(consts));

        int max;
        //defino la cantidad máxima entre variables o constantes
        if (vars.length < consts.length){
            //mas elementos del lado derecho de la asignacion multiple
            System.out.println("Error: la asignación múltiple posee más constantes a asignar que variables donde asignarlas.");
        } else if (vars.length >= consts.length){
            max = vars.length;
            if (vars.length > consts.length){
                //mas elementos del lado izquierdo de la asignacion multiple
                int inicio = ctes.size();
                System.out.println("Warning: la asignación múltiple posee más variables dónde asignar que constantes asignables, se asignará 0 a las variables paraa las que no haya constantes definidas.");
                for (int j = inicio; j < max; j++) {
                    ctes.add("0I");
                    Symbol cero = st.getSymbol("0I");
                    if (cero != null) {
                        cero.incrementNumberOfInstances();
                    } else {
                        Symbol nuevoCero = new Symbol("0I", null, 0.0f);
                        st.putSymbol("0I", nuevoCero);
                    }
                }
            }
            for (int i = 0; i < max; i++) {
                polacaInversa.add(ctes.get(i));
                polacaInversa.add(vbles.get(i));
                polacaInversa.add(":=");
            }
        }
    }

    //funcion que se ejecuta cuando se declaran variables o cuando se hace una asignacion multiple
    void restartLvarList(){
        l_varList.setLength(0);
    }

    //funcion que se ejecuta cuando se hace una asignacion multiple
    void restartLconstList(){
        l_constList.setLength(0);
    }

    //utilizado al agregar un factor de cualquier tipo a la polaca inversa, previo a esto, debe chequearse que el factor este al alcance de la unidad actual
    void addConstant(Token constant){
        polacaInversa.add(constant.getLexeme());
    }

    //agregar "+", "-", "*", "/" (este no habria que modificarlo en teoria)
    void addOperatorToPolaca(String operador){
        polacaInversa.add(operador);
    }

    // ESTA FUNCION RETORNA EL NOMBRE DE LA VARIABLE LOCAL, PERO CON SU NOMBRE COMPLETO (CON NAME MANGLING) SI EXISTE, SINO DEVUELVE NULL
    Token getLocalVariable(String variable){
        if (st.existSymbol(variable)){
            return new Token(0, variable, true, 0);
        } else {
            return null;
        }
    }

    // ESTA FUNCION RETORNA EL NOMBRE DE LA VARIABLE CON PREFIJADO BUSCADA, PERO CON SU NOMBRE COMPLETO (CON NAME MANGLING) SI EXISTE, SINO DEVUELVE NULL
    Token getVariableAtScopePrefixed(String variableName){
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
                    return new Token(0, nameMangledVariable.toString(), true, 0);
                } else {
                    return null;
                }
            }
        }
        return null;
    }

    //USADA EN LAS REGLAS DONDE APAREZCA UNA VARIABLE PREFIJADA O UNA VARIABLE SIN PREFIJAR (aparace al menos, en los lugares donde se pone las variables en la polaca)
    Token getVariable(String variable, boolean isPrefixed){
        System.out.println("al get llega: " + variable);
        Token varNameMangled;
        if (isPrefixed){
            varNameMangled = getVariableAtScopePrefixed(variable);
        } else {
            varNameMangled = getLocalVariable(variable);
        }
        System.out.println("getVariable " + varNameMangled.getLexeme());
        return varNameMangled;
    }

    Token addVariableToPolaca(Token variable){
        polacaInversa.add(variable.getLexeme());
        System.out.println("add lado derecho " + variable.getLexeme());
        return variable;
    }

    void assignComparator(Token comparador) {
        switch (comparador.getType()) {
            case 257:
                // El comparador es un EQ, número de token 257
                operadorComparacion = "==";
                break;
            case 258:
                // El comparador es un N_EQ, número de token 258
                operadorComparacion = "=!";
                break;
            case 259:
                // El comparador es un LT_OR_EQ
                operadorComparacion = "<=";
                break;
            case 260:
                // El comparador es un GT_OR_EQ
                operadorComparacion = ">=";
                break;
        }
    }

    //funcion que se ejecuta al declarar un parametro formal
    void addFormalParameter(Token parametro) {
        String parameterName = parametro.getLexeme();
        String latestScope =  pilaExec.peek(); //obtengo el ultimo ambito con sus respectivos ámbitos superiores
        st.getSymbol(latestScope).addParameter(parameterName); //agrego el parametro a la lista de parametros formales de la funcion
    }

    //agregar asignacion (:=), previo a esto debe chequearse que el ID este al alcance para hacer (ASSIGN_STMT)
    void addAssignmentOperation(Token variable){
        polacaInversa.add(variable.getLexeme());
        System.out.println("add lado izquierdo " + variable.getLexeme());
        polacaInversa.add(":=");
    }

    //utilizado al agregar un factor de cualquier tipo a la polaca inversa, previo a esto, debe chequearse que el factor este al alcance de la unidad actual
    void addFactor(Token factor){
        polacaInversa.add(factor.getLexeme());
    }

    //utilizado para renombrar lambdas y separar lambdas en la polaca
    String renameLambda(){
        //ingreso en la polaca la etiqueta
        StringBuilder lambdaName = new StringBuilder("@LAMBDA" + currentLambdaCounter);
        currentLambdaCounter++;
        currentLambdaName = lambdaName.toString();
        polacaInversa.add(currentLambdaName);
        return currentLambdaName;
    }

    //agrego etiqueta de finalizacion de lambda
    void addFinishLabelToLambdaDecl(){
        polacaInversa.add("END " + currentLambdaName);
    }
