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

    import lexer.lexicalanalyzer.LexicalAnalyzer;
    import lexer.symboltable.*;
    import lexer.token.Token;
//#line 22 "Parser.java"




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
   16,   16,   15,   15,    3,    3,    3,    3,    3,    3,
   25,   25,   20,   20,   20,   20,   27,   21,   21,   19,
   19,   19,   19,   19,   19,   19,   19,   19,   19,   19,
   19,   19,   19,   19,   19,   29,   29,   29,   30,   30,
   30,   30,   30,   30,    7,    7,    7,   28,   28,   28,
   23,   23,   33,   32,   32,   34,   34,   34,   34,   35,
   35,   35,   35,   36,   36,   36,   36,   17,   17,   24,
   24,   24,   24,   24,   22,   22,   22,   22,   22,   22,
   22,   22,   22,   22,   22,   26,   31,   31,   37,   37,
   38,   38,   38,   38,   38,   39,   39,   40,   40,   41,
   41,   41,   18,   18,   18,   18,
};
final static short yylen[] = {                            2,
    4,    3,    3,    3,    2,    2,    1,    1,    1,    1,
    1,    3,    3,    8,    7,    3,    1,    1,    1,    1,
    1,    2,    1,    2,    2,    1,    2,    1,    2,    1,
    1,    1,    5,    4,    1,    1,    1,    1,    1,    1,
    2,    1,    4,    4,    3,    3,    3,    4,    3,   13,
    9,   12,   11,   12,   12,   12,   12,   12,    8,   11,
    7,    8,    8,    8,    8,    3,    4,    1,    1,    1,
    1,    1,    1,    1,    3,    2,    1,    3,    2,    1,
    5,    4,    4,    3,    1,    3,    3,    2,    2,    6,
    5,    5,    4,    4,    4,    4,    4,    2,    1,    5,
    5,    4,    4,    4,   11,    9,   10,   10,   10,   10,
   10,   10,   10,   10,    9,    3,    1,    2,    1,    2,
    1,    1,    1,    1,    1,    1,    1,    1,    1,    3,
    3,    1,    3,    1,    3,    1,
};
final static short yydefred[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    7,    8,    9,   10,   11,    0,   35,   36,   37,   38,
   39,   40,    0,    0,  117,  119,    0,    0,    0,    0,
  124,    0,    0,  121,  125,  122,  132,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    3,    6,
   76,    0,    0,    0,    2,    0,    0,  118,  120,    0,
   69,   70,   71,   72,   73,   74,  129,  128,    0,    0,
    0,    0,  126,  127,    0,    0,    0,    0,  134,    0,
    0,    0,    0,    0,    0,    0,   21,    0,   17,   18,
   19,   20,   13,   12,    0,    0,    0,    0,    0,   85,
    0,  116,    1,   75,    0,    0,   80,    0,    0,    0,
    0,    0,   47,    0,    0,  135,    0,   42,    0,    0,
  131,  130,    0,  104,    0,    0,    0,    0,    0,    0,
   25,   22,   24,    0,    0,   43,    0,    0,    0,    0,
    0,   48,    0,   79,   44,   83,    0,    0,   67,    0,
   41,    0,  101,  100,    0,    0,    0,    0,    0,    0,
    0,   16,    0,   86,   81,   84,   87,   78,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,   31,    0,    0,   28,   30,   32,
    0,    0,    0,    0,    0,    0,    0,    0,    0,   61,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,   15,   27,   29,   98,    0,   92,
    0,   62,    0,   65,    0,    0,   64,    0,    0,   63,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
   14,    0,    0,    0,    0,    0,   90,    0,    0,    0,
    0,   51,    0,    0,  106,    0,    0,  115,    0,    0,
    0,    0,    0,    0,    0,   94,   95,   96,   97,    0,
    0,    0,    0,    0,    0,    0,  108,  110,  113,  114,
  107,  109,    0,  112,  111,   33,    0,   60,    0,    0,
    0,   53,    0,  105,   54,   57,   58,    0,   56,   55,
   50,
};
final static short yydgoto[] = {                          3,
   10,   11,  118,   13,   14,   15,   16,   88,  186,   89,
   90,   91,   92,  187,  188,  189,  190,   98,   17,   18,
   19,   20,   21,   22,  119,   23,   79,  106,   33,   69,
   34,   99,   35,  100,  101,  191,   36,   37,   75,   70,
   38,
};
final static short yysindex[] = {                      -102,
  -90, -195,    0,  -38,   23,  -37,  -36,   35, -195,  223,
    0,    0,    0,    0,    0,  -16,    0,    0,    0,    0,
    0,    0, -223,  248,    0,    0,   39,   80, -178,  325,
    0,    0,  -35,    0,    0,    0,    0,  -17,  -31, -219,
 -226,   62, -211,  -39,   80,  -23, -190,  256,    0,    0,
    0, -170,   10,   80,    0,  -23,  -12,    0,    0,   68,
    0,    0,    0,    0,    0,    0,    0,    0,   90,   97,
 -125,   17,    0,    0,  102,  103,   74,   33,    0,   10,
   10,   -5, -211, -129, -116, -109,    0,   57,    0,    0,
    0,    0,    0,    0,   70,    0, -109,  -27,   76,    0,
  -94,    0,    0,    0, -100,  -32,    0,  113,    0,   78,
 -125,   82,    0,  138,   87,    0,  -17,    0,  268, -125,
    0,    0,  126,    0,  140,  -67,  -60,   89,  -44,  124,
    0,    0,    0,  105, -211,    0,  194,  -20,  222,  -23,
   37,    0,   10,    0,    0,    0,  269,  276,    0,  -45,
    0,  291,    0,    0,   10,   10,  -26,   92,   10,  171,
 -113,    0,  -75,    0,    0,    0,    0,    0,  143,  167,
  309,  211,  301,  182,   -7,  342,  281,  350,   -4,  374,
  376, -113,  378,   40,    0,  300, -113,    0,    0,    0,
  379, -125,  310,  319,  389,  326,  392,  125, -125,    0,
  332,  397, -125,  334,  335, -125,  336,  338,    8,  339,
  340,  308,   80,   -9,    0,    0,    0,    0,  351,    0,
 -125,    0,  352,    0,  341,  406,    0,  358, -125,    0,
  359, -125, -125,  371, -125, -125, -125,  346, -125, -125,
    0,   50,   59,  429,  431,  433,    0,  383,  206,  384,
  390,    0,  213,  396,    0,  402,  415,    0,  422,  423,
  430,  438,  442,  446,  420,    0,    0,    0,    0,  215,
  426,  216,  217,  454,  428,  227,    0,    0,    0,    0,
    0,    0,  464,    0,    0,    0,  434,    0,  435,  439,
  -33,    0,  440,    0,    0,    0,    0,  448,    0,    0,
    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,   -2,    0,  488,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  153,    0,    0,    0,
    0,  343,    0,    0,    0,    0,    0,  163,    0,    0,
    0,   -6,    0,    0,    0,    0,    0,  497,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  139,  170,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,   11,    0,    0,    0,    0,
    0,    0,    0,    0,    0,   32,    0,    0,   24,    0,
    0,    0,    0,    0,   16,    0,  337,    0,    0,    0,
    0,    0,   44,    0,   52,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  180,   64,    0,
  354,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,   -2,    0,    0,    0,    0,    0,    0,
  173,    0,  240,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  249,    0,
    0,    0,    0,    0,    0,   72,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,   47,   61,   67,   81,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  387,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,   84,    0,    0,
    0,
};
final static short yygindex[] = {                         0,
   56,  382,   -1,    0,    0,    0,  506,  447,  367,  388,
  -51,    0,    0,    0,  330,  331,    0,  162,    0,    0,
    0,    0,    0,    0,  534,  398,  117,    0,  501,    0,
  347,  485,    0,  410,    0,    0,  344,  476,    0,    0,
  482,
};
final static int YYTABLESIZE=796;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         12,
   12,   28,   41,   43,   52,   72,   29,   12,   12,   77,
   45,  143,  105,   29,  177,   68,   97,   67,  105,   94,
    2,   29,   12,   46,   73,  299,  142,   52,  112,   74,
   97,   49,    9,  204,  133,   29,  208,   77,   54,  105,
  105,   77,   81,  103,   53,  137,   12,  192,  238,   80,
   82,  102,   77,  134,  105,  134,   66,   24,   77,   84,
   85,   86,   39,   82,   48,   87,  134,    4,  134,  134,
    5,   59,    6,  125,   46,   68,    7,   67,   56,  214,
   47,    8,  134,   52,   47,   47,  102,   71,  123,  123,
  265,  123,   68,  123,   67,   58,   59,  134,   56,  266,
  135,   83,  124,  124,   47,  124,  104,  124,  121,  121,
  111,  121,   68,  121,   67,  203,  139,  151,  146,  140,
   32,  140,  122,  122,   29,  122,  113,  122,  136,   68,
  237,   67,  124,  105,   29,   45,  105,    4,   66,  120,
    5,   29,    6,  123,   32,  151,   29,  131,   46,    4,
  151,    8,    5,  183,    6,   68,   49,   67,    7,   12,
  132,   96,   85,  184,  160,   30,  141,  135,  103,  151,
  109,  145,    4,   58,    1,    5,  102,    6,  149,   26,
   12,    7,   26,  227,  153,   12,    8,    4,   82,   30,
    5,  151,    6,  123,  123,  123,   59,  123,  154,  123,
   78,    8,  155,  136,  148,  136,   95,  136,   52,  156,
   23,  123,  123,   23,  123,  108,   93,  151,  172,  173,
   88,  136,  136,   88,  136,  159,  151,  161,   60,  151,
  115,  298,  151,  138,  163,   25,   26,   51,   27,   40,
   42,   25,   25,   26,   76,   27,  151,   25,  151,   77,
   25,   26,  151,   27,  151,  151,  164,  151,  151,  151,
   51,  151,  151,  128,   25,   26,  134,  243,   25,   25,
   77,   45,  151,   45,   77,  123,   45,   45,   45,  134,
  165,  151,   45,   25,   46,  136,   46,   45,   60,   46,
   46,   46,   49,  182,   49,   46,   45,   49,   49,   49,
   46,   45,  123,   49,  103,   60,  103,  123,   49,  103,
  103,  103,  102,  167,  102,  103,  124,  102,  102,  102,
  103,  124,  121,  102,   82,   60,   82,  121,  102,   82,
   82,   82,   59,  199,   59,   82,  122,   59,   59,   59,
   82,  122,   60,   59,   52,  114,   52,   49,   59,   52,
   52,   52,  116,   25,   26,   52,   27,  121,  157,  200,
   52,  179,   25,   25,   26,   25,   27,   68,   60,   67,
   25,   26,   55,   27,  242,   25,   26,  133,   27,  133,
  103,  133,  205,   68,   66,  134,   65,  134,  225,  226,
  207,   50,  150,  169,   89,  133,  133,   89,  133,  107,
  170,   31,  134,  206,  134,   50,  194,  195,  123,  123,
  123,  123,  123,  123,  210,  174,  211,  213,  136,  136,
  136,  136,  136,  136,  215,   31,  126,  127,  129,   50,
  196,  197,  241,  198,  220,   99,   31,  218,   99,   99,
   99,  221,   31,   31,   99,  201,  202,  222,  223,   99,
  224,   31,  144,   31,  229,  230,  232,  233,  235,  133,
  236,  239,  240,  251,  252,   68,   31,   31,  262,  267,
  271,  268,   31,  269,  158,  247,  249,  275,  286,  287,
  289,  290,  253,  255,  288,    4,  292,    5,    5,  168,
    6,  293,  295,  296,    7,  258,    4,  297,  300,    8,
   93,  175,  176,  178,  180,  181,  301,  270,  272,   91,
    4,   34,   44,    5,  273,    6,  216,  217,    4,    7,
  276,    5,  162,    6,    8,  209,  277,    7,   57,  130,
    4,    4,    8,    5,    5,    6,    6,   31,    4,  278,
  110,    5,  185,    6,    8,    8,  279,  280,  212,  166,
  122,  117,    8,    4,  281,    0,    5,  246,    6,    0,
  245,    0,  282,  185,    0,    0,  284,    8,  185,    0,
  285,    4,    4,    0,    5,    5,    6,    6,  291,    0,
   60,   61,   62,   63,   64,    8,    8,    0,  294,    0,
    0,    0,  133,  133,  133,  133,  133,  133,  134,  134,
  134,  134,  134,    0,    0,    0,    0,    0,    0,    0,
   31,  244,    0,    4,    4,    0,    5,    5,    6,    6,
    4,    4,    0,    5,    5,    6,    6,    8,    8,    0,
    0,    0,    0,    4,    8,    8,    5,    0,    6,    0,
    0,    0,    0,    0,  147,    4,    4,    8,    5,    5,
    6,    6,    4,  152,    0,    5,    0,    6,    4,    8,
    8,    5,    0,    6,    4,    0,    8,    5,    0,    6,
    0,    0,    8,    0,    0,    0,    0,    4,    8,    0,
    5,  171,    6,    0,    4,    4,    0,    5,    5,    6,
    6,    8,    4,    0,    0,    5,  193,    6,    8,    8,
    4,    0,    0,    5,    4,    6,    8,    5,    4,    6,
    0,    5,    0,    6,    8,    0,    4,    0,    8,    5,
    0,    6,    8,    0,    0,  219,    4,    0,    0,    5,
    8,    6,  228,    0,    0,    0,  231,    0,    0,  234,
    8,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  248,    0,  250,    0,    0,    0,
    0,    0,  254,    0,    0,  256,  257,    0,  259,  260,
  261,    0,  263,  264,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  274,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  283,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                          1,
    2,   40,   40,   40,   44,   41,   45,    9,   10,   41,
    0,   44,   45,   45,   41,   43,   40,   45,   45,   59,
  123,   45,   24,    0,   42,   59,   59,   44,   41,   47,
   40,    0,  123,   41,   86,   45,   41,   44,  262,   45,
   45,   44,  269,    0,   61,   97,   48,  123,   41,  269,
  277,    0,   59,   43,   45,   45,   41,    2,   61,  271,
  272,  273,   40,    0,    9,  277,   43,  263,   45,   59,
  266,    0,  268,   41,   40,   43,  272,   45,   40,   40,
   46,  277,   59,    0,   46,   46,  277,  123,   42,   43,
   41,   45,   43,   47,   45,  274,  275,   41,   40,   41,
   44,   40,   42,   43,   46,   45,  277,   47,   42,   43,
  123,   45,   43,   47,   45,  123,   41,  119,   41,   44,
    4,   44,   42,   43,   45,   45,   59,   47,   59,   43,
  123,   45,   59,   45,   45,  125,   45,  263,  123,  123,
  266,   45,  268,   41,   28,  147,   45,  277,  125,  263,
  152,  277,  266,  267,  268,   43,  125,   45,  272,  161,
  277,   45,  272,  277,   41,    4,  261,   44,  125,  171,
   54,   59,  263,  274,  277,  266,  125,  268,   41,   41,
  182,  272,   44,   59,   59,  187,  277,  263,  125,   28,
  266,  193,  268,   41,   42,   43,  125,   45,   59,   47,
   39,  277,  270,   41,  123,   43,   45,   45,  125,  270,
   41,   59,   60,   44,   62,   54,  256,  219,  264,  265,
   41,   59,   60,   44,   62,  270,  228,  123,  256,  231,
   69,  265,  234,  261,   41,  274,  275,  277,  277,  277,
  277,  274,  274,  275,  276,  277,  248,  274,  250,  256,
  274,  275,  254,  277,  256,  257,  277,  259,  260,  261,
  277,  263,  264,  269,  274,  275,  256,  277,  274,  274,
  277,  261,  274,  263,  277,  123,  266,  267,  268,  256,
   59,  283,  272,  274,  261,  123,  263,  277,  256,  266,
  267,  268,  261,  123,  263,  272,  262,  266,  267,  268,
  277,  262,  256,  272,  261,  256,  263,  261,  277,  266,
  267,  268,  261,  277,  263,  272,  256,  266,  267,  268,
  277,  261,  256,  272,  261,  256,  263,  261,  277,  266,
  267,  268,  261,  123,  263,  272,  256,  266,  267,  268,
  277,  261,  256,  272,  261,  256,  263,  125,  277,  266,
  267,  268,  256,  274,  275,  272,  277,  256,  270,   59,
  277,  270,  274,  274,  275,  274,  277,   43,  256,   45,
  274,  275,  125,  277,  213,  274,  275,   41,  277,   43,
  125,   45,   41,   41,   60,   43,   62,   45,  264,  265,
   41,   10,  125,  125,   41,   59,   60,   44,   62,   53,
  125,    4,   60,  123,   62,   24,  264,  265,  256,  257,
  258,  259,  260,  261,   41,  125,   41,   40,  256,  257,
  258,  259,  260,  261,  125,   28,   80,   81,   82,   48,
  264,  265,  125,  125,  125,  263,   39,   59,  266,  267,
  268,  123,   45,   46,  272,  264,  265,   59,  123,  277,
   59,   54,  106,   56,  123,   59,  123,  123,  123,  123,
  123,  123,  123,  123,   59,  123,   69,   70,  123,   41,
  265,   41,   75,   41,  128,  125,  125,  265,   59,  265,
  265,  265,  125,  125,   59,  263,   59,    0,  266,  143,
  268,  265,   59,   59,  272,  125,    0,   59,   59,  277,
  261,  155,  156,  157,  158,  159,   59,  125,  125,  261,
  263,  125,    7,  266,  125,  268,  187,  187,  263,  272,
  125,  266,  135,  268,  277,  179,  125,  272,   28,   83,
  263,  263,  277,  266,  266,  268,  268,  140,  263,  125,
   56,  266,  161,  268,  277,  277,  125,  125,  182,  140,
   75,   70,  277,  263,  125,   -1,  266,  214,  268,   -1,
  214,   -1,  125,  182,   -1,   -1,  125,  277,  187,   -1,
  125,  263,  263,   -1,  266,  266,  268,  268,  125,   -1,
  256,  257,  258,  259,  260,  277,  277,   -1,  125,   -1,
   -1,   -1,  256,  257,  258,  259,  260,  261,  256,  257,
  258,  259,  260,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
  213,  214,   -1,  263,  263,   -1,  266,  266,  268,  268,
  263,  263,   -1,  266,  266,  268,  268,  277,  277,   -1,
   -1,   -1,   -1,  263,  277,  277,  266,   -1,  268,   -1,
   -1,   -1,   -1,   -1,  111,  263,  263,  277,  266,  266,
  268,  268,  263,  120,   -1,  266,   -1,  268,  263,  277,
  277,  266,   -1,  268,  263,   -1,  277,  266,   -1,  268,
   -1,   -1,  277,   -1,   -1,   -1,   -1,  263,  277,   -1,
  266,  148,  268,   -1,  263,  263,   -1,  266,  266,  268,
  268,  277,  263,   -1,   -1,  266,  163,  268,  277,  277,
  263,   -1,   -1,  266,  263,  268,  277,  266,  263,  268,
   -1,  266,   -1,  268,  277,   -1,  263,   -1,  277,  266,
   -1,  268,  277,   -1,   -1,  192,  263,   -1,   -1,  266,
  277,  268,  199,   -1,   -1,   -1,  203,   -1,   -1,  206,
  277,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,  221,   -1,  223,   -1,   -1,   -1,
   -1,   -1,  229,   -1,   -1,  232,  233,   -1,  235,  236,
  237,   -1,  239,  240,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,  251,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,  262,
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
"var_decl : INT_TYPE l_var error",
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
"func_body : l_sent_func ret_sent",
"func_body : ret_sent",
"l_sent_func : l_sent_func func_sent",
"l_sent_func : func_sent",
"func_sent : sent",
"func_sent : lambda_stmt",
"ret_sent : RETURN '(' expr ')' ';'",
"ret_sent : RETURN '(' expr ')'",
"exec_sent : if_stmt",
"exec_sent : assign_stmt",
"exec_sent : m_assign_stmt",
"exec_sent : for_stmt",
"exec_sent : func_call_stmt",
"exec_sent : print_stmt",
"l_exec_sent : l_exec_sent exec_sent",
"l_exec_sent : exec_sent",
"assign_stmt : ID WA_ASSIGN expr ';'",
"assign_stmt : prefix_var WA_ASSIGN expr ';'",
"assign_stmt : ID WA_ASSIGN error_terminal",
"assign_stmt : prefix_var WA_ASSIGN error_terminal",
"error_terminal : expr error ';'",
"m_assign_stmt : l_var '=' l_const ';'",
"m_assign_stmt : l_var '=' l_const",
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
"cond : expr comparator error ')'",
"cond : error_terminal",
"comparator : EQ",
"comparator : N_EQ",
"comparator : LT_OR_EQ",
"comparator : GT_OR_EQ",
"comparator : '>'",
"comparator : '<'",
"l_var : l_var ',' ID",
"l_var : l_var ID",
"l_var : ID",
"l_const : l_const ',' int_const",
"l_const : l_const int_const",
"l_const : int_const",
"func_call_stmt : ID '(' l_real_param ')' ';'",
"func_call_stmt : ID '(' l_real_param ')'",
"n_func_call : ID '(' l_real_param ')'",
"l_real_param : l_real_param ',' real_param",
"l_real_param : real_param",
"real_param : expr ARROW ID",
"real_param : lambda_decl ARROW ID",
"real_param : expr ARROW",
"real_param : lambda_decl ARROW",
"lambda_decl : '(' def_param ')' '{' l_exec_sent '}'",
"lambda_decl : '(' def_param ')' '{' l_exec_sent",
"lambda_decl : '(' def_param ')' l_exec_sent '}'",
"lambda_decl : '(' def_param ')' l_exec_sent",
"lamb_func_call : ID '(' ID ')'",
"lamb_func_call : ID '(' prefix_var ')'",
"lamb_func_call : ID '(' int_const ')'",
"lamb_func_call : ID '(' fl_const ')'",
"lambda_stmt : lamb_func_call ';'",
"lambda_stmt : lamb_func_call",
"print_stmt : PRINT '(' expr ')' ';'",
"print_stmt : PRINT '(' M_STRING ')' ';'",
"print_stmt : PRINT '(' expr ')'",
"print_stmt : PRINT '(' M_STRING ')'",
"print_stmt : PRINT '(' ')' ';'",
"for_stmt : FOR '(' ID FROM int_const TO int_const ')' '{' l_exec_sent '}'",
"for_stmt : FOR ID FROM int_const TO int_const '{' l_exec_sent '}'",
"for_stmt : FOR '(' ID FROM int_const TO int_const '{' l_exec_sent '}'",
"for_stmt : FOR ID FROM int_const TO int_const ')' '{' l_exec_sent '}'",
"for_stmt : FOR '(' ID FROM int_const TO int_const ')' '{' '}'",
"for_stmt : FOR '(' FROM int_const TO int_const ')' '{' l_exec_sent '}'",
"for_stmt : FOR '(' ID int_const TO int_const ')' '{' l_exec_sent '}'",
"for_stmt : FOR '(' ID FROM int_const int_const ')' '{' l_exec_sent '}'",
"for_stmt : FOR '(' ID FROM TO int_const ')' '{' l_exec_sent '}'",
"for_stmt : FOR '(' ID FROM int_const TO ')' '{' l_exec_sent '}'",
"for_stmt : FOR '(' ID FROM TO ')' '{' l_exec_sent '}'",
"prefix_var : ID '.' ID",
"int_const : INT_CONST",
"int_const : '-' INT_CONST",
"fl_const : FL_CONST",
"fl_const : '-' FL_CONST",
"factor : int_const",
"factor : fl_const",
"factor : ID",
"factor : prefix_var",
"factor : n_func_call",
"operador_term : '*'",
"operador_term : '/'",
"operador_expr : '+'",
"operador_expr : '-'",
"term : term operador_term factor",
"term : term operador_term error",
"term : factor",
"expr : expr operador_expr term",
"expr : error_terminal",
"expr : expr operador_expr error",
"expr : term",
};

