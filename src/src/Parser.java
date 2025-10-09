//### This file created by BYACC 1.8(/Java extension  1.15)
//### Java capabilities added 7 Jan 97, Bob Jamison
//### Updated : 27 Nov 97  -- Bob Jamison, Joe Nieten
//###           01 Jan 98  -- Bob Jamison -- fixed generic semantic constructor
//###           01 Jun 99  -- Bob Jamison -- added Runnable support
//###           06 Aug 00  -- Bob Jamison -- made state variables class-global
//###           03 Jan 01  -- Bob Jamison -- improved flags, tracing
//###           16 May 01  -- Bob Jamison -- added custom stack sizing
//###           04 Mar 02  -- Yuval Oren  -- improved java performance, added options
//###           14 Mar 02  -- Tomas Hurka -- -d support, static initializer workaround
//### Please send bug reports to tom@hukatronic.cz
//### static char yysccsid[] = "@(#)yaccpar	1.8 (Berkeley) 01/20/90";






//#line 1 "grammar.y"

    import java.io.*;
    import lexer.lexicalanalyzer.LexicalAnalyzer;
    import lexer.symboltable.SymbolTable;
    import lexer.token.Token;
//#line 23 "Parser.java"




public class Parser
{

boolean yydebug;        //do I want debug output?
int yynerrs;            //number of errors so far
int yyerrflag;          //was there an error?
int yychar;             //the current working character

//########## MESSAGES ##########
//###############################################################
// method: debug
//###############################################################
void debug(String msg)
{
  if (yydebug)
    System.out.println(msg);
}

//########## STATE STACK ##########
final static int YYSTACKSIZE = 500;  //maximum stack size
int statestk[] = new int[YYSTACKSIZE]; //state stack
int stateptr;
int stateptrmax;                     //highest index of stackptr
int statemax;                        //state when highest index reached
//###############################################################
// methods: state stack push,pop,drop,peek
//###############################################################
final void state_push(int state)
{
  try {
		stateptr++;
		statestk[stateptr]=state;
	 }
	 catch (ArrayIndexOutOfBoundsException e) {
     int oldsize = statestk.length;
     int newsize = oldsize * 2;
     int[] newstack = new int[newsize];
     System.arraycopy(statestk,0,newstack,0,oldsize);
     statestk = newstack;
     statestk[stateptr]=state;
  }
}
final int state_pop()
{
  return statestk[stateptr--];
}
final void state_drop(int cnt)
{
  stateptr -= cnt; 
}
final int state_peek(int relative)
{
  return statestk[stateptr-relative];
}
//###############################################################
// method: init_stacks : allocate and prepare stacks
//###############################################################
final boolean init_stacks()
{
  stateptr = -1;
  val_init();
  return true;
}
//###############################################################
// method: dump_stacks : show n levels of the stacks
//###############################################################
void dump_stacks(int count)
{
int i;
  System.out.println("=index==state====value=     s:"+stateptr+"  v:"+valptr);
  for (i=0;i<count;i++)
    System.out.println(" "+i+"    "+statestk[i]+"      "+valstk[i]);
  System.out.println("======================");
}


//########## SEMANTIC VALUES ##########
//public class ParserVal is defined in ParserVal.java


String   yytext;//user variable to return contextual strings
ParserVal yyval; //used to return semantic vals from action routines
ParserVal yylval;//the 'lval' (result) I got from yylex()
ParserVal valstk[];
int valptr;
//###############################################################
// methods: value stack push,pop,drop,peek.
//###############################################################
void val_init()
{
  valstk=new ParserVal[YYSTACKSIZE];
  yyval=new ParserVal();
  yylval=new ParserVal();
  valptr=-1;
}
void val_push(ParserVal val)
{
  if (valptr>=YYSTACKSIZE)
    return;
  valstk[++valptr]=val;
}
ParserVal val_pop()
{
  if (valptr<0)
    return new ParserVal();
  return valstk[valptr--];
}
void val_drop(int cnt)
{
int ptr;
  ptr=valptr-cnt;
  if (ptr<0)
    return;
  valptr = ptr;
}
ParserVal val_peek(int relative)
{
int ptr;
  ptr=valptr-relative;
  if (ptr<0)
    return new ParserVal();
  return valstk[ptr];
}
final ParserVal dup_yyval(ParserVal val)
{
  ParserVal dup = new ParserVal();
  dup.ival = val.ival;
  dup.dval = val.dval;
  dup.sval = val.sval;
  dup.obj = val.obj;
  return dup;
}
//#### end semantic value section ####
public final static short EQ=257;
public final static short N_EQ=258;
public final static short LT_OR_EQ=259;
public final static short GT_OR_EQ=260;
public final static short ARROW=261;
public final static short WA_ASSIGN=262;
public final static short IF=263;
public final static short ELSE=264;
public final static short ENDIF=265;
public final static short PRINT=266;
public final static short RETURN=267;
public final static short FOR=268;
public final static short FROM=269;
public final static short TO=270;
public final static short LAMBDA=271;
public final static short INT_TYPE=272;
public final static short CVR=273;
public final static short INT_CONST=274;
public final static short FL_CONST=275;
public final static short M_STRING=276;
public final static short ID=277;
public final static short YYERRCODE=256;
final static short yylhs[] = {                           -1,
    0,    0,    0,    0,    0,    1,    1,    2,    2,    4,
    4,    5,    5,    6,    6,    8,    8,   10,   10,   10,
   10,   11,   11,   12,   13,   13,    9,    9,   14,   14,
    3,    3,    3,    3,    3,    3,    3,   23,   23,   17,
   17,   17,   17,   18,   18,   16,   16,   16,   16,   16,
   16,   16,   16,   16,   16,   16,   16,   16,   16,   16,
   16,   26,   26,   27,   27,   27,   27,   27,   27,    7,
    7,    7,   25,   25,   25,   20,   20,   30,   30,   31,
   29,   29,   33,   33,   34,   34,   35,   35,   35,   35,
   32,   32,   32,   22,   22,   21,   21,   21,   21,   21,
   19,   19,   19,   19,   19,   19,   19,   19,   19,   19,
   19,   24,   28,   28,   28,   28,   36,   36,   36,   36,
   37,   37,   38,   38,   39,   39,   39,   15,   15,   15,
   15,
};
final static short yylen[] = {                            2,
    4,    3,    3,    3,    2,    2,    1,    1,    1,    1,
    1,    3,    4,    8,    7,    3,    1,    1,    1,    1,
    1,    2,    1,    2,    2,    1,    2,    1,    5,    4,
    1,    1,    1,    1,    1,    1,    1,    2,    1,    4,
    4,    5,    5,    4,    5,   13,    9,   12,   11,   12,
   12,   12,   12,   12,    8,   11,    7,    8,    8,    8,
    8,    3,    3,    1,    1,    1,    1,    1,    1,    3,
    2,    1,    3,    2,    1,    5,    4,    1,    1,    4,
    3,    1,    1,    1,    3,    2,    6,    7,    5,    4,
    4,    4,    4,    2,    3,    5,    5,    4,    4,    4,
   11,    9,   10,   10,   10,   10,   10,   10,   10,   10,
    9,    3,    1,    1,    2,    2,    1,    1,    1,    1,
    1,    1,    1,    1,    3,    4,    1,    3,    3,    4,
    1,
};
final static short yydefred[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    7,    8,    9,   10,   11,    0,   31,   32,   33,   34,
   35,   36,   37,    0,    0,    0,  113,  114,    0,    0,
    0,    0,  119,    0,  117,  120,   78,   79,  127,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    3,    6,   71,    0,    0,    0,    0,   94,    2,    0,
    0,  115,  116,    0,   64,   65,   66,   67,   68,   69,
  124,  123,    0,    0,    0,    0,  121,  122,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,   21,
    0,   17,   18,   19,   20,    0,   12,    0,    0,    0,
    0,    0,    0,    0,   82,   83,   84,  112,    1,   70,
    0,   75,    0,   95,    0,    0,    0,    0,    0,    0,
    0,   39,    0,    0,    0,  125,    0,  100,    0,    0,
    0,    0,    0,    0,    0,   25,   22,   24,    0,    0,
   13,    0,   40,   91,    0,    0,   92,   93,    0,    0,
    0,   44,    0,   74,    0,   41,   80,    0,    0,  130,
    0,   38,    0,  126,   97,  129,   96,    0,    0,    0,
    0,    0,    0,    0,   16,   42,    0,   85,   76,   81,
   45,   73,   43,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
   28,    0,    0,    0,    0,    0,    0,    0,    0,    0,
   57,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,   27,   15,   89,    0,    0,   58,
    0,   61,    0,    0,   60,    0,    0,   59,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   14,    0,
    0,   87,    0,    0,    0,    0,   47,    0,    0,  102,
    0,    0,  111,    0,    0,    0,    0,    0,    0,    0,
   88,    0,    0,    0,    0,    0,    0,    0,  104,  106,
  109,  110,  103,  105,    0,  108,  107,   29,    0,   56,
    0,    0,    0,   49,    0,  101,   50,   53,   54,    0,
   52,   51,   46,
};
final static short yydgoto[] = {                          3,
  199,   11,  122,   13,   14,   15,   16,   91,  200,   92,
   93,   94,   95,  201,  101,   17,   18,   19,   20,   21,
   22,   23,  123,   24,  111,   34,   73,   35,  104,   36,
   37,   25,  105,  106,  107,   39,   79,   74,   40,
};
final static short yysindex[] = {                       -96,
  153,  263,    0,  -38,  -23,  -37,  -35,   -3,  263,  177,
    0,    0,    0,    0,    0,  -20,    0,    0,    0,    0,
    0,    0,    0, -228,  -36,  192,    0,    0,   13,   74,
 -194,  334,    0,  -10,    0,    0,    0,    0,    0,   32,
   61, -191, -229,   77, -206,  -31,   74,  -30, -182,  193,
    0,    0,    0, -173,   19,   74,   76,    0,    0,  -30,
   -5,    0,    0,   82,    0,    0,    0,    0,    0,    0,
    0,    0,   74,   65, -113,   33,    0,    0,   70,  119,
  111,   44,   19,   19,  -41, -206,  -83,  -78,  -80,    0,
   55,    0,    0,    0,    0,  150,    0,   48,  335,  -80,
  132,  164,  172,   56,    0,    0,    0,    0,    0,    0,
  -26,    0,   71,    0,   84, -113,   96,    0,  -13,  174,
   32,    0,  228, -113,  180,    0,  167,    0,  182,  256,
   46,   52,   37,   60,   88,    0,    0,    0,  208, -206,
    0,  -21,    0,    0,  309,   91,    0,    0,  293,  -24,
  314,    0,   19,    0,    3,    0,    0,  229,  236,    0,
 -156,    0,  246,    0,    0,    0,    0,   19,   19,  -19,
   58,   19,  260,  282,    0,    0,  176,    0,    0,    0,
    0,    0,    0,  -85,  -53,  253,  269,  323,  -33,   -2,
  357,  280,  369,   15,  370,  381,  282,  374,  282,  301,
    0,  302, -113, -113,  305,  372,  306,  375,  -48, -113,
    0,  310,  376, -113,  313,  315, -113,  318,  324,    4,
  325,  327,  312,   74,    0,    0,    0,  216, -113,    0,
  259,    0,  328,  387,    0,  275, -113,    0,  276, -113,
 -113,  292, -113, -113, -113,  343, -113, -113,    0,   47,
  421,    0,  298,  203,  299,  332,    0,  206,  338,    0,
  342,  348,    0,  355,  361,  365,  373,  383,  390,  415,
    0,  210,  417,  212,  213,  403,  422,  218,    0,    0,
    0,    0,    0,    0,  407,    0,    0,    0,  426,    0,
  428,  429,  -47,    0,  441,    0,    0,    0,    0,  442,
    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    2,    0,  503,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   99,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  106,
    0,    0,    0,   10,    0,    0,    0,    0,    0,  507,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   92,  104,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  129,    0,
    0,  141,  159,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  329,   11,    0,
  148,    0,    0,    0,    0,    0,    6,    0,    0,   14,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  146,    0,    0,   29,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  156,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,   42,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  385,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,   57,
    0,    0,    0,
};
final static short yygindex[] = {                         0,
   75,   25,   -1,    0,    0,    0,  504,  431,  321,  380,
  -28,    0,    0,  347,  122,    0,    0,    0,    0,    0,
    0,    0,  506,   64,    0,  494,    0,  630,  473,    0,
    0,  339,  384,    0,    0,  458,    0,    0,  477,
};
final static int YYTABLESIZE=824;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         12,
   12,   30,   43,   31,   45,   99,   31,   12,   12,  100,
  235,  301,   54,   98,   31,  100,   41,  153,   31,  166,
   31,  192,   58,   54,   12,   31,    2,   97,   77,   72,
   76,   71,  152,   56,   52,  117,   48,  176,  215,   84,
   55,   55,   49,  166,  246,   72,   99,   85,   12,   99,
   52,   62,   60,   72,   98,  219,   48,   98,   49,   31,
  138,  183,   72,   31,   87,   88,   89,   33,   72,   77,
   90,  145,   77,   77,   52,   10,   26,   83,   78,   62,
   63,   31,   55,   50,  130,   55,   72,  270,   71,   72,
   72,   71,   71,   33,  108,  139,  149,   48,  140,  150,
   48,   81,   31,  110,   33,   31,  143,  187,  188,   31,
   33,  102,   75,   72,   31,   71,   86,  116,   31,   33,
  214,  162,  118,  102,  157,   32,  245,  150,  173,  156,
   99,  140,   26,   62,  114,   26,   33,   33,   98,  118,
  118,  118,   33,  118,   23,  118,  131,   23,  131,    4,
  131,   32,    5,   77,    6,  124,  162,  118,  118,  127,
  118,  162,   82,    8,  131,  131,   55,  131,   98,  128,
  118,  118,   12,  118,   72,  118,   71,  113,  205,  206,
    1,   48,  119,  119,  162,  119,   86,  119,  128,   86,
  128,   88,  128,  136,  119,   12,   90,   12,  137,   90,
  117,  117,  162,  117,  147,  117,  128,  128,  141,  128,
  207,  208,  148,   33,  160,  233,  234,  300,  159,   57,
  164,  118,  166,   52,   96,  165,  162,  133,  131,  151,
  212,  213,   27,   28,  162,   27,   28,  162,   29,   42,
  162,   44,  129,   27,   28,   53,   99,   27,   28,   27,
   28,  162,   29,  162,   27,   28,   53,  162,   47,  162,
  162,   99,  162,  162,  162,   72,  162,  162,   99,   98,
  128,   99,   99,   99,  162,    9,   98,   99,   72,   98,
   98,   98,   99,  162,   77,   98,   72,   33,   27,   28,
   98,   77,   27,   28,   77,   77,   77,   55,  203,  129,
   77,   51,  129,  142,   55,   77,  170,   55,   55,   55,
   27,   28,   48,   55,  167,  168,   59,  109,   55,   48,
  120,  169,   48,   48,   48,  125,  155,  194,   48,  172,
  174,   27,   28,   48,   27,   28,   80,   29,   27,   28,
  252,   29,   38,   27,   28,  250,   29,   27,   28,  177,
   29,  179,  161,  184,  118,  118,  118,  118,  118,  118,
  185,  131,  131,  131,  131,  131,  131,  178,   38,   63,
  189,  129,  181,  129,   60,  144,   72,  209,   71,   38,
   49,  211,  197,  254,  118,   38,   38,  129,  129,  118,
  129,  210,  146,   70,   38,   69,  119,  216,   38,  258,
  260,  119,  217,  128,  128,  128,  128,  128,  128,  218,
  221,   38,   38,  224,  117,    4,  263,   38,    5,  117,
    6,  222,  272,  274,    7,  226,  227,  229,  231,    8,
  230,  202,  237,  232,  238,  240,  249,  241,    4,    4,
  243,    5,    5,    6,    6,  257,  244,  247,    7,  248,
  256,   63,    8,    8,    4,    4,  275,    5,    5,    6,
    6,  271,  278,    7,    7,  267,  279,  273,    8,    8,
  277,  251,  280,  288,  289,  290,  291,  292,    4,  281,
  294,    5,  295,    6,  297,  282,  298,  299,   38,  283,
    4,    4,    8,    5,    5,    6,    6,  284,    4,  302,
  303,    5,    5,    6,    8,    8,    4,  286,    4,   30,
   46,    5,    8,    6,  287,    4,  135,  223,    5,  175,
    6,    4,    8,   61,    5,    4,    6,  293,    5,    8,
    6,  296,  115,  180,    7,    8,  126,    4,    4,    8,
    5,    5,    6,    6,    4,  225,    0,    5,  198,    6,
  121,    8,    8,    7,    4,    0,    0,    5,    8,    6,
    4,    4,   38,    5,    5,    6,    6,    0,    8,    0,
    0,    0,    0,    0,    8,    8,    0,    0,    0,    0,
    0,    0,    0,    0,  129,  129,  129,  129,  129,   64,
   65,   66,   67,   68,    4,    0,    0,    5,    0,    6,
    4,    0,    0,    5,    4,    6,    0,    5,    8,    6,
    4,    0,    0,    5,    8,    6,    0,    4,    8,    0,
    5,  158,    6,    4,    8,    0,    5,    4,    6,  163,
    5,    8,    6,    0,    0,    4,    0,    8,    5,    0,
    6,    8,    0,    0,    0,    4,    0,    0,    5,    8,
    6,    0,    4,    0,    0,    5,    0,    6,    0,    8,
    0,    0,    0,    0,  186,    4,    8,    0,    5,    4,
    6,    0,    5,    0,    6,    0,    0,  103,    0,    8,
    0,    0,  204,    8,  112,    0,    0,    0,    0,  103,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  228,    0,
    0,    0,  131,  132,  134,  236,    0,    0,    0,  239,
    0,    0,  242,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  253,    0,  255,    0,    0,    0,
  154,    0,  259,    0,    0,  261,  262,    0,  264,  265,
  266,    0,  268,  269,    0,    0,    0,    0,    0,    0,
    0,  276,  171,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  285,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  182,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  190,  191,  193,
  195,  196,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  220,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                          1,
    2,   40,   40,   45,   40,    0,   45,    9,   10,   40,
   59,   59,   44,    0,   45,   40,   40,   44,   45,   41,
   45,   41,   59,   44,   26,   45,  123,   59,    0,   43,
   41,   45,   59,  262,   10,   41,   40,   59,   41,  269,
   61,    0,   46,   41,   41,   44,   41,  277,   50,   44,
   26,   41,   40,   44,   41,   41,    0,   44,   46,   45,
   89,   59,   61,   45,  271,  272,  273,    4,   59,   41,
  277,  100,   44,   42,   50,    1,    2,  269,   47,  274,
  275,   45,   41,    9,   41,   44,   43,   41,   45,   43,
   43,   45,   45,   30,  277,   41,   41,   41,   44,   44,
   44,   41,   45,  277,   41,   45,   59,  264,  265,   45,
   47,   48,  123,   43,   45,   45,   40,  123,   45,   56,
  123,  123,   41,   60,   41,    4,  123,   44,   41,   59,
  125,   44,   41,  123,   59,   44,   73,   74,  125,   41,
   42,   43,   79,   45,   41,   47,   41,   44,   43,  263,
   45,   30,  266,  125,  268,  123,  158,   59,   60,   41,
   62,  163,   41,  277,   59,   60,  125,   62,   47,   59,
   42,   43,  174,   45,   43,   47,   45,   56,  264,  265,
  277,  125,   42,   43,  186,   45,   41,   47,   41,   44,
   43,  272,   45,  277,   73,  197,   41,  199,  277,   44,
   42,   43,  204,   45,   41,   47,   59,   60,   59,   62,
  264,  265,   41,  150,   41,  264,  265,  265,  123,  256,
   41,  123,   41,  199,  256,   59,  228,  269,  123,  256,
  264,  265,  274,  275,  236,  274,  275,  239,  277,  277,
  242,  277,  256,  274,  275,  277,  277,  274,  275,  274,
  275,  253,  277,  255,  274,  275,  277,  259,  262,  261,
  262,  256,  264,  265,  266,  256,  268,  269,  263,  256,
  123,  266,  267,  268,  276,  123,  263,  272,  277,  266,
  267,  268,  277,  285,  256,  272,  277,  224,  274,  275,
  277,  263,  274,  275,  266,  267,  268,  256,  123,  256,
  272,  125,  256,  256,  263,  277,  270,  266,  267,  268,
  274,  275,  256,  272,   59,  270,  125,  125,  277,  263,
  256,  270,  266,  267,  268,  256,  256,  270,  272,  270,
  123,  274,  275,  277,  274,  275,  276,  277,  274,  275,
  125,  277,    4,  274,  275,  224,  277,  274,  275,   41,
  277,   59,  125,  125,  256,  257,  258,  259,  260,  261,
  125,  256,  257,  258,  259,  260,  261,  277,   30,   41,
  125,   43,   59,   45,   40,   41,   43,  125,   45,   41,
   46,   59,  123,  125,  256,   47,   48,  256,   60,  261,
   62,  123,  261,   60,   56,   62,  256,   41,   60,  125,
  125,  261,  123,  256,  257,  258,  259,  260,  261,   41,
   41,   73,   74,   40,  256,  263,  125,   79,  266,  261,
  268,   41,  125,  125,  272,  125,  125,  123,  123,  277,
   59,  256,  123,   59,   59,  123,  125,  123,  263,  263,
  123,  266,  266,  268,  268,   59,  123,  123,  272,  123,
  123,  123,  277,  277,  263,  263,  125,  266,  266,  268,
  268,   41,  125,  272,  272,  123,  125,  265,  277,  277,
  265,  256,  125,   59,  265,   59,  265,  265,  263,  125,
   59,  266,  265,  268,   59,  125,   59,   59,  150,  125,
  263,  263,  277,  266,  266,  268,  268,  125,  263,   59,
   59,  266,    0,  268,  277,  277,    0,  125,  263,  125,
    7,  266,  277,  268,  125,  263,   86,  197,  266,  140,
  268,  263,  277,   30,  266,  263,  268,  125,  266,  277,
  268,  125,   60,  150,  272,  277,   79,  263,  263,  277,
  266,  266,  268,  268,  263,  199,   -1,  266,  267,  268,
   74,  277,  277,  272,  263,   -1,   -1,  266,  277,  268,
  263,  263,  224,  266,  266,  268,  268,   -1,  277,   -1,
   -1,   -1,   -1,   -1,  277,  277,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,  256,  257,  258,  259,  260,  256,
  257,  258,  259,  260,  263,   -1,   -1,  266,   -1,  268,
  263,   -1,   -1,  266,  263,  268,   -1,  266,  277,  268,
  263,   -1,   -1,  266,  277,  268,   -1,  263,  277,   -1,
  266,  116,  268,  263,  277,   -1,  266,  263,  268,  124,
  266,  277,  268,   -1,   -1,  263,   -1,  277,  266,   -1,
  268,  277,   -1,   -1,   -1,  263,   -1,   -1,  266,  277,
  268,   -1,  263,   -1,   -1,  266,   -1,  268,   -1,  277,
   -1,   -1,   -1,   -1,  159,  263,  277,   -1,  266,  263,
  268,   -1,  266,   -1,  268,   -1,   -1,   48,   -1,  277,
   -1,   -1,  177,  277,   55,   -1,   -1,   -1,   -1,   60,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,  203,   -1,
   -1,   -1,   83,   84,   85,  210,   -1,   -1,   -1,  214,
   -1,   -1,  217,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,  229,   -1,  231,   -1,   -1,   -1,
  111,   -1,  237,   -1,   -1,  240,  241,   -1,  243,  244,
  245,   -1,  247,  248,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,  256,  133,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,  267,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,  153,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,  168,  169,  170,
  171,  172,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,  194,
};
}
final static short YYFINAL=3;
final static short YYMAXTOKEN=277;
final static String yyname[] = {
"end-of-file",null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,"'('","')'","'*'","'+'","','",
"'-'","'.'","'/'",null,null,null,null,null,null,null,null,null,null,null,"';'",
"'<'","'='","'>'",null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
"'{'",null,"'}'",null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,"EQ","N_EQ","LT_OR_EQ","GT_OR_EQ","ARROW",
"WA_ASSIGN","IF","ELSE","ENDIF","PRINT","RETURN","FOR","FROM","TO","LAMBDA",
"INT_TYPE","CVR","INT_CONST","FL_CONST","M_STRING","ID",
};
final static String yyrule[] = {
"$accept : program",
"program : ID '{' l_sent '}'",
"program : '{' l_sent '}'",
"program : ID l_sent '}'",
"program : ID '{' l_sent",
"program : ID l_sent",
"l_sent : l_sent sent",
"l_sent : sent",
"sent : exec_sent",
"sent : decl_sent",
"decl_sent : var_decl",
"decl_sent : func_decl",
"var_decl : INT_TYPE l_var ';'",
"var_decl : INT_TYPE l_var error ';'",
"func_decl : INT_TYPE ID '(' l_form_param ')' '{' func_body '}'",
"func_decl : INT_TYPE '(' l_form_param ')' '{' func_body '}'",
"l_form_param : l_form_param ',' form_param",
"l_form_param : form_param",
"form_param : def_param",
"form_param : cvr_param",
"form_param : lambda_param",
"form_param : ID",
"def_param : INT_TYPE ID",
"def_param : INT_TYPE",
"cvr_param : CVR def_param",
"lambda_param : LAMBDA ID",
"lambda_param : LAMBDA",
"func_body : l_sent ret_sent",
"func_body : ret_sent",
"ret_sent : RETURN '(' expr ')' ';'",
"ret_sent : RETURN '(' expr ')'",
"exec_sent : if_stmt",
"exec_sent : assign_stmt",
"exec_sent : m_assign_stmt",
"exec_sent : for_stmt",
"exec_sent : func_call_stmt",
"exec_sent : print_stmt",
"exec_sent : lambda_stmt",
"l_exec_sent : l_exec_sent exec_sent",
"l_exec_sent : exec_sent",
"assign_stmt : ID WA_ASSIGN expr ';'",
"assign_stmt : prefix_var WA_ASSIGN expr ';'",
"assign_stmt : ID WA_ASSIGN expr error ';'",
"assign_stmt : prefix_var WA_ASSIGN expr error ';'",
"m_assign_stmt : l_var '=' l_const ';'",
"m_assign_stmt : l_var '=' l_const error ';'",
"if_stmt : IF '(' cond ')' '{' l_exec_sent '}' ELSE '{' l_exec_sent '}' ENDIF ';'",
"if_stmt : IF '(' cond ')' '{' l_exec_sent '}' ENDIF ';'",
"if_stmt : IF '(' cond ')' '{' l_exec_sent '}' ELSE '{' l_exec_sent '}' ENDIF",
"if_stmt : IF cond '{' l_exec_sent '}' ELSE '{' l_exec_sent '}' ENDIF ';'",
"if_stmt : IF '(' cond '{' l_exec_sent '}' ELSE '{' l_exec_sent '}' ENDIF ';'",
"if_stmt : IF cond ')' '{' l_exec_sent '}' ELSE '{' l_exec_sent '}' ENDIF ';'",
"if_stmt : IF '(' cond ')' '{' l_exec_sent '}' ELSE '{' l_exec_sent '}' ';'",
"if_stmt : IF '(' cond ')' '{' '}' ELSE '{' l_exec_sent '}' ENDIF ';'",
"if_stmt : IF '(' cond ')' '{' l_exec_sent '}' ELSE '{' '}' ENDIF ';'",
"if_stmt : IF '(' cond ')' '{' l_exec_sent '}' ENDIF",
"if_stmt : IF '(' cond ')' '{' '}' ELSE '{' '}' ENDIF ';'",
"if_stmt : IF cond '{' l_exec_sent '}' ENDIF ';'",
"if_stmt : IF '(' cond '{' l_exec_sent '}' ENDIF ';'",
"if_stmt : IF cond ')' '{' l_exec_sent '}' ENDIF ';'",
"if_stmt : IF '(' cond ')' '{' l_exec_sent '}' ';'",
"if_stmt : IF '(' cond ')' '{' '}' ENDIF ';'",
"cond : expr comparator expr",
"cond : expr error ')'",
"comparator : EQ",
"comparator : N_EQ",
"comparator : LT_OR_EQ",
"comparator : GT_OR_EQ",
"comparator : '>'",
"comparator : '<'",
"l_var : l_var ',' ID",
"l_var : l_var ID",
"l_var : ID",
"l_const : l_const ',' const",
"l_const : l_const const",
"l_const : const",
"func_call_stmt : ID '(' l_real_param ')' ';'",
"func_call_stmt : ID '(' l_real_param ')'",
"func_call_expr : n_func_call",
"func_call_expr : lamb_func_call",
"n_func_call : ID '(' l_real_param ')'",
"l_real_param : l_real_param ',' real_param",
"l_real_param : real_param",
"real_param : normal_param",
"real_param : lambda_decl",
"normal_param : expr ARROW ID",
"normal_param : expr ARROW",
"lambda_decl : '(' def_param ')' '{' l_exec_sent '}'",
"lambda_decl : '(' def_param ')' '{' l_exec_sent error ')'",
"lambda_decl : '(' def_param ')' error '}'",
"lambda_decl : '(' def_param ')' l_exec_sent",
"lamb_func_call : ID '(' ID ')'",
"lamb_func_call : ID '(' prefix_var ')'",
"lamb_func_call : ID '(' const ')'",
"lambda_stmt : lamb_func_call ';'",
"lambda_stmt : lamb_func_call error ';'",
"print_stmt : PRINT '(' expr ')' ';'",
"print_stmt : PRINT '(' M_STRING ')' ';'",
"print_stmt : PRINT '(' expr ')'",
"print_stmt : PRINT '(' M_STRING ')'",
"print_stmt : PRINT '(' ')' ';'",
"for_stmt : FOR '(' ID FROM const TO const ')' '{' l_exec_sent '}'",
"for_stmt : FOR ID FROM const TO const '{' l_exec_sent '}'",
"for_stmt : FOR '(' ID FROM const TO const '{' l_exec_sent '}'",
"for_stmt : FOR ID FROM const TO const ')' '{' l_exec_sent '}'",
"for_stmt : FOR '(' ID FROM const TO const ')' '{' '}'",
"for_stmt : FOR '(' FROM const TO const ')' '{' l_exec_sent '}'",
"for_stmt : FOR '(' ID const TO const ')' '{' l_exec_sent '}'",
"for_stmt : FOR '(' ID FROM const const ')' '{' l_exec_sent '}'",
"for_stmt : FOR '(' ID FROM TO const ')' '{' l_exec_sent '}'",
"for_stmt : FOR '(' ID FROM const TO ')' '{' l_exec_sent '}'",
"for_stmt : FOR '(' ID FROM TO ')' '{' l_exec_sent '}'",
"prefix_var : ID '.' ID",
"const : INT_CONST",
"const : FL_CONST",
"const : '-' INT_CONST",
"const : '-' FL_CONST",
"factor : const",
"factor : ID",
"factor : prefix_var",
"factor : func_call_expr",
"operador_term : '*'",
"operador_term : '/'",
"operador_expr : '+'",
"operador_expr : '-'",
"term : term operador_term factor",
"term : term operador_term error ')'",
"term : factor",
"expr : expr operador_expr term",
"expr : expr error ')'",
"expr : expr operador_expr error ')'",
"expr : term",
};

