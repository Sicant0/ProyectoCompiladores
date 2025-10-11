%{
    import java.io.*;
    import lexer.lexicalanalyzer.LexicalAnalyzer;
    import lexer.symboltable.SymbolTable;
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
                ;

decl_sent       : var_decl
                | func_decl
                ;

var_decl        : INT_TYPE l_var ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": declaracion de variable/s");}
                | INT_TYPE l_var error ';' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en declaracion de variables");}
                ;

func_decl       : INT_TYPE ID '(' l_form_param ')' '{' func_body '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": declaracion de funcion");}
                | INT_TYPE '(' l_form_param ')' '{' func_body '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de identificador de funcion");}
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

func_body       : l_sent ret_sent
                | ret_sent
                ;

ret_sent        : RETURN '(' expr ')' ';'
                | RETURN '(' expr ')'  {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia return");}
                ;

exec_sent       : if_stmt
                | assign_stmt
                | m_assign_stmt
                | for_stmt
                | func_call_stmt
                | print_stmt
                | lambda_stmt
                ;

l_exec_sent     : l_exec_sent exec_sent
                | exec_sent
                ;

assign_stmt     : ID WA_ASSIGN expr ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de asignacion");}
                | prefix_var WA_ASSIGN expr ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de asignacion");}
                | ID WA_ASSIGN expr error ';' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia assign");}
                | prefix_var WA_ASSIGN expr error ';' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia assign");}
                ;

m_assign_stmt   : l_var '=' l_const ';'
                | l_var '=' l_const error ';' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia multiple_assign");}
                ;

if_stmt         : IF '(' cond ')' '{' l_exec_sent '}' ELSE '{' l_exec_sent '}' ENDIF ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": inicio IF con rama ELSE");}
                | IF '(' cond ')' '{' l_exec_sent '}' ENDIF ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": inicio IF sin rama ELSE");}
                | IF '(' cond ')' '{' l_exec_sent '}' ELSE '{' l_exec_sent '}' ENDIF {System.out.println("Linea " + ((Token)$12.obj).getNumberLine() + ": Error: falta de ';' en IF con rama ELSE");}
                | IF  cond '{' l_exec_sent '}' ELSE '{' l_exec_sent '}' ENDIF ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de ambos parentesis en condicion de IF con rama ELSE");}
                | IF  '(' cond '{' l_exec_sent '}' ELSE '{' l_exec_sent '}' ENDIF ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de parentesis de cierre en condicion de IF con rama ELSE");}
                | IF  cond ')' '{' l_exec_sent '}' ELSE '{' l_exec_sent '}' ENDIF ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de parentesis de inicio en condicion de IF con rama ELSE");}
                | IF '(' cond ')' '{' l_exec_sent '}' ELSE '{' l_exec_sent '}' ';' {System.out.println("Linea " + ((Token)$12.obj).getNumberLine() + ": Error: falta de ENDIF en IF con rama ELSE");}
                | IF '(' cond ')' '{' '}' ELSE '{' l_exec_sent '}' ENDIF ';' {System.out.println("Linea " + (((Token)$5.obj).getNumberLine()+1) + ": Error: falta de cuerpo en primera rama de IF");}
                | IF '(' cond ')' '{' l_exec_sent '}' ELSE '{' '}' ENDIF ';' {System.out.println("Linea " + (((Token)$9.obj).getNumberLine()+1) + ": Error: falta de cuerpo en segunda rama de IF");}
                | IF '(' cond ')' '{' l_exec_sent '}' ENDIF {System.out.println("Linea " + ((Token)$8.obj).getNumberLine() + ": Error: falta de ';' en IF sin rama ELSE");}
                | IF '(' cond ')' '{' '}' ELSE '{''}' ENDIF ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de cuerpo en ambas ramas de IF");}
                | IF  cond '{' l_exec_sent '}' ENDIF ';' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de ambos parentesis en condicion de IF sin rama ELSE");}
                | IF  '(' cond '{' l_exec_sent '}' ENDIF ';'  {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de parentesis de cierre en condicion de IF sin rama ELSE");}
                | IF  cond ')' '{' l_exec_sent '}' ENDIF ';'  {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de parentesis de inicio en condicion de IF sin rama ELSE");}
                | IF '(' cond ')' '{' l_exec_sent '}' ';' {System.out.println("Linea " + ((Token)$8.obj).getNumberLine() + ": Error: falta de ENDIF en IF sin rama ELSE");}
                | IF '(' cond ')' '{' '}' ENDIF ';' {System.out.println("Linea " + (((Token)$5.obj).getNumberLine()+1) + ": Error: falta de cuerpo en IF");}
                ;

cond            : expr comparator expr
                | expr error ')' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de comparador entre expresiones en condicion de if");}
                ;

comparator      : EQ 
                | N_EQ 
                | LT_OR_EQ 
                | GT_OR_EQ
                | '>'
                | '<'
                ;

l_var           : l_var ',' ID
                | l_var ID {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre variables en declacion de variables");}
                | ID
                ;

l_const         : l_const ',' const
                | l_const const {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre constantes en declaracion de constantes");}
                | const
                ;

func_call_stmt  : ID '(' l_real_param ')' ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion");}
                | ID '(' l_real_param ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ';' en sentencia de llamado a funcion");}
                ;

func_call_expr  : n_func_call 
                | lamb_func_call
                ;

n_func_call     : ID '(' l_real_param ')'
                ;

l_real_param    : l_real_param ',' real_param 
                | real_param
                ;

real_param      : normal_param 
                | lambda_decl
                ;

normal_param    : expr ARROW ID
                | expr ARROW {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ';' en sentencia de llamado a funcion");}
                ;

lambda_decl     : '(' def_param ')' '{' l_exec_sent '}'
                | '(' def_param ')' '{' l_exec_sent  error ')'  {System.out.println("Linea " + (((Token)$5.obj).getNumberLine()+1) + ": Error: falta de llave de cierre en declaracion de lambda");}
                | '(' def_param ')' error '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de llave de inicio en declaracion de lambda");}
                | '(' def_param ')' l_exec_sent {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": Error: falta de ambas llaves de declaracion de lambda");}
                ;

lamb_func_call  : ID '(' ID ')' 
                | ID '(' prefix_var ')'
                | ID '(' const ')'
                ;

lambda_stmt     : lamb_func_call ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion lambda");}
                | lamb_func_call error ';' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de llamado a funcion lambda");}
                ;

print_stmt      : PRINT '(' expr ')' ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
                | PRINT '(' M_STRING ')' ';' {System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
                | PRINT '(' expr ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
                | PRINT '(' M_STRING ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
                | PRINT '(' ')' ';' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de argumento en sentencia de PRINT");}
                ;

for_stmt        : FOR '(' ID FROM const TO const ')' '{' l_exec_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": sentencia de FOR");}
                | FOR ID FROM const TO const '{' l_exec_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": falta de ambos parentesis en condicion de FOR");}
                | FOR '(' ID FROM const TO const '{' l_exec_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": falta parentesis de cierre en condicion de FOR");}
                | FOR ID FROM const TO const ')' '{' l_exec_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": falta parentesis de inicio en condicion de FOR");}
                | FOR '(' ID FROM const TO const ')' '{' '}'  {System.out.println("Linea " + (((Token)$9.obj).getNumberLine()+1) + ": falta cuerpo de FOR");}
                | FOR '(' FROM const TO const ')' '{' l_exec_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": falta de identificador de variable de condicion de FOR");}
                | FOR '(' ID const TO const ')' '{' l_exec_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": falta de FROM en FOR");}
                | FOR '(' ID FROM const const ')' '{' l_exec_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": falta de TO en FOR");}
                | FOR '(' ID FROM TO const ')' '{' l_exec_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": falta de primera constante en condicion de FOR");}
                | FOR '(' ID FROM const TO ')' '{' l_exec_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": falta de segunda constante en condicion de FOR");}
                | FOR '(' ID FROM TO ')' '{' l_exec_sent '}' {System.out.println("Linea " + ((Token)$1.obj).getNumberLine() + ": falta de ambas constantes en condicion de FOR");}
                ;

