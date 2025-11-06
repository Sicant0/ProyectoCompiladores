%{
    import lexer.lexicalanalyzer.LexicalAnalyzer;
    import lexer.symboltable.*;
    import lexer.token.Token;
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

var_decl        : INT_TYPE l_var ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": declaracion de variable/s");}
                ;

func_decl       : func_init func_final {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": declaracion de funcion");}
                ;

func_init       : INT_TYPE ID
                | INT_TYPE {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de identificador de funcion");}
                ;

func_final      : '(' l_form_param ')' '{' func_body '}'
                ;


l_form_param    : l_form_param ',' form_param
                | form_param
                ;

form_param      : def_param
                | cvr_param
                | lambda_param
                | ID {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de tipo de parametro formal");}
                ;

def_param       : INT_TYPE ID
                | INT_TYPE {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal");}
                ;

cvr_param       : CVR def_param
                ;

lambda_param    : LAMBDA ID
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

assign_stmt     : ID WA_ASSIGN expr ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": sentencia de asignacion");}
                | prefix_var WA_ASSIGN expr ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": sentencia de asignacion");}
                | ID WA_ASSIGN expr error ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
                | prefix_var WA_ASSIGN expr error ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
                ;

m_assign_stmt   : l_var '=' l_const ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": sentencia de asignacion multiple");}
                | l_var '=' l_const {System.out.println("Linea " + ((Token)$1.obj).getNumberLine()  + ": Error: falta de ';' en sentencia multiple_assign");}
                ;

if_stmt         : IF cond cpo_if {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": sentencia de IF");}
                ;

cpo_if          : cpo_then ENDIF ';'
                | cpo_then ELSE cpo_else ENDIF ';'
                | cpo_then ';' {System.out.println("Linea " + ((Token)$2.obj).getNumberLine() + ": Error: falta de ENDIF en IF sin rama ELSE");}
                | cpo_then ELSE cpo_else ';' {System.out.println("Linea " + ((Token)$4.obj).getNumberLine() + ": Error: falta de ENDIF en IF con rama ELSE");}
                | cpo_then ELSE cpo_else ENDIF {System.out.println("Linea " + ((Token)$4.obj).getNumberLine() + ": Error: falta de ';' en IF con rama ELSE");}
                | cpo_then ENDIF {System.out.println("Linea " + ((Token)$2.obj).getNumberLine() + ": Error: falta de ';' en IF sin rama ELSE");}
                | cpo_then error '}' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: en uno o ambos cuerpos de IF");}
                ;

cpo_then        : '{' l_exec_sent '}'
                | '{' '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de cuerpo en rama de IF");}
                | error '}' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: en cuerpo THEN de IF");}
                ;

cpo_else        : '{' l_exec_sent '}'
                | '{' '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de cuerpo en rama de IF");}
                | error '}' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: en cuerpo ELSE de IF");}
                ;

