%{
    import lexer.lexicalanalyzer.LexicalAnalyzer;
    import lexer.symboltable.*;
    import lexer.token.Token;
    import java.util.ArrayList;
    import java.util.Arrays;
    import java.util.Stack;
    import java.util.List;
    import java.util.Queue;
%}


%token EQ N_EQ LT_OR_EQ GT_OR_EQ ARROW WA_ASSIGN IF ELSE ENDIF PRINT RETURN FOR FROM TO LAMBDA INT_TYPE CVR INT_CONST FL_CONST M_STRING ID

%%
program         : ID '{' l_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": inicio de programa");}
                | '{' l_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de identificador de programa"); syntacticErrors[0]++;}
                | ID l_sent '}' {System.out.println("Linea " + (((Token)$1.obj).getNumberLine()+1) + ": Error: falta de llave de inicio de programa"); syntacticErrors[0]++;}
                | ID '{' l_sent {System.out.println("Linea " + (((Token)$3.obj).getNumberLine()+1) + ": Error: falta de llave de cierre de programa"); syntacticErrors[0]++;}
                | ID l_sent {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de ambos delimitadores de programa"); syntacticErrors[0]++;}
                ;

l_sent          : l_sent sent
                | sent
                ;

sent            : exec_sent
                | decl_sent
                | error ';' {System.out.println("Error en la sintaxis de la sentencia. Sincronizo con token ';' en linea: " + ((Token)$2.obj).getNumberLine()); syntacticErrors[0]++;}
                ;

decl_sent       : var_decl
                | func_decl
                ;

var_decl        : INT_TYPE l_var ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": declaracion de variable/s"); checkVarDeclaration(); }
                ;

func_decl       : func_init func_final {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": declaracion de funcion");}
                ;

func_init       : INT_TYPE ID {addScopeToStack((Token)$2.obj, lexer.getLineNumber());}
                | INT_TYPE {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de identificador de funcion"); syntacticErrors[0]++;}
                ;

func_final      : '(' l_form_param ')' '{' func_body '}' {deleteScopeFromStack();}
                ;


l_form_param    : l_form_param ',' form_param
                | form_param
                ;

form_param      : def_param {addFormalParameter((Token)$1.obj);}
                | cvr_param {addFormalParameter((Token)$1.obj);}
                | lambda_param {addFormalParameter((Token)$1.obj);}
                | ID {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de tipo de parametro formal"); syntacticErrors[0]++;}
                ;

def_param       : INT_TYPE ID {addDefaultFormalParameter(((Token)$2.obj), "def"); $$.obj = $2.obj;}
                | INT_TYPE {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal"); syntacticErrors[0]++;}
                ;

cvr_param       : CVR def_param {changeParameterSemantic(((Token)$2.obj)); $$.obj = $2.obj;}
                ;

lambda_param    : LAMBDA ID {addDefaultFormalParameter(((Token)$2.obj), "lambda"); $$.obj = $2.obj;}
                | LAMBDA {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal lambda"); syntacticErrors[0]++;}
                ;

func_body       : l_sent_func ret_sent
                | l_sent_func {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de sentencia de retorno en cuerpo de función."); syntacticErrors[0]++;}
                | ret_sent
                ;

l_sent_func     : l_sent_func func_sent
                | func_sent
                ;

func_sent       : sent
                | lambda_stmt
                ;

ret_sent        : RETURN '(' expr ')' ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia return"); saveReturnValueOfFunction($3.obj);}
                | RETURN '(' expr ')'  {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia return"); syntacticErrors[0]++;}
                ;

exec_sent       : if_stmt
                | assign_stmt
                | m_assign_stmt
                | for_stmt
                | print_stmt
                ;

l_exec_sent     : l_exec_sent exec_sent
                | exec_sent
                ;

assign_stmt     : ID WA_ASSIGN expr ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": sentencia de asignacion"); addAssignmentOperation( getVariable( ((Token)$1.obj).getLexeme(), false, false) );}
                | prefix_var WA_ASSIGN expr ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": sentencia de asignacion"); addAssignmentOperation( getVariable( ((Token)$1.obj).getLexeme(), true, false) );}
                | ID WA_ASSIGN expr error ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
                | prefix_var WA_ASSIGN expr error ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
                ;

m_assign_stmt   : l_var '=' l_const ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": sentencia de asignacion multiple"); checkMassign();}
                | l_var '=' l_const {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": Error: falta de ';' en sentencia multiple_assign"); syntacticErrors[0]++;}
                ;

if_stmt         : IF cond cpo_if {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": sentencia de IF");}
                ;

cpo_if          : cpo_then ENDIF ';' {thirdPartOfIf();}
                | cpo_then ELSE cpo_else ENDIF ';'
                | cpo_then ';' {System.out.println("Linea " + ((Token)$2.obj).getNumberLine() + ": Error: falta de ENDIF en IF sin rama ELSE"); syntacticErrors[0]++;}
                | cpo_then ELSE cpo_else ';' {System.out.println("Linea " + ((Token)$4.obj).getNumberLine() + ": Error: falta de ENDIF en IF con rama ELSE"); syntacticErrors[0]++;}
                | cpo_then ELSE cpo_else ENDIF {System.out.println("Linea " + ((Token)$4.obj).getNumberLine() + ": Error: falta de ';' en IF con rama ELSE"); syntacticErrors[0]++;}
                | cpo_then ENDIF {System.out.println("Linea " + ((Token)$2.obj).getNumberLine() + ": Error: falta de ';' en IF sin rama ELSE"); syntacticErrors[0]++;}
                | cpo_then error '}' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: definicion incorrecta de if"); syntacticErrors[0]++;}
                ;

cpo_then        : '{' l_exec_sent '}' {secondPartOfIf();}
                | '{' '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de cuerpo en rama de IF"); syntacticErrors[0]++;}
                | error '}' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: en cuerpo THEN de IF"); syntacticErrors[0]++;}
                ;

cpo_else        : '{' l_exec_sent '}' {thirdPartOfIf();}
                | '{' '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de cuerpo en rama de IF"); syntacticErrors[0]++;}
                | error '}' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: en cuerpo ELSE de IF"); syntacticErrors[0]++;}
                ;