prefix_var      : ID '.' ID
                ;

const           : INT_CONST
                | FL_CONST
                | '-' INT_CONST {}
                | '-' FL_CONST {}
                ;

factor          : const
                | ID
                | prefix_var
                | func_call_expr
                ;

operador_term   : '*'
                | '/'
                ;

operador_expr   : '+'
                | '-'
                ;

term            : term operador_term factor
                | term operador_term error ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
                | factor
                ;

expr            : expr operador_expr term
                | expr error ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en expresion");}
                | expr operador_expr error ')' {System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
                | term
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
        System.out.println("tipo: " + token.getType() + ". lexema: " + token.getLexeme());
        return token.getType();
    }

    public void check_integer_const_bounds(String intLexeme, int line){
        private static final double lowerbound = -(Math.pow(2, 15) - 1);
        //chequear si agregando el - adelante y sacandole el I (construir un nuevo entero negativo), si esta fuera de rango
        StringBuilder newNegativeIntLexeme = "-" + intLexeme
        newNegativeIntLexeme.replace("I", "");
        int negIntValue = Integer.parseInt(newNegativeIntLexeme);
        if (negIntValue < lowerbound){
            {System.out.println("Linea " + line + ": Error: constante entera fuera de rango");}
        } else {
            //hay que hacer algo aca...
        }
    }

    public void check_float_const_bounds(String floatLexeme, int line){
        private static final mantisseMin = -3.40282347 ;
        private static final mantisseMax = -1.17549435 ;
        private static final minExponent = -38;
        private static final maxExponent = 38;
        StringBuilder floatBuilt = floatLexeme; //hay q importar StringBuilder
        floatBuilt.insert(0, "-"); //le agrego el negativo
        int indexSeparation = floatBuilt.indexOf("F");
        double mantisse = Double.parseDouble(floatBuilt.substring(0, indexSeparation));
        int exponent =  Integer.parseInt(floatBuilt.substring(indexSeparation + 1));
        if (exponent < minExponent && mantisse < mantisseMin){
            System.out.println();
        } else if (exponent > maxExponent && mantisse > mantisseMax){
            System.out.println()
        } else {
            //hay q hacer algo aca...
        }
    }

    public void yyerror(String s){
        System.out.println("Ha ocurrido un error en el reconocimiento de una regla del lenguaje");
    }