cond            : '(' expr comparator expr ')'
                | '(' expr comparator expr {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de inicio en condicion de IF");}
                | expr comparator expr ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de cierre en condicion de IF");}
                | expr comparator expr {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ambos parentesis en condicion de IF");}
                | '(' expr term_simple ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en condicion de if");}
                | '(' expr term_simple {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de inicio y de operador en condicion de if");}
                | expr term_simple ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de cierre y de operador en condicion de if");}
                | expr term_simple {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ambos parentesis y de operador en condicion de if");}
                | error '{' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: en la condición de IF");}
                ;

comparator      : EQ
                | N_EQ
                | LT_OR_EQ
                | GT_OR_EQ
                | '>'
                | '<'
                ;

l_var           : l_var ',' ID
                | l_var ID {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre variables en declaracion de variables");}
                | ID
                ;

l_const         : l_const ',' int_const
                | l_const int_const {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre constantes en declaracion de constantes");}
                | int_const
                ;

func_call_stmt  : ID '(' l_real_param ')' ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion");}
                | ID '(' l_real_param ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ';' en sentencia de llamado a funcion");}
                ;

n_func_call     : ID '(' l_real_param ')' {System.out.println("Linea " + lexer.getLineNumber() + ": llamado a funcion");}
                ;

l_real_param    : l_real_param ',' real_param
                | real_param
                ;

real_param      : expr ARROW ID
                | lambda_decl ARROW ID
                | expr ARROW {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
                | lambda_decl ARROW {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
                ;

lambda_decl     : '(' def_param ')' '{' l_exec_sent '}' {System.out.println("Linea " + lexer.getLineNumber() + ": definicion de funcion lambda");}
                | '(' def_param ')' '{' l_exec_sent {System.out.println("Linea " + (((Token)$5.obj).getNumberLine()+1) + ": Error: falta de llave de cierre en declaracion de lambda");}
                | '(' def_param ')' l_exec_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de llave de inicio en declaracion de lambda");}
                | '(' def_param ')' l_exec_sent {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de ambas llaves de declaracion de lambda");}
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

for_stmt        : inicio_for cond_for cpo_for {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": sentencia de FOR*");}
                ;

inicio_for      : FOR
                ;

cond_for        : '(' ID FROM int_const TO int_const ')'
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

cpo_for         : '{' l_exec_sent '}'
                | '{' '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de cuerpo de FOR");}
                |  error '}' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: cuerpo de FOR");}
                ;

prefix_var      : ID '.' ID
                ;

int_const       : INT_CONST {check_integer_const_bounds_positive( ((Token)$1.obj).getLexeme(), ((Token)$1.obj).getNumberLine());}
                | neg_i_const
                ;

neg_fl_const    : '-' FL_CONST {check_float_const_bounds( ((Token)$2.obj).getLexeme(), ((Token)$2.obj).getNumberLine());}
                ;

neg_i_const     : '-' INT_CONST {check_integer_const_bounds_negative( ((Token)$2.obj).getLexeme(), ((Token)$2.obj).getNumberLine());}
                ;

factor          : neg_fl_const
                | neg_i_const
                | factor_simple
                ;

operador_term   : '*'
                | '/'
                ;

operador_expr   : '+'
                | '-'
                ;

term            : term operador_term factor
                | term operador_term error {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
                | factor
                ;

expr            : expr operador_expr term
                | expr term_simple {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en expresion");}
                | expr operador_expr error {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
                | term
                ;

term_simple     : term_simple operador_term factor_simple
                | factor_simple
                ;

factor_simple   : INT_CONST {check_integer_const_bounds_positive( ((Token)$1.obj).getLexeme(), ((Token)$1.obj).getNumberLine());}
                | FL_CONST
                | ID
                | prefix_var
                | n_func_call
                ;
%%

    private LexicalAnalyzer lexer;
    private SymbolTable st;

    public Parser(LexicalAnalyzer lexer, SymbolTable symboltable){
        this.lexer = lexer;
        this.st = symboltable;
    }

    public int yylex(){
        Token token = lexer.getToken();
        yylval = new ParserVal(token); //asignamos token a yllval
        //System.out.println("tipo: " + token.getType() + ". lexema: " + token.getLexeme());
        return token.getType();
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

    public void check_integer_const_bounds_negative(String intLexeme, int line){
        final double lowerbound = -(Math.pow(2, 15));

        //CHECK DE SI EL OPUESTO POSITIVO ES EL UNICO EXISTENTE (ENTONCES, LO ELIMINA SI ES EL CASO)
        Symbol positiveInt = st.getSymbol(intLexeme);
        if(positiveInt != null){
            if(positiveInt.getNumberOfInstances() == 1){
                st.deleteSymbol(intLexeme);
            } else {
                positiveInt.decrementNumberOfInstances();
            }
        }
        StringBuilder negLexeme = new StringBuilder(intLexeme);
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
    }

    public void check_float_const_bounds(String floatLexeme, int line){
        final double minMantisse = -3.40282347;
        final double maxMantisse = -1.17549435;
        final int minExponent = -38;
        final int maxExponent = 38;
        final double minFloat = -1.17549435e-38;
        final double maxFloat = -3.40282347e+38;
        //CHECK DE SI EL OPUESTO POSITIVO ES EL UNICO EXISTENTE (ENTONCES, LO ELIMINA SI ES EL CASO)
        Symbol positiveFloat = st.getSymbol(floatLexeme.toString());
        if (positiveFloat.getNumberOfInstances() == 1){
            st.deleteSymbol(positiveFloat.getLexeme());
        } else {
            positiveFloat.decrementNumberOfInstances();
        }
        StringBuilder floatBuilt = new StringBuilder(floatLexeme); //hay q importar StringBuilder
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
    }

    public void yyerror(String s){
        System.out.println("Ha ocurrido un error al intentar reconocer una regla valida del lenguaje.");
    }