//#line 222 "grammar.y"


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
    }

    public void check_float_const_bounds(String floatLexeme, int line){
    }

    public void yyerror(String s){
        System.out.println("Ha ocurrido un error en el reconocimiento de una regla del lenguaje");
    }
//#line 621 "Parser.java"
//###############################################################
// method: yylexdebug : check lexer state
//###############################################################
void yylexdebug(int state,int ch)
{
String s=null;
  if (ch < 0) ch=0;
  if (ch <= YYMAXTOKEN) //check index bounds
     s = yyname[ch];    //now get it
  if (s==null)
    s = "illegal-symbol";
  debug("state "+state+", reading "+ch+" ("+s+")");
}





//The following are now global, to aid in error reporting
int yyn;       //next next thing to do
int yym;       //
int yystate;   //current parsing state from state table
String yys;    //current token string


//###############################################################
// method: yyparse : parse input and execute indicated items
//###############################################################
int yyparse()
{
boolean doaction;
  init_stacks();
  yynerrs = 0;
  yyerrflag = 0;
  yychar = -1;          //impossible char forces a read
  yystate=0;            //initial state
  state_push(yystate);  //save it
  val_push(yylval);     //save empty value
  while (true) //until parsing is done, either correctly, or w/error
    {
    doaction=true;
    if (yydebug) debug("loop"); 
    //#### NEXT ACTION (from reduction table)
    for (yyn=yydefred[yystate];yyn==0;yyn=yydefred[yystate])
      {
      if (yydebug) debug("yyn:"+yyn+"  state:"+yystate+"  yychar:"+yychar);
      if (yychar < 0)      //we want a char?
        {
        yychar = yylex();  //get next token
        if (yydebug) debug(" next yychar:"+yychar);
        //#### ERROR CHECK ####
        if (yychar < 0)    //it it didn't work/error
          {
          yychar = 0;      //change it to default string (no -1!)
          if (yydebug)
            yylexdebug(yystate,yychar);
          }
        }//yychar<0
      yyn = yysindex[yystate];  //get amount to shift by (shift index)
      if ((yyn != 0) && (yyn += yychar) >= 0 &&
          yyn <= YYTABLESIZE && yycheck[yyn] == yychar)
        {
        if (yydebug)
          debug("state "+yystate+", shifting to state "+yytable[yyn]);
        //#### NEXT STATE ####
        yystate = yytable[yyn];//we are in a new state
        state_push(yystate);   //save it
        val_push(yylval);      //push our lval as the input for next rule
        yychar = -1;           //since we have 'eaten' a token, say we need another
        if (yyerrflag > 0)     //have we recovered an error?
           --yyerrflag;        //give ourselves credit
        doaction=false;        //but don't process yet
        break;   //quit the yyn=0 loop
        }

    yyn = yyrindex[yystate];  //reduce
    if ((yyn !=0 ) && (yyn += yychar) >= 0 &&
            yyn <= YYTABLESIZE && yycheck[yyn] == yychar)
      {   //we reduced!
      if (yydebug) debug("reduce");
      yyn = yytable[yyn];
      doaction=true; //get ready to execute
      break;         //drop down to actions
      }
    else //ERROR RECOVERY
      {
      if (yyerrflag==0)
        {
        yyerror("syntax error");
        yynerrs++;
        }
      if (yyerrflag < 3) //low error count?
        {
        yyerrflag = 3;
        while (true)   //do until break
          {
          if (stateptr<0)   //check for under & overflow here
            {
            yyerror("stack underflow. aborting...");  //note lower case 's'
            return 1;
            }
          yyn = yysindex[state_peek(0)];
          if ((yyn != 0) && (yyn += YYERRCODE) >= 0 &&
                    yyn <= YYTABLESIZE && yycheck[yyn] == YYERRCODE)
            {
            if (yydebug)
              debug("state "+state_peek(0)+", error recovery shifting to state "+yytable[yyn]+" ");
            yystate = yytable[yyn];
            state_push(yystate);
            val_push(yylval);
            doaction=false;
            break;
            }
          else
            {
            if (yydebug)
              debug("error recovery discarding state "+state_peek(0)+" ");
            if (stateptr<0)   //check for under & overflow here
              {
              yyerror("Stack underflow. aborting...");  //capital 'S'
              return 1;
              }
            state_pop();
            val_pop();
            }
          }
        }
      else            //discard this token
        {
        if (yychar == 0)
          return 1; //yyabort
        if (yydebug)
          {
          yys = null;
          if (yychar <= YYMAXTOKEN) yys = yyname[yychar];
          if (yys == null) yys = "illegal-symbol";
          debug("state "+yystate+", error recovery discards token "+yychar+" ("+yys+")");
          }
        yychar = -1;  //read another
        }
      }//end error recovery
    }//yyn=0 loop
    if (!doaction)   //any reason not to proceed?
      continue;      //skip action
    yym = yylen[yyn];          //get count of terminals on rhs
    if (yydebug)
      debug("state "+yystate+", reducing "+yym+" by rule "+yyn+" ("+yyrule[yyn]+")");
    if (yym>0)                 //if count of rhs not 'nil'
      yyval = val_peek(yym-1); //get current semantic value
    yyval = dup_yyval(yyval); //duplicate yyval if ParserVal is used as semantic value
    switch(yyn)
      {
//########## USER-SUPPLIED ACTIONS ##########
case 1:
//#line 12 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": inicio de programa");}
break;
case 2:
//#line 13 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": Error: falta de identificador de programa");}
break;
case 3:
//#line 14 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(2).obj).getNumberLine()+1) + ": Error: falta de llave de inicio de programa");}
break;
case 4:
//#line 15 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(0).obj).getNumberLine()+1) + ": Error: falta de llave de cierre de programa");}
break;
case 5:
//#line 16 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de ambos delimitadores de programa");}
break;
case 12:
//#line 31 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": declaracion de variable/s");}
break;
case 13:
//#line 32 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en declaracion de variables");}
break;
case 14:
//#line 35 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(7).obj).getNumberLine() + ": declaracion de funcion");}
break;
case 15:
//#line 36 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(6).obj).getNumberLine() + ": Error: falta de identificador de funcion");}
break;
case 21:
//#line 46 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de tipo de parametro formal");}
break;
case 23:
//#line 50 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal");}
break;
case 26:
//#line 57 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal lambda");}
break;
case 30:
//#line 65 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia return");}
break;
case 40:
//#line 81 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de asignacion");}
break;
case 41:
//#line 82 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de asignacion");}
break;
case 42:
//#line 83 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia assign");}
break;
case 43:
//#line 84 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia assign");}
break;
case 45:
//#line 88 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia multiple_assign");}
break;
case 46:
//#line 91 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(12).obj).getNumberLine() + ": inicio IF con rama ELSE");}
break;
case 47:
//#line 92 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": inicio IF sin rama ELSE");}
break;
case 48:
//#line 93 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF con rama ELSE");}
break;
case 49:
//#line 94 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(10).obj).getNumberLine() + ": Error: falta de ambos parentesis en condicion de IF con rama ELSE");}
break;
case 50:
//#line 95 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(11).obj).getNumberLine() + ": Error: falta de parentesis de cierre en condicion de IF con rama ELSE");}
break;
case 51:
//#line 96 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(11).obj).getNumberLine() + ": Error: falta de parentesis de inicio en condicion de IF con rama ELSE");}
break;
case 52:
//#line 97 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF con rama ELSE");}
break;
case 53:
//#line 98 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(7).obj).getNumberLine()+1) + ": Error: falta de cuerpo en primera rama de IF");}
break;
case 54:
//#line 99 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(3).obj).getNumberLine()+1) + ": Error: falta de cuerpo en segunda rama de IF");}
break;
case 55:
//#line 100 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF sin rama ELSE");}
break;
case 56:
//#line 101 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(10).obj).getNumberLine() + ": Error: falta de cuerpo en ambas ramas de IF");}
break;
case 57:
//#line 102 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(6).obj).getNumberLine() + ": Error: falta de ambos parentesis en condicion de IF sin rama ELSE");}
break;
case 58:
//#line 103 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(7).obj).getNumberLine() + ": Error: falta de parentesis de cierre en condicion de IF sin rama ELSE");}
break;
case 59:
//#line 104 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(7).obj).getNumberLine() + ": Error: falta de parentesis de inicio en condicion de IF sin rama ELSE");}
break;
case 60:
//#line 105 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF sin rama ELSE");}
break;
case 61:
//#line 106 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(3).obj).getNumberLine()+1) + ": Error: falta de cuerpo en IF");}
break;
case 63:
//#line 110 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": Error: falta de comparador entre expresiones en condicion de if");}
break;
case 71:
//#line 122 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre variables en declacion de variables");}
break;
case 74:
//#line 127 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre constantes en declaracion de constantes");}
break;
case 76:
//#line 131 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion");}
break;
case 77:
//#line 132 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ';' en sentencia de llamado a funcion");}
break;
case 86:
//#line 151 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ';' en sentencia de llamado a funcion");}
break;
case 88:
//#line 155 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(2).obj).getNumberLine()+1) + ": Error: falta de llave de cierre en declaracion de lambda");}
break;
case 89:
//#line 156 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine() + ": Error: falta de llave de inicio en declaracion de lambda");}
break;
case 90:
//#line 157 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": Error: falta de ambas llaves de declaracion de lambda");}
break;
case 94:
//#line 165 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion lambda");}
break;
case 95:
//#line 166 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de llamado a funcion lambda");}
break;
case 96:
//#line 169 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 97:
//#line 170 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 98:
//#line 171 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 99:
//#line 172 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 100:
//#line 173 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de argumento en sentencia de PRINT");}
break;
case 101:
//#line 176 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(10).obj).getNumberLine() + ": sentencia de FOR");}
break;
case 102:
//#line 177 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": falta de ambos parentesis en condicion de FOR");}
break;
case 103:
//#line 178 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta parentesis de cierre en condicion de FOR");}
break;
case 104:
//#line 179 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta parentesis de inicio en condicion de FOR");}
break;
case 105:
//#line 180 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(1).obj).getNumberLine()+1) + ": falta cuerpo de FOR");}
break;
case 106:
//#line 181 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de identificador de variable de condicion de FOR");}
break;
case 107:
//#line 182 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de FROM en FOR");}
break;
case 108:
//#line 183 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de TO en FOR");}
break;
case 109:
//#line 184 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de primera constante en condicion de FOR");}
break;
case 110:
//#line 185 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de segunda constante en condicion de FOR");}
break;
case 111:
//#line 186 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": falta de ambas constantes en condicion de FOR");}
break;
case 115:
//#line 194 "grammar.y"
{}
break;
case 116:
//#line 195 "grammar.y"
{}
break;
case 126:
//#line 213 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
case 129:
//#line 218 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en expresion");}
break;
case 130:
//#line 219 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
//#line 1034 "Parser.java"
//########## END OF USER-SUPPLIED ACTIONS ##########
    }//switch
    //#### Now let's reduce... ####
    if (yydebug) debug("reduce");
    state_drop(yym);             //we just reduced yylen states
    yystate = state_peek(0);     //get new state
    val_drop(yym);               //corresponding value drop
    yym = yylhs[yyn];            //select next TERMINAL(on lhs)
    if (yystate == 0 && yym == 0)//done? 'rest' state and at first TERMINAL
      {
      if (yydebug) debug("After reduction, shifting from state 0 to state "+YYFINAL+"");
      yystate = YYFINAL;         //explicitly say we're done
      state_push(YYFINAL);       //and save it
      val_push(yyval);           //also save the semantic value of parsing
      if (yychar < 0)            //we want another character?
        {
        yychar = yylex();        //get next character
        if (yychar<0) yychar=0;  //clean, if necessary
        if (yydebug)
          yylexdebug(yystate,yychar);
        }
      if (yychar == 0)          //Good exit (if lex returns 0 ;-)
         break;                 //quit the loop--all DONE
      }//if yystate
    else                        //else not done yet
      {                         //get next state and push, for next yydefred[]
      yyn = yygindex[yym];      //find out where to go
      if ((yyn != 0) && (yyn += yystate) >= 0 &&
            yyn <= YYTABLESIZE && yycheck[yyn] == yystate)
        yystate = yytable[yyn]; //get new state
      else
        yystate = yydgoto[yym]; //else go to new defred
      if (yydebug) debug("after reduction, shifting from state "+state_peek(0)+" to state "+yystate+"");
      state_push(yystate);     //going again, so push state & val...
      val_push(yyval);         //for next action
      }
    }//main loop
  return 0;//yyaccept!!
}
//## end of method parse() ######################################



//## run() --- for Thread #######################################
/**
 * A default run method, used for operating this parser
 * object in the background.  It is intended for extending Thread
 * or implementing Runnable.  Turn off with -Jnorun .
 */
public void run()
{
  yyparse();
}
//## end of method run() ########################################



//## Constructors ###############################################
/**
 * Default constructor.  Turn off with -Jnoconstruct .

 */
public Parser()
{
  //nothing to do
}


/**
 * Create a parser, setting the debug to true or false.
 * @param debugMe true for debugging, false for no debug.
 */
public Parser(boolean debugMe)
{
  yydebug=debugMe;
}
//###############################################################



}
//################### END OF CLASS ##############################