cond            : '(' expr comparator expr ')' {firstPartOfIf();}
                | '(' expr comparator expr {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de inicio en condicion de IF"); syntacticErrors[0]++;}
                | expr comparator expr ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de cierre en condicion de IF"); syntacticErrors[0]++;}
                | expr comparator expr {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ambos parentesis en condicion de IF"); syntacticErrors[0]++;}
                | '(' expr term_simple ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en condicion de if"); syntacticErrors[0]++;}
                | '(' expr term_simple {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de inicio y de operador en condicion de if"); syntacticErrors[0]++;}
                | expr term_simple ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de cierre y de operador en condicion de if"); syntacticErrors[0]++;}
                | expr term_simple {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ambos parentesis y de operador en condicion de if"); syntacticErrors[0]++;}
                | error '{' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: en la condición de IF"); syntacticErrors[0]++;}
                ;

comparator      : EQ {assignComparator((Token)$1.obj);}
                | N_EQ {assignComparator((Token)$1.obj);}
                | LT_OR_EQ {assignComparator((Token)$1.obj);}
                | GT_OR_EQ {assignComparator((Token)$1.obj);}
                | '>' { operadorComparacion = ">" ;}
                | '<' { operadorComparacion = "<" ;}
                ;

l_var           : l_var ',' ID {manageNameMangling((Token)$3.obj); addLvarList((Token)$3.obj, false);}
                | l_var ID {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre variables en declaracion de variables"); syntacticErrors[0]++;}
                | ID {manageNameMangling((Token)$1.obj); addLvarList((Token)$1.obj, true);}
                ;

l_const         : l_const ',' int_const { System.out.println( "Esto es lo que se llega al $$ en l_const: " + ((Token)$3.obj).getLexeme() ); addLconstList((Token)$3.obj, false); }
                | l_const int_const {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre constantes en declaracion de constantes"); syntacticErrors[0]++;}
                | int_const {System.out.println( "Esto es lo que se llega al $$ en l_const: " + ((Token)$1.obj).getLexeme() ); addLconstList((Token)$1.obj, true); }
                ;

n_func_call     : ID '(' l_real_param ')' {System.out.println("Linea " + lexer.getLineNumber() + ": llamado a funcion");} {checkFunction((Token)$1.obj);}
                ;

l_real_param    : l_real_param ',' real_param
                | real_param
                ;

real_param      : expr ARROW ID {if ($1.obj != null) { System.out.println( "Esto es lo que se llega al $$ en real_param: " + ((Token)$1.obj).getLexeme() );} addParameterList((Token)$1.obj, (Token)$3.obj);}
                | lambda_decl ARROW ID {if ($1.obj != null) { System.out.println( "Esto es lo que se llega al $$ en real_param: " + ((Token)$1.obj).getLexeme() );} addParameterList((Token)$1.obj, (Token)$3.obj);}
                | expr ARROW {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real"); syntacticErrors[0]++;}
                | lambda_decl ARROW {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real"); syntacticErrors[0]++;}
                ;

lambda_decl     :  lambda_first lambda_second lambda_cont {System.out.println("Linea " + lexer.getLineNumber() + ": definicion de funcion lambda"); $$.obj = $1.obj;}
                ;

lambda_first    : '(' { $$.obj = renameLambda(); }
                ;

lambda_second   : def_param ')' { addFormalParamToLambda((Token)$1.obj);}
                ;

lambda_cont     : '{' l_exec_sent '}' { deleteScopeFromStack(); }
                | l_exec_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de llave de inicio en declaracion de lambda"); syntacticErrors[0]++;}
                | '{' l_exec_sent {System.out.println("Linea " + (((Token)$1.obj).getNumberLine()) + ": Error: falta de llave de cierre en declaracion de lambda"); syntacticErrors[0]++;}
                | l_exec_sent {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de ambas llaves de declaracion de lambda"); syntacticErrors[0]++;}
                ;

lamb_func_call  : ID '(' ID ')' { checkLambdaCall( (getVariable( ((Token)$1.obj).getLexeme(), false, false)).getLexeme(), (getVariable( ((Token)$3.obj).getLexeme(), false, false)).getLexeme() );}
                | ID '(' prefix_var ')' { checkLambdaCall( (getVariable( ((Token)$1.obj).getLexeme(), false, false)).getLexeme(), ((Token)$3.obj).getLexeme() );}
                | ID '(' int_const ')' { checkLambdaCall( (getVariable( ((Token)$1.obj).getLexeme(), false, false)).getLexeme(), null);}
                | ID '(' neg_fl_const ')' { checkLambdaCall( (getVariable( ((Token)$1.obj).getLexeme(), false, false)).getLexeme(), null);}
                | ID '(' FL_CONST ')' { checkLambdaCall( (getVariable( ((Token)$1.obj).getLexeme(), false, false)).getLexeme(), null);}
                ;

lambda_stmt     : lamb_func_call ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion lambda");}
                | lamb_func_call {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de llamado a funcion lambda"); syntacticErrors[0]++;}
                ;

print_stmt      : PRINT '(' expr ')' ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT"); funcAddPrintToPolaca(null);}
                | PRINT '(' M_STRING ')' ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT"); funcAddPrintToPolaca( ((Token)$3.obj).getLexeme() );}
                | PRINT '(' expr ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT"); syntacticErrors[0]++;}
                | PRINT '(' M_STRING ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT"); syntacticErrors[0]++;}
                | PRINT '(' ')' ';' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de argumento en sentencia de PRINT"); syntacticErrors[0]++;}
                ;

for_stmt        : inicio_for cond_for cpo_for {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": sentencia de FOR");}
                ;

inicio_for      : FOR
                ;

cond_for        : '(' ID FROM int_const TO int_const ')' {conditionOfFor( ((Token)$2.obj), ((Token)$4.obj), ((Token)$6.obj) );}
                | ID FROM int_const TO int_const {System.out.println("Linea " + lexer.getLineNumber() + ": falta de ambos parentesis en condicion de FOR"); syntacticErrors[0]++;}
                | ID FROM int_const TO int_const ')' {System.out.println("Linea " + lexer.getLineNumber() + ": falta de parentesis de inicio en condicion de FOR"); syntacticErrors[0]++;}
                | '(' ID FROM int_const TO int_const {System.out.println("Linea " + lexer.getLineNumber() + ": falta de parentesis de cierre en condicion de FOR"); syntacticErrors[0]++;}
                | '(' FROM int_const TO int_const ')' {System.out.println("Linea " + lexer.getLineNumber() + ": falta de identificador de variable en condicion de FOR"); syntacticErrors[0]++;}
                | '(' ID int_const TO int_const ')' {System.out.println("Linea " + lexer.getLineNumber() + ": falta de FROM en condicion de FOR"); syntacticErrors[0]++;}
                | '(' ID FROM int_const int_const ')' {System.out.println("Linea " + lexer.getLineNumber() + ": falta de TO en condicion de FOR"); syntacticErrors[0]++;}
                | '(' ID FROM TO int_const ')' {System.out.println("Linea " + lexer.getLineNumber() + ": falta de primera constante en condicion de FOR"); syntacticErrors[0]++;}
                | '(' ID FROM int_const TO ')' {System.out.println("Linea " + lexer.getLineNumber() + ": falta de segunda constante en condicion de FOR"); syntacticErrors[0]++;}
                | '(' ID FROM TO ')' {System.out.println("Linea " + lexer.getLineNumber() + ": falta de ambas constantes en condicion de FOR"); syntacticErrors[0]++;}
                | error '{' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: en la condición de FOR"); syntacticErrors[0]++;}
                ;

cpo_for         : '{' l_exec_sent '}' {bodyOfFor();}
                | '{' '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de cuerpo de FOR"); syntacticErrors[0]++;}
                |  error '}' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: cuerpo de FOR"); syntacticErrors[0]++;}
                ;

prefix_var      : ID '.' ID { $$.obj = getVariable( ((Token)$1.obj).getLexeme() + "." + ((Token)$3.obj).getLexeme(), true, false); }
                ;

int_const       : INT_CONST {check_integer_const_bounds_positive( ((Token)$1.obj).getLexeme(), ((Token)$1.obj).getNumberLine()); $$.obj = $1.obj;}
                | neg_i_const {System.out.println( "Esto es lo que se llega al $$ en int_const: " + ((Token)$1.obj).getLexeme() ); $$.obj = $1.obj;}
                ;

neg_fl_const    : '-' FL_CONST {check_float_const_bounds( ((Token)$2.obj), ((Token)$2.obj).getNumberLine()); if ($1.obj != null) { System.out.println( "Esto es lo que se llega al $$ en neg_fl_const: " + ((Token)$$.obj).getLexeme() );} $$.obj = $2.obj;}
                ;

neg_i_const     : '-' INT_CONST {check_integer_const_bounds_negative( ((Token)$2.obj), ((Token)$2.obj).getNumberLine()); System.out.println( "Esto es lo que se llega al $$ en neg_i_const: " + ((Token)$2.obj).getLexeme() );  $$.obj = $2.obj;}
                ;

factor          : neg_fl_const {$$.obj = null; if ($1.obj != null) { System.out.println( "Esto es lo que se llega al $$ en factor: " + ((Token)$1.obj).getLexeme() );} addFactor((Token)$1.obj);}
                | neg_i_const {$$.obj = null; addFactor((Token)$1.obj);}
                | factor_simple {$$.obj = $1.obj;}
                ;

operador_term   : '*' {$$.sval = "*"; }
                | '/' {$$.sval = "/"; }
                ;

operador_expr   : '+' { $$.sval = "+"; }
                | '-' { $$.sval = "-"; }
                ;

term            : term operador_term factor {$$.obj = null; addOperatorToPolaca($2.sval);}
                | term operador_term error {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion"); syntacticErrors[0]++;}
                | factor {$$.obj = $1.obj; if ($1.obj != null) { System.out.println( "Esto es lo que se llega al $$ en term: " + ((Token)$$.obj).getLexeme() );} }
                ;

expr            : expr operador_expr term {$$.obj = null; addOperatorToPolaca($2.sval); }
                | expr term_simple {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en expresion"); syntacticErrors[0]++;}
                | expr operador_expr error {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion"); syntacticErrors[0]++;}
                | term {$$.obj = $1.obj; if ($1.obj != null) { System.out.println( "Esto es lo que se llega al $$ en expr: " + ((Token)$$.obj).getLexeme() );} }
                ;

term_simple     : term_simple operador_term factor_simple
                | factor_simple
                ;

factor_simple   : INT_CONST {check_integer_const_bounds_positive( ((Token)$1.obj).getLexeme(), ((Token)$1.obj).getNumberLine()); $$.obj = null; addFactor(((Token)$1.obj));}
                | FL_CONST {$$.obj = null; if ($1.obj != null) { System.out.println( "Esto es lo que se llega al $$ en factor simple: " + ((Token)$1.obj).getLexeme() );} addFactor(((Token)$1.obj));}
                | ID { $$.obj = addVariableToPolaca( getVariable( ((Token)$1.obj).getLexeme(), false, false)); System.out.println( "Esto es lo que se asigna al $$: " + ((Token)$$.obj).getLexeme() ); }
                | prefix_var { $$.obj = addVariableToPolaca( ((Token)$1.obj) ); }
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
    public List<Integer> filaExprParamReal = new ArrayList<>();
    public List<String> queueExpression = new ArrayList<>();
    public int currentLambdaCounter;
    public String currentLambdaName;
    String returnValue;
    StringBuilder parameterList = new StringBuilder();
    StringBuilder l_varList;
    StringBuilder l_constList;
    private int[] syntacticErrors;

    public Parser(LexicalAnalyzer lexer, SymbolTable symboltable, ArrayList<String> polacaInversa, int[] amountErrors){
        this.lexer = lexer;
        this.st = symboltable;
        this.pilaExec.push("MAIN");
        this.polacaInversa = polacaInversa;
        syntacticErrors = amountErrors;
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
        }
        intToken.setLexeme("-" + intToken.getLexeme());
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
        }
        floatToken.setLexeme("-" + floatToken.getLexeme());
    }

    //FUNCIÓN QUE SE EJECUTA AL DECLARAR VARIABLES (PREGUNTA: deberia retornar algo?)
    void manageNameMangling(Token variable){ //namemangling de variables normales
        //antes, debo eliminar la variable de la tabla de simbolos (si existe)
        st.deleteSymbol(variable.getLexeme());
        StringBuilder variableInCurrentScope = new StringBuilder(variable.getLexeme() + ":" + pilaExec.peek());
        //setea el token con el lexema en el ambito nuevo, para que luego se chequee su validez.
        variable.setLexeme(variableInCurrentScope.toString());
    }

    // FUNCIÓN QUE SE EJECUTA AL DECLARAR FUNCIÓN (primer branch de la función)
    void addScopeToStack(Token funcion, int lineNumber){
        // En el primer branch, en func_init, se agrega el nombre de la función (ahora con name mangling) a la pila
        String latestScope = pilaExec.peek();
        StringBuilder functionName =  new StringBuilder(funcion.getLexeme() + ":" + latestScope);
        System.out.println("El nombre de la funcion namemangled es: " + functionName.toString());
        if (st.existSymbol(functionName.toString())){
            System.out.println("Linea " + lineNumber  + ": Error: ya existe una función en el mismo ámbito con el nombre: " + funcion.getLexeme());
            syntacticErrors[0]++;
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
            polacaInversa.add("begin " + functionName.toString());
        }
    }

    // FUNCIÓN QUE SE EJECUTA AL DECLARAR FUNCION (segundo branch de la función)
    void deleteScopeFromStack(){
        // En el segundo branch, en func_final, se elimina el nombre de la función de la pila
        polacaInversa.add("end " + pilaExec.pop()); //agrego delimitador de fin de funcion
        System.out.println("Cantidad de elementos en la pila: " + pilaExec.size());
    }

    //agrega el parametro formal nuevo (SIRVE PARA DEF_PARAM Y LAMBDA_PARAM)
    String addDefaultFormalParameter(Token formalParameter, String tipoParametro){
        //deberia eliminarse el parametro formal de la tabla de simbolos
        System.out.println("Se borra el parametro: " + formalParameter.getLexeme());
        st.deleteSymbol(formalParameter.getLexeme());
        System.out.println("Elimine el simbolo: " + formalParameter.getLexeme() + ". Resultado: " + st.existSymbol(formalParameter.getLexeme()));
        //ahora debo agregarlo a la tabla de simbolos, ya tengo el ambito dado el scope, asi que hago lo que tengo que hacer
        String latestScope = pilaExec.peek(); //obtengo el ultimo ambito con sus respectivos ámbitos superiores
        StringBuilder nameMangledFormalParameter =  new StringBuilder(formalParameter.getLexeme() + ":" + latestScope);
        if (!st.existSymbol(nameMangledFormalParameter.toString())) {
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
        } else {
            System.out.println("Linea " + lexer.getLineNumber()  + ": Error: no se puede definir más de una vez un parametro formal con el mismo nombre en una función.");
            syntacticErrors[0]++;
            return null;
        }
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
        Token tokenVariable = getLocalVariable(nombreVariableNameMangled.toString(), true);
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
            polacaInversa.add(nombreVariableNameMangled.toString());
            polacaInversa.add(const1.getLexeme());
            //polacaInversa.add(nombreVariableNameMangled.toString());
            polacaInversa.add(":=");
            //ahora debo guardar la proxima posicion que es cuando empieza la comparacion del FOR, ya que debo volver con salto incondicional cada vez que termina el cuerpo.
            //ACA INSERTO EL ESPACIO VACIO Y EL LABEL
            polacaInversa.add("");
            StringBuilder label = new StringBuilder("l"+(polacaInversa.size()-1));
            polacaInversa.set(polacaInversa.size()-1, label.toString());
            pilaBIFor.push(polacaInversa.size()-1); //guardo la posicion
            polacaInversa.add(nombreVariableNameMangled.toString());
            //pilaBIFor.push(polacaInversa.lastIndexOf(nombreVariableNameMangled.toString())); //me guardo la posicion para el salto incondicional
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
            polacaInversa.add("bf");
        } else {
            System.out.println("Linea " + variable.getNumberLine() + ": Error: redeclaracion de variable local en unidad FOR");
            syntacticErrors[0]++;
        }
    }

    //se ejecuta cuando se termina de reconocer la regla del for
    void bodyOfFor(){
        //se termina el for, debo sumarle 1 al ID del for, y hacer un salto incondicional al principio del FOR (lo tengo en la pilaBI)
        //genero las instrucciones de la polaca inversa para la suma de la variable del FOR
        String variableAIncrementar = currentForVar.pop();
        polacaInversa.add(variableAIncrementar);
        polacaInversa.add(variableAIncrementar);
        polacaInversa.add("1I");
        boolean increment = incrementFlag.pop();
        if(increment){
            polacaInversa.add("+");
        }else {
            polacaInversa.add("-");
        }
        //polacaInversa.add(variableAIncrementar);
        polacaInversa.add(":=");
        //genero las instrucciones del salto incondicional al inicio de la comparacion del FOR
        polacaInversa.add(String.valueOf(pilaBIFor.pop()));
        polacaInversa.add("bi");
        polacaInversa.add("");
        StringBuilder label = new StringBuilder("l"+(polacaInversa.size()-1));
        polacaInversa.set(polacaInversa.size()-1, label.toString());
        //genero las instrucciones para rellenar el BF que me quedo suelto (para hacer salto incondicional correctamente)
        int posicionIndiceSalto = pilaBFFor.pop();
        polacaInversa.set(posicionIndiceSalto, String.valueOf(polacaInversa.size()-1));
    }

    //agregar operador de comparacion del if a la polaca inversa
    void firstPartOfIf(){
        //agrego el operador de comparacion del if (la operacion lo precede, asi que la comparacion se daria correctamente)
        //AGREGADO NUEVO ESTO
        while (!queueExpression.isEmpty()){
            polacaInversa.add(queueExpression.remove(0));
        }
        //ACA TERMINA LO NUEVO AGREGADO
        polacaInversa.add(operadorComparacion);
        //debo generar el espacio para el branch condicional por falso (BF)
        polacaInversa.add("");
        //antes de agregar el "BF", debo guardar el espacio de branching de la polaca actualmente
        pilaBF.push(polacaInversa.lastIndexOf(""));
        polacaInversa.add("bf");
    }

    //segunda parte del  if
    void secondPartOfIf(){
        //generar espacio para salto incondicional de la segunda rama del IF
        polacaInversa.add("");
        //antes de agregar el "BI", debo guardar el espacio de branching de la polaca actualmente.
        pilaBI.push(polacaInversa.lastIndexOf(""));
        //agrego BI
        polacaInversa.add("bi");
        //genero polaca para label de salto
        polacaInversa.add("");
        StringBuilder label = new StringBuilder("l"+(polacaInversa.size()-1));
        polacaInversa.set(polacaInversa.size()-1, label.toString());
        //relleno el BF anterior ()
        polacaInversa.set(pilaBF.pop(), String.valueOf(polacaInversa.lastIndexOf("bi")+1));
    }

    //tercera parte del if
    void thirdPartOfIf(){
        //debo rellenar el salto incondicional dejado antes en el BI
        polacaInversa.set(pilaBI.pop(), String.valueOf(polacaInversa.size()));
        //genero polaca para label de salto
        polacaInversa.add("");
        StringBuilder label = new StringBuilder("l"+(polacaInversa.size()-1));
        polacaInversa.set(polacaInversa.size()-1, label.toString());
    }

    //se ejecuta cuando se hace un llamado de funcion
    void checkFunction(Token funcion) {
        Symbol functionSymbol = checkFunctionScope(funcion);
        if (functionSymbol == null) { //si la función no está al alcance da error
            System.out.println("Linea " + lexer.getLineNumber() + ": Error: la funcion: " + funcion.getLexeme() + " no está al alcance del ámbito: " + pilaExec.peek());
            syntacticErrors[0]++;
        } else {
            /*hago la asignación de IDA de los parametros reales respecto a los parametros reales:
                -->si el parametro formal referenciado existe, lo quito de la lista para asegurar que no es referenciado mas de una vez
                -->ademas verifico que el parametro real se asignable respecto del tipo de pasaje del parametro formal*/

            List<String> parametrosFormales = new ArrayList<>(functionSymbol.getParametersFunc());

            //esto debe eliminarse
            for(String paramFormal : parametrosFormales){
                System.out.println("EL parametro formal de " + functionSymbol.getLexeme() + " es " + paramFormal);
            }
            //lo de arriba debe eliminarse

            StringBuilder parametersCVR = new StringBuilder();
            String[] pairs = parameterList.toString().split(";");
            for (String pair : pairs) {
                if (!pair.isEmpty()) { // último split queda vacío
                    String[] parts = pair.split("\\."); // ["a", "x"]
                    //obtengo el par de parametros: real-formal
                    StringBuilder real = new StringBuilder(parts[0]);
                    StringBuilder formal = new StringBuilder(parts[1]);
                    //ACA ESTA EL ERROR, NO SE DEBE APENDAR EL PILAEXEC ACTUAL AL PARAMETRO FORMAL, SINO EL NOMBRE DE LA FUNCION AL PARAM FORMAL. Y AL REAL TAMPOCO, YA VIENE NAMEMANGLEADO O NULL, DEPENDIENDO.
                    formal.append(":").append(functionSymbol.getLexeme());
                    //real.append(":").append(pilaExec.peek());
                    //formal.append(":").append(pilaExec.peek());

                    //agrego algo que deberia eliminarse
                    System.out.println("Este es el parametro formal que voy a chequear: " + formal.toString());
                    //lo de arriba deberia eliminarse

                    if (!parametrosFormales.remove(formal.toString())) {
                        //si el parametro formal referenciado no existe en la función entonces da error
                        System.out.println("Linea " + lexer.getLineNumber() + ": Error: el parametro formal: " + formal + " no es parte de la funcion: " + funcion.getLexeme() + " o es referenciado por más de un parametro real.");
                        syntacticErrors[0]++;
                    } else {
                        System.out.println("Se elimino el parametro formal de la lista: " + formal.toString());
                        //le agrego al par de parametros su nameMangling y busco sus simbolos
                        Symbol realParameterSymbol = st.getSymbol(real.toString());
                        Symbol formalParameterSymbol = st.getSymbol(formal.toString());

                        if (realParameterSymbol == null) {
                            //expresion, constante o llamado a funcion
                            System.out.println("el tipo de pasaje del formal param es: " + formalParameterSymbol.getTipoPasaje() + " y el formal param es: " + formalParameterSymbol.getLexeme());
                            if ( formalParameterSymbol.getTipoPasaje().equals("cvr") || formalParameterSymbol.getType().equals("lambda")) {
                                //si el parametro real que referencia al parametro formal, no es compatible con su tipo de pasaje da error
                                System.out.println("Linea " + lexer.getLineNumber() + ": Error: el parametro real que referencia al parametro formal: " + formalParameterSymbol.getLexeme() + ", no es compatible con el tipo de pasaje del mismo (cvr) o con el tipo de parametro formal (lambda).");
                                syntacticErrors[0]++;
                            } else {
                                //el parametro real (sea expresion, constante o llamado a funcion) ya se encuentra en la polaca (SE SABE SI ES DE TIPO LAMBDA O NO ACA?)
                                int posicionRellenar = filaExprParamReal.remove(0);
                                System.out.println("Posicion a rellenar: " + posicionRellenar);
                                polacaInversa.set(posicionRellenar, formalParameterSymbol.getLexeme());
                            }
                        } else {
                            System.out.println("El error no pasa por aqui, y aqui llega el parametro formal: " + realParameterSymbol.getLexeme());
                            //variable normal o prefijada y funciones lambda
                            if ( !(realParameterSymbol.getLexeme().startsWith("@")) && formalParameterSymbol.getType().equals("lambda")) {
                                //si el parametro real que referencia al parametro formal, no es compatible con su tipo de pasaje da error
                                System.out.println("Linea " + lexer.getLineNumber() + ": Error: el parametro real que referencia al parametro formal: " + formalParameterSymbol.getLexeme() + ", no es compatible con el tipo de pasaje del mismo (lambda).");
                                syntacticErrors[0]++;
                            } else if ( realParameterSymbol.getLexeme().startsWith("@") && !(formalParameterSymbol.getType().equals("lambda")) ) {
                                //si el parametro real es una lambda pero el formal no es de tipo lambda
                                System.out.println("Linea " + lexer.getLineNumber() + ": Error: el parametro real es una función lambda que referencia al parametro formal: " + formalParameterSymbol.getLexeme() + ", el cual no es de tipo lambda.");
                                syntacticErrors[0]++;
                            } else if ( realParameterSymbol.getLexeme().startsWith("@") && formalParameterSymbol.getType().equals("lambda") ) {
                                //parametro real nombre de lambda y parametro formal lambda NO HAGO NINGUNA ASIGNACION EN LA POLACA (PREGUNTAR)
                                System.out.println("Entro bien el parametro real lambda: " + realParameterSymbol.getLexeme() + " y entra con el parametro formal: " + formalParameterSymbol.getLexeme());
                                formalParameterSymbol.setReferenciaLambda(realParameterSymbol.getLexeme()); //le asigno la referencia de la función lambda al parametro formal
                            } else {
                                //Si es variable prefijada o variable normal, tambien debe rellenar espacios.
                                int posicionRellenar = filaExprParamReal.remove(0);
                                System.out.println("Posicion a rellenar: " + posicionRellenar);
                                polacaInversa.set(posicionRellenar, formalParameterSymbol.getLexeme());

                                System.out.println("El parametro formal " + formalParameterSymbol.getLexeme() + " es de tipo: " + formalParameterSymbol.getTipoPasaje());

                                //para los parametros formales con tipo de pasaje "cvr", guardo el par real-formal en otra lista para luego hacer la asignación de VUELTA
                                if (formalParameterSymbol.getTipoPasaje().equals("cvr")) {
                                    //el par que guardo para hacer la asignación de VUELTA, está nameMangleado
                                    parametersCVR.append(realParameterSymbol.getLexeme()).append(".").append(formalParameterSymbol.getLexeme()).append(";");
                                }
                            }
                        }
                    }
                }
            }

            //hay parametros formales que no fueron referenciados
            if (!parametrosFormales.isEmpty()) {
                System.out.println("Linea " + lexer.getLineNumber() + ": Error: hay parametros formales que no fueron referenciados.");
                syntacticErrors[0]++;
            } else {
                //se agrega la call a la funcion
                polacaInversa.add("call " + functionSymbol.getLexeme());

                //hago la asignación de VUELTA de los parametros reales respecto a los parametros reales:
                String[] pairsCVR = parametersCVR.toString().split(";");
                for (String pairCVR : pairsCVR) {
                    if (!pairCVR.isEmpty()) { // último split queda vacío
                        String[] partsCVR = pairCVR.split("\\."); // ["a", "x"]
                        String realCVR = partsCVR[0];
                        String formalCVR = partsCVR[1];
                        polacaInversa.add(realCVR);
                        polacaInversa.add(formalCVR);
                        //polacaInversa.add(realCVR);
                        polacaInversa.add(":=");
                    }
                }
                StringBuilder retName = new StringBuilder("!RET_VALUE" + "_" + functionSymbol.getLexeme());
                //polacaInversa.add(retName.toString());
                queueExpression.add(retName.toString());
                //polacaInversa.add("!RET_VALUE"); //se agrega solo el nombre, porque puede ser usado en una asignacion o como parte de una expresion.
            }
            //aca se deberia agregar el reseteo de la lista de parametros
            parameterList.setLength(0);
        }

    }

    //esta funcion se ejecuta cuando tenemos el return de una funcion, se ASIGNA A UNA VARIABLE ESPECIAL AUXILIAR EN LA TABLA DE SIMBOLOS, LLAMADO !RET_VALUE
    void saveReturnValueOfFunction(Object expr){
        //debo guardar el valor de retorno de la expresion, si es una variable prefijada o una variable normal (ya en teoria se chequea q este al alcance en niveles inferiores de reglas), debo agregarlo asi nomas. Si es expr compuesta, debo guardarme el valor de esa expresion de alguna manera.
        //polacaInversa.add("!RET_VALUE");
        //polacaInversa.add(":=");

        //CREAR SIMBOLO DE RET_VALUE DE LA FUNCION (ESTAMOS DENTRO DEL SCOPE, EL NOMBRE LO TENGO) Y AGREGARLO A LA FILA
        StringBuilder retName = new StringBuilder("!RET_VALUE" + "_" + pilaExec.peek());
        Symbol retSymbol = new Symbol(retName.toString());
        st.putSymbol(retName.toString(), retSymbol);
        polacaInversa.add(retName.toString());
        while(!queueExpression.isEmpty()){
            polacaInversa.add(queueExpression.remove(0));
        }
        polacaInversa.add(":=");
    }

    //es invocada por la funcion checkFunction y se ejecuta al hacer un llamado de funcion
    Symbol checkFunctionScope(Token funcion) {
        String funcionName = funcion.getLexeme() + ":";
        StringBuilder alcance = new StringBuilder(pilaExec.peek());
        StringBuilder funcionEncontrada = new StringBuilder(funcionName + alcance);
        System.out.println("ambito actual: " + pilaExec.peek());
        String[] parts = alcance.toString().split(":"); //divido por partes los ambitos
        Symbol funcionObtenida;
        //ciclo por los ambitos superiores del scope actual para ver si la función esta al alcance
        for(int i=0; i<parts.length; i++){
            funcionObtenida = st.getSymbol(funcionEncontrada.toString());
            if (funcionObtenida != null){ //la funcion esta dentro del ambito alcanzable
                System.out.println("Devuelvo la funcion obtenida al alcance: " + funcionObtenida.getLexeme());
                return funcionObtenida;
            }
            // Quitar el primer scope (hasta el primer ':')
            int pos = funcionEncontrada.indexOf(":");
            if (pos != -1) {
                funcionEncontrada.delete(0, pos + 1); // elimina "scope1:"
            }
        }
        //si llego hasta significa que la función que se queria llamar no estaba al alcance
        return null;
    }

    //funcion que se ejecuta al asignar un parametro real a un parametro formal
    void addParameterList(Token parameterReal, Token parameterFormal) {
        //uso el string parameterList para tener los parametros con el formato: parametroReal1.parametroFormal1;parametroReal2.parametroFormal2; etc
        String parametroReal;
        String parametroFormal = parameterFormal.getLexeme();

        if (parameterReal != null) {
            //variables normales o prefijadas o funciones lambda
            parametroReal = parameterReal.getLexeme();
            System.out.println("Aca el parametro real no es null y es: " + parametroReal);
            if (!parameterReal.getLexeme().startsWith("@")){
                polacaInversa.add("");
                filaExprParamReal.add(polacaInversa.size()-1); //guardas en la pila, la posicion donde deberia agregar el nombre del parametro formal a asignar
                String expr;
                String retExpr = null;
                while(!queueExpression.isEmpty()){
                    expr = queueExpression.remove(0);
                    if (!expr.startsWith("!RET_VALUE")){
                        polacaInversa.add(expr);
                    } else {
                        retExpr = expr;
                    }
                }
                polacaInversa.add(":=");
                if (retExpr != null){
                    queueExpression.add(retExpr);
                }
            }
        } else {
            parametroReal = "null";
            polacaInversa.add("");
            filaExprParamReal.add(polacaInversa.size()-1); //guardas en la pila, la posicion donde deberia agregar el nombre del parametro formal a asignar
            //ACA INSERTO EL DUMP DE EXPRESSIONSTACK
            String expr;
            String retExpr = null;
            while(!queueExpression.isEmpty()){ //
                expr = queueExpression.remove(0);
                polacaInversa.add(expr);
                /*if (!expr.startsWith("!RET_VALUE")){
                    polacaInversa.add(expr);
                } else {
                    retExpr = expr;
                }*/
            }
            polacaInversa.add(":=");
            /*if (retExpr != null){
                queueExpression.add(retExpr);
            }*/
            System.out.println("Aca el parametro real que llega pelado es null si se ejecuta esto");
        }
        parameterList.append(parametroReal).append(".").append(parametroFormal).append(";");
    }

    //funcion que se ejecuta en la regla de declaración de variables (var_decl)
    void checkVarDeclaration(){
        //quito el elemento vacio del string builder en una copia de la lista de variables (para poder hacerlo en otros metodos)
        StringBuilder l_varListCopy = new StringBuilder(l_varList.toString());
        l_varListCopy.deleteCharAt(l_varListCopy.length() - 1);

        //hago un arreglo de strings con cada variable separada
        String[] vars = l_varListCopy.toString().split("\\.");

        //convertimos a ArrayList
        ArrayList<String> vbles = new ArrayList<>(Arrays.asList(vars));

        //evaluo una por una las variables que se quieren declarar para ver si ya han sido declaradas
        for (int i = 0; i < vbles.size(); i++) {
            String v = vbles.get(i);
            //ahora chequeo que la variable que se esta declarando no este declarada en el mismo ambito
            if (!st.existSymbol(v)){
                //no existe la variable al alcance, debo crearla en el ambito actual
                st.putSymbol(v, new Symbol(v, "variable")); //CHECK SI ESTO ESTA BIEEEN
                if (st.existSymbol(v)){
                    System.out.println("La variable se agrego correctamente a la tabla de simbolos");
                } else {
                    System.out.println("La variable no se agrega con el mismo String, algo raro hay");
                }
                System.out.println("el varDeclaration devuelve: " + v);
                //System.out.println("Nombre variable: " + variableInCurrentScope);
                //System.out.println("Nombre en token: " + variable.getLexeme());
            } else {
                System.out.println("Error de re-declaración: la variable " + v + " ya ha sido declarada.");
                syntacticErrors[0]++;
                break;
            }
        }

        //limpio la lista de variables
        restartLvarList();
    }

    //funcion que se ejecuta en la regla de lista de variables (l_var)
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
        //quito los elementos vacios de los string builder en una copia de las listas (para poder hacerlo en otros metodos)
        StringBuilder l_varListCopy = new StringBuilder(l_varList.toString());
        StringBuilder l_constListCopy = new StringBuilder(l_constList.toString());
        l_varListCopy.deleteCharAt(l_varListCopy.length() - 1);
        l_constListCopy.deleteCharAt(l_constListCopy.length() - 1);

        //hago arreglos de strings con cada variable separada
        String[] vars = l_varListCopy.toString().split("\\.");
        String[] consts = l_constListCopy.toString().split("\\.");

        // convertimos a ArrayLists
        ArrayList<String> vbles = new ArrayList<>(Arrays.asList(vars));
        ArrayList<String> ctes = new ArrayList<>(Arrays.asList(consts));

        int max;
        //defino la cantidad máxima entre variables o constantes
        if (vars.length < consts.length){
            //mas elementos del lado derecho de la asignacion multiple
            System.out.println("Error: la asignación múltiple posee más constantes a asignar que variables donde asignarlas.");
            syntacticErrors[0]++;
        } else if (vars.length >= consts.length){
            max = vars.length;
            if (vars.length > consts.length){
                //mas elementos del lado izquierdo de la asignacion multiple
                int inicio = ctes.size();
                System.out.println("Warning: la asignación múltiple posee más variables dónde asignar que constantes asignables, se asignará 0 a las variables para las que no haya constantes definidas.");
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
                System.out.println("A la variable " + vbles.get(i) + " le asigno la constante " + ctes.get(i));
                polacaInversa.add(ctes.get(i));
                polacaInversa.add(vbles.get(i));
                polacaInversa.add(":=");
            }
        }
        restartLvarList();
        restartLconstList();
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
        queueExpression.add(operador);
        //polacaInversa.add(operador);
    }

    // ESTA FUNCION RETORNA EL NOMBRE DE LA VARIABLE LOCAL, PERO CON SU NOMBRE COMPLETO (CON NAME MANGLING) SI EXISTE, SINO DEVUELVE NULL
    Token getLocalVariable(String variable, boolean isNameMangled){
        StringBuilder nameMangledVariable = new StringBuilder(variable);
        if (!isNameMangled){
           nameMangledVariable.append(":" + pilaExec.peek());
        }
        if (st.existSymbol(nameMangledVariable.toString())){
            return new Token(0, nameMangledVariable.toString(), true, 0);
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
        for(int i=1; i<parts.length; i++){
            if (parts[i].equals(prefix)){ //el prefijo esta dentro del ambito alcanzable
                //for anidado para generar la variable namemangled
                StringBuilder nameMangledVariable = new StringBuilder(bareVariableName);
                for (int j=i; j<parts.length; j++){
                    // Los ámbitos del name mangling son los correspondientes a donde la variable se define, NO donde se usa
                    nameMangledVariable.append(":" + parts[j]);
                }
                System.out.println("Esta es la variable namemangleada: " + nameMangledVariable);
                //chequea si la variable con name mangle existe en el ambito donde debe buscarla
                if(st.existSymbol(nameMangledVariable.toString())){
                    System.out.println("La variable prefijada se encuentra y es: " + nameMangledVariable.toString());
                    return new Token(0, nameMangledVariable.toString(), true, 0);
                } else {
                    System.out.println("Linea " + lexer.getLineNumber() + ": Error: la variable prefijada no ha sido declarada aun en el ambito indicado.");
                    syntacticErrors[0]++;
                    return null;
                }
            }
        }
        System.out.println("Linea " + lexer.getLineNumber() + ": Error: la variable prefijada no esta al alcance en ambitos superiores.");
        syntacticErrors[0]++;
        return null;
    }

    //USADA EN LAS REGLAS DONDE APAREZCA UNA VARIABLE PREFIJADA O UNA VARIABLE SIN PREFIJAR (aparace al menos, en los lugares donde se pone las variables en la polaca)
    Token getVariable(String variable, boolean isPrefixed, boolean isNameMangled){
        System.out.println("al get llega: " + variable);
        Token varNameMangled;
        if (isPrefixed){
            varNameMangled = getVariableAtScopePrefixed(variable);
        } else {
            varNameMangled = getLocalVariable(variable, isNameMangled);
        }
        if (varNameMangled != null){
            System.out.println("getVariable " + varNameMangled.getLexeme());
        }
        return varNameMangled;
    }

    Token addVariableToPolaca(Token variable){
        if (variable != null){
            queueExpression.add(variable.getLexeme());
            //polacaInversa.add(variable.getLexeme());
            System.out.println("add lado derecho " + variable.getLexeme());
        } else {
            //polacaInversa.add("null");
            queueExpression.add("null");
        }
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
        //ahora agrego el parametroformal namemangled a la funcion en la tabla de simbolos
        Symbol funcSymbol = st.getSymbol(pilaExec.peek());
        if (funcSymbol != null) {
            funcSymbol.addParameter(parametro.getLexeme());
            System.out.println("El parametro formal se agrego bien nashe y es: " + parametro.getLexeme());
        } else {
            System.out.println("El parametro formal no se agrego bien nashe");
        }
    }

    //agregar asignacion (:=), previo a esto debe chequearse que el ID este al alcance para hacer (ASSIGN_STMT)
    void addAssignmentOperation(Token variable){
        if (variable != null){
            polacaInversa.add(variable.getLexeme());
            while(!queueExpression.isEmpty()){
                polacaInversa.add(queueExpression.remove(0));
            }
            //polacaInversa.add(variable.getLexeme());
            //System.out.println("add lado izquierdo " + variable.getLexeme());
        } else {
            System.out.println("Linea " + lexer.getLineNumber() + ": Error: la variable a asignar en la operacion de asignacion no ha sido declarada.");
            syntacticErrors[0]++;
            polacaInversa.add("null");
            queueExpression.clear(); //se limpia
        }
        polacaInversa.add(":=");
    }

    //utilizado al agregar un factor de cualquier tipo a la polaca inversa, previo a esto, debe chequearse que el factor este al alcance de la unidad actual
    void addFactor(Token factor){
        queueExpression.add(factor.getLexeme());
       //polacaInversa.add(factor.getLexeme());
    }

    //utilizado para renombrar lambdas y separar lambdas en la polaca (SE EJECUTA EN LAMBDA_FIRST)
    Token renameLambda(){
        //ingreso en la polaca la etiqueta
        StringBuilder lambdaName = new StringBuilder("@LAMBDA" + currentLambdaCounter);
        currentLambdaCounter++;
        currentLambdaName = lambdaName.toString();
        Token newLambda = new Token(0, lambdaName.toString(), true, 0);
        addScopeToStack(newLambda, lexer.getLineNumber());
        //ahora debo agregar la funcion lambda a la tabla de simbolos, y con el, su unico parametro formal default
        Symbol lambdaSymbol = new Symbol(lambdaName.toString(), "funcion_lambda");
        lambdaSymbol.setTipoDevuelto(null);
        return newLambda;
    }

    void addFormalParamToLambda(Token paramFormal){
        Symbol symbolLambdaFunc = st.getSymbol(pilaExec.peek());
        symbolLambdaFunc.addParameter(paramFormal.getLexeme());
    }

    //ESTA FUNCION DEBERIA EJECUTARSE EN LA REGLA (lamb_func_call)
    void checkLambdaCall(String formalParamName, String realParamName){
        Symbol symbolFormalParamLambda = st.getSymbol(formalParamName);
        if (symbolFormalParamLambda == null){
            //no existe siquiera el parametro indicado de la funcion, error.
            System.out.println("Linea " + lexer.getLineNumber() + ": Error: el parametro formal indicado no existe.");
            syntacticErrors[0]++;
        } else {
            //existe el param formal, hay que chequear que sea de tipo lambda
            if (symbolFormalParamLambda.getType().equals("lambda")) {
                /*check para ver si tengo q agregar realParam o no, si es constante ya fue agregado y no debo hacer nada.
                if (realParamName != null){
                    polacaInversa.add(realParamName);
                }
                //codigo para encontrar la funcion lambda y obtener el nombre propio de ella
                String lambdaName = symbolFormalParamLambda.getReferenciaLambda();
                Symbol lambdaSymbol = st.getSymbol(lambdaName);
                //obtengo el unico parametro formal de la func
                List<String> lambdaParam = lambdaSymbol.getParametersFunc();
                String formalParamFromLambda = lambdaParam.get(0);
                //CODIGO COMUN TANTO SI ES EXPR O SI ES UNA VARIABLE
                polacaInversa.add(formalParamFromLambda);
                polacaInversa.add(":=");*/
                //en teoria, la asignacion de los parametros formalesdebe hacer por llamado obteniendo el nombre del lambda
                polacaInversa.add("CALL " + formalParamName);
            } else {
                System.out.println("Linea " + lexer.getLineNumber() + ": Error: el parametro formal indicado no es de tipo lambda.");
                syntacticErrors[0]++;
            }
        }
    }

    void funcAddPrintToPolaca(String mString){
        //cualquier cosa que haya antes, excepto que sea un M_STRING, esta en la polaca
        //polacaInversa.add("print");
        while(!queueExpression.isEmpty()){
            polacaInversa.add(queueExpression.remove(0));
        }
        if (mString != null){
            polacaInversa.add(mString);
        }
        polacaInversa.add("print");
    }