//#line 231 "grammar.y"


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
                System.out.println("Linea " + line + ": Error: constante entera por debajo del valor minimo reconocible. Sera acotada a dicho valor (-32768)");
                negIntValue = (int) lowerbound;
                negLexeme = new StringBuilder("-"+ negIntValue);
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
                    System.out.println("Linea " + line + ". Error: la constante " + floatBuilt.toString() + " se encuentra por debajo del valor minimo negativo reconocible. Sera acotada a dicho valor (-1.17549435F-38).");
                    doubleValue = minFloat;
                    floatBuilt = new StringBuilder("-1.17549435F-38");
                } else if (mantisse > maxMantisse && exponent >= maxExponent) {
                    System.out.println("Linea " + line + ". Error: la constante " + floatBuilt.toString() + " se encuentra por encima del valor maximo negativo reconocible. Sera acotada a dicho valor (-3.40282347F+38).");
                    doubleValue = maxFloat;
                    floatBuilt = new StringBuilder("-3.40282347F+38");
                } else {
                    doubleValue = mantisse * Math.pow(10, exponent);
                    if (doubleValue > minFloat && doubleValue != 0.0){
                        System.out.println("Linea " + line + ". Error: la constante " + floatBuilt.toString() + " se encuentra por debajo del valor minimo negativo reconocible. Sera acotada a dicho valor (-1.17549435F-38).");
                        doubleValue = minFloat;
                        floatBuilt = new StringBuilder("-1.17549435F-38");
                    } else if (doubleValue < maxFloat){
                        System.out.println("Linea " + line + ". Error: la constante " + floatBuilt.toString() + " se encuentra por encima del valor maximo negativo reconocible. Sera acotada a dicho valor (-3.40282347F+38).");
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
//#line 720 "Parser.java"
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
//#line 11 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": inicio de programa");}
break;
case 2:
//#line 12 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": Error: falta de identificador de programa");}
break;
case 3:
//#line 13 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(2).obj).getNumberLine()+1) + ": Error: falta de llave de inicio de programa");}
break;
case 4:
//#line 14 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(0).obj).getNumberLine()+1) + ": Error: falta de llave de cierre de programa");}
break;
case 5:
//#line 15 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de ambos delimitadores de programa");}
break;
case 12:
//#line 30 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": declaracion de variable/s");}
break;
case 13:
//#line 31 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": Error: falta de ';' en declaracion de variables");}
break;
case 14:
//#line 34 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(7).obj).getNumberLine() + ": declaracion de funcion");}
break;
case 15:
//#line 35 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(6).obj).getNumberLine() + ": Error: falta de identificador de funcion");}
break;
case 21:
//#line 45 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de tipo de parametro formal");}
break;
case 23:
//#line 49 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal");}
break;
case 26:
//#line 56 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal lambda");}
break;
case 34:
//#line 72 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia return");}
break;
case 43:
//#line 87 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de asignacion");}
break;
case 44:
//#line 88 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de asignacion");}
break;
case 45:
//#line 89 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de ';' en sentencia de asignacion");}
break;
case 46:
//#line 90 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de ';' en sentencia de asignacion");}
break;
case 48:
//#line 96 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de asignacion multiple");}
break;
case 49:
//#line 97 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia multiple_assign");}
break;
case 50:
//#line 100 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(12).obj).getNumberLine() + ": sentencia IF con rama ELSE");}
break;
case 51:
//#line 101 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": sentencia IF sin rama ELSE");}
break;
case 52:
//#line 102 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF con rama ELSE");}
break;
case 53:
//#line 103 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(10).obj).getNumberLine() + ": Error: falta de ambos parentesis en condicion de IF con rama ELSE");}
break;
case 54:
//#line 104 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(11).obj).getNumberLine() + ": Error: falta de parentesis de cierre en condicion de IF con rama ELSE");}
break;
case 55:
//#line 105 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(11).obj).getNumberLine() + ": Error: falta de parentesis de inicio en condicion de IF con rama ELSE");}
break;
case 56:
//#line 106 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF con rama ELSE");}
break;
case 57:
//#line 107 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(7).obj).getNumberLine()+1) + ": Error: falta de cuerpo en primera rama de IF");}
break;
case 58:
//#line 108 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(3).obj).getNumberLine()+1) + ": Error: falta de cuerpo en segunda rama de IF");}
break;
case 59:
//#line 109 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF sin rama ELSE");}
break;
case 60:
//#line 110 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(10).obj).getNumberLine() + ": Error: falta de cuerpo en ambas ramas de IF");}
break;
case 61:
//#line 111 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(6).obj).getNumberLine() + ": Error: falta de ambos parentesis en condicion de IF sin rama ELSE");}
break;
case 62:
//#line 112 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(7).obj).getNumberLine() + ": Error: falta de parentesis de cierre en condicion de IF sin rama ELSE");}
break;
case 63:
//#line 113 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(7).obj).getNumberLine() + ": Error: falta de parentesis de inicio en condicion de IF sin rama ELSE");}
break;
case 64:
//#line 114 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF sin rama ELSE");}
break;
case 65:
//#line 115 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(3).obj).getNumberLine()+1) + ": Error: falta de cuerpo en IF");}
break;
case 67:
//#line 119 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": Error: falta de segundo operando en condicion de if");}
break;
case 68:
//#line 120 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de comparador entre expresiones en condicion de if");}
break;
case 76:
//#line 132 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre variables en declacion de variables");}
break;
case 79:
//#line 137 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre constantes en declaracion de constantes");}
break;
case 81:
//#line 141 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion");}
break;
case 82:
//#line 142 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ';' en sentencia de llamado a funcion");}
break;
case 83:
//#line 145 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": llamado a funcion");}
break;
case 88:
//#line 154 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 89:
//#line 155 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 90:
//#line 158 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": definicion de funcion lambda");}
break;
case 91:
//#line 159 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(0).obj).getNumberLine()+1) + ": Error: falta de llave de cierre en declaracion de lambda");}
break;
case 92:
//#line 160 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine() + ": Error: falta de llave de inicio en declaracion de lambda");}
break;
case 93:
//#line 161 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": Error: falta de ambas llaves de declaracion de lambda");}
break;
case 98:
//#line 170 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion lambda");}
break;
case 99:
//#line 171 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de llamado a funcion lambda");}
break;
case 100:
//#line 174 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 101:
//#line 175 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 102:
//#line 176 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 103:
//#line 177 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 104:
//#line 178 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de argumento en sentencia de PRINT");}
break;
case 105:
//#line 181 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(10).obj).getNumberLine() + ": sentencia de FOR");}
break;
case 106:
//#line 182 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": falta de ambos parentesis en condicion de FOR");}
break;
case 107:
//#line 183 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta parentesis de cierre en condicion de FOR");}
break;
case 108:
//#line 184 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta parentesis de inicio en condicion de FOR");}
break;
case 109:
//#line 185 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(1).obj).getNumberLine()+1) + ": falta cuerpo de FOR");}
break;
case 110:
//#line 186 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de identificador de variable de condicion de FOR");}
break;
case 111:
//#line 187 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de FROM en FOR");}
break;
case 112:
//#line 188 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de TO en FOR");}
break;
case 113:
//#line 189 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de primera constante en condicion de FOR");}
break;
case 114:
//#line 190 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de segunda constante en condicion de FOR");}
break;
case 115:
//#line 191 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": falta de ambas constantes en condicion de FOR");}
break;
case 118:
//#line 198 "grammar.y"
{check_integer_const_bounds( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 120:
//#line 202 "grammar.y"
{check_float_const_bounds( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 131:
//#line 221 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
case 134:
//#line 226 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en expresion");}
break;
case 135:
//#line 227 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
//#line 1153 "Parser.java"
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
