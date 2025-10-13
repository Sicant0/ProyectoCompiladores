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
   25,   25,   20,   20,   21,   21,   19,   19,   19,   19,
   19,   19,   19,   19,   19,   19,   19,   19,   19,   19,
   19,   19,   28,   28,   28,   29,   29,   29,   29,   29,
   29,    7,    7,    7,   27,   27,   27,   23,   23,   32,
   31,   31,   33,   33,   33,   33,   34,   34,   34,   34,
   35,   35,   35,   35,   17,   17,   24,   24,   24,   24,
   24,   22,   22,   22,   22,   22,   22,   22,   22,   22,
   22,   22,   26,   30,   30,   36,   36,   37,   37,   37,
   37,   37,   38,   38,   39,   39,   40,   40,   40,   18,
   18,   18,   18,
};
final static short yylen[] = {                            2,
    4,    3,    3,    3,    2,    2,    1,    1,    1,    1,
    1,    3,    3,    8,    7,    3,    1,    1,    1,    1,
    1,    2,    1,    2,    2,    1,    2,    1,    2,    1,
    1,    1,    5,    4,    1,    1,    1,    1,    1,    1,
    2,    1,    4,    4,    4,    3,   13,    9,   12,   11,
   12,   12,   12,   12,   12,    8,   11,    7,    8,    8,
    8,    8,    3,    4,    3,    1,    1,    1,    1,    1,
    1,    3,    2,    1,    3,    2,    1,    5,    4,    4,
    3,    1,    3,    3,    2,    2,    6,    5,    5,    4,
    4,    4,    4,    4,    2,    1,    5,    5,    4,    4,
    4,   11,    9,   10,   10,   10,   10,   10,   10,   10,
   10,    9,    3,    1,    2,    1,    2,    1,    1,    1,
    1,    1,    1,    1,    1,    1,    3,    3,    1,    3,
    3,    3,    1,
};
final static short yydefred[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    7,    8,    9,   10,   11,    0,   35,   36,   37,   38,
   39,   40,    0,    0,  114,  116,    0,    0,    0,    0,
  121,    0,  118,  122,  119,  129,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    3,    6,   73,
    0,    0,    0,    2,    0,    0,  115,  117,    0,   66,
   67,   68,   69,   70,   71,  126,  125,    0,    0,    0,
    0,  123,  124,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,   21,    0,   17,   18,   19,   20,
   13,   12,    0,    0,    0,    0,   82,    0,  113,    1,
   72,    0,    0,   77,    0,    0,    0,    0,    0,    0,
    0,  132,    0,   42,    0,    0,  128,  127,    0,  101,
    0,    0,    0,    0,    0,    0,    0,   25,   22,   24,
    0,    0,   43,    0,    0,    0,    0,    0,   45,    0,
   76,   44,   80,    0,    0,   64,    0,   41,    0,   98,
  131,   97,    0,    0,    0,    0,    0,    0,    0,   16,
    0,   83,   78,   81,   84,   75,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,   31,    0,    0,   28,   30,   32,    0,    0,
    0,    0,    0,    0,    0,    0,    0,   58,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,   15,   27,   29,   95,    0,   89,    0,   59,
    0,   62,    0,    0,   61,    0,    0,   60,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   14,    0,
    0,    0,    0,    0,   87,    0,    0,    0,    0,   48,
    0,    0,  103,    0,    0,  112,    0,    0,    0,    0,
    0,    0,    0,   91,   92,   93,   94,    0,    0,    0,
    0,    0,    0,    0,  105,  107,  110,  111,  104,  106,
    0,  109,  108,   33,    0,   57,    0,    0,    0,   50,
    0,  102,   51,   54,   55,    0,   53,   52,   47,
};
final static short yydgoto[] = {                          3,
   10,   11,  114,   13,   14,   15,   16,   86,  184,   87,
   88,   89,   90,  185,  186,  187,  188,   95,   17,   18,
   19,   20,   21,   22,  115,   23,  103,   32,   68,   33,
   96,   34,   97,   98,  189,   35,   36,   74,   69,   37,
};
final static short yysindex[] = {                       -99,
  -42, -143,    0,  -35,   14,  -36,  -34,   23, -143,  243,
    0,    0,    0,    0,    0,  -31,    0,    0,    0,    0,
    0,    0, -248,  265,    0,    0,   36,   68, -153,  126,
    0,  -16,    0,    0,    0,    0,   10,   59, -236, -237,
   32, -212,  -41,   68,   -2, -209,  283,    0,    0,    0,
 -198,  -26,   68,    0,   -2,  -13,    0,    0,   46,    0,
    0,    0,    0,    0,    0,    0,    0,   64,   73, -210,
  -15,    0,    0,   81,   71,   77,  153,  -26,  -26,   17,
 -212, -139, -135, -128,    0,   33,    0,    0,    0,    0,
    0,    0,   21, -128,   96,   42,    0, -100,    0,    0,
    0, -107,   -8,    0,  111,   57, -210,   52,    0,  136,
   74,    0,   10,    0,  273, -210,    0,    0,  124,    0,
  167,  132,  -56,  -51,   70,  -50,   61,    0,    0,    0,
   94, -212,    0,  181,  -48,  173,   -2,  -44,    0,  -26,
    0,    0,    0,  290,  296,    0,  -83,    0,  300,    0,
    0,    0,  -26,  -26,  -25,   79,  -26,  115, -178,    0,
  236,    0,    0,    0,    0,    0,  -65,  -63,  312,  129,
  175,  -54,  -12,  218,  139,  223,  -24,  256,  264, -178,
  269,   38,    0,  241, -178,    0,    0,    0,  310, -210,
  357,  254,  320,  258,  328,  -52, -210,    0,  268,  329,
 -210,  270,  271, -210,  276,  284,   -7,  287,  289,  292,
   68,   51,    0,    0,    0,    0,  361,    0, -210,    0,
  369,    0,  291,  337,    0,  373, -210,    0,  389, -210,
 -210,  393, -210, -210, -210,  295, -210, -210,    0,  164,
    4,  378,  383,  386,    0,  405,  163,  409,  413,    0,
  166,  429,    0,  436,  444,    0,  451,  459,  475,  476,
  482,  483,  374,    0,    0,    0,    0,  169,  376,  171,
  174,  501,  387,  177,    0,    0,    0,    0,    0,    0,
  505,    0,    0,    0,  392,    0,  396,  398,  -47,    0,
  402,    0,    0,    0,    0,  403,    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,  -22,    0,  443,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  104,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  114,    0,    0,    0,
  -33,    0,    0,    0,    0,    0,  445,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,   62,   87,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    2,    0,    0,    0,    0,    0,  335,    0,
    7,    0,  144,    0,    0,    0,    0,    0,   15,    0,
    0,   27,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  109,   35,    0,  121,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  -22,    0,    0,    0,    0,    0,    0,  197,    0,
  183,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  186,    0,    0,    0,
    0,    0,    0,   47,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
   28,   50,   90,  150,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  327,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,   55,    0,    0,    0,
};
final static short yygindex[] = {                         0,
   40,  307,   -1,    0,    0,    0,  460,  390,  288,  338,
  -53,    0,    0,    0,  293,  294,    0,  388,    0,    0,
    0,    0,    0,    0,  384,  385,    0,  447,    0,  370,
  417,    0,  339,    0,    0,  272,  406,    0,    0,  408,
};
final static int YYTABLESIZE=782;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         12,
   12,   46,   51,   40,   28,   42,  225,   12,   12,   29,
   74,  297,   51,   53,  100,  175,  206,   92,  102,  102,
  102,   74,   12,    2,   71,   74,   99,  108,  202,   52,
  130,   79,   78,  236,   79,  140,  102,   94,   74,   80,
  134,   24,   29,   55,  264,   12,   56,   63,   47,   46,
  139,   72,    4,   38,   49,    5,   73,    6,   82,   83,
   84,  102,   45,   67,   85,   66,    8,   99,   46,  120,
  120,   81,  120,  131,  120,   55,  132,  212,  101,  133,
    9,   46,  136,   46,    4,  137,  109,    5,  181,    6,
   94,  121,  121,    7,  121,   29,  121,  143,  182,   76,
  137,  158,   26,   29,  132,   26,   70,  116,   29,  107,
  201,  119,   29,  148,  102,  235,   67,   29,   66,    4,
   57,   58,    5,  102,    6,   29,   46,   23,    7,   63,
   23,  118,  118,    8,  118,  120,  118,  128,   67,  100,
   66,  129,  148,   83,  120,  120,  120,  148,  120,   85,
  120,   99,   85,   67,  133,   66,  133,   12,  133,   79,
  138,   86,  120,  120,   86,  120,   57,  148,   67,  142,
   66,   56,  133,  133,  145,  133,  146,    1,   12,   49,
  170,  171,  150,   12,  130,   65,  130,   64,  130,  148,
  152,  119,  119,  122,  119,   67,  119,   66,  192,  193,
  194,  195,  130,  130,  263,  130,   67,  151,   66,  199,
  200,  223,  224,  153,   91,  148,  159,  296,  154,  157,
    4,  161,   74,    5,  148,    6,  120,  148,  162,    7,
  148,  163,  165,  198,    8,   50,  133,  180,   25,   26,
   39,   27,   41,   74,  148,   50,  148,   25,   25,   25,
  148,  197,  148,  148,   74,  148,  148,  148,  203,  148,
  148,  204,   46,  205,   46,   25,  130,   46,   46,   46,
  148,   25,   26,   46,   27,  100,  121,  100,   46,  148,
  100,  100,  100,  120,   44,  125,  100,   99,  120,   99,
   25,  100,   99,   99,   99,   79,  208,   79,   99,   44,
   79,   79,   79,   99,  209,  121,   79,   56,  211,   56,
  121,   79,   56,   56,   56,   49,   49,   49,   56,  110,
   49,   49,   49,   56,   25,   26,   49,  241,  112,  121,
   49,   49,   25,   26,   75,   27,  117,   25,   26,  155,
   27,   25,   26,   25,   27,  118,   25,   26,  177,   27,
  118,  121,   25,   49,   25,   26,  135,   27,  190,  120,
  120,  120,  120,  120,  120,  213,  121,   48,  216,  133,
  133,  133,  133,  133,  133,   65,  219,  131,  220,  131,
  221,   59,   60,   61,   62,   63,  222,  228,   31,   54,
  227,   30,  230,  231,  131,  250,  131,  147,  233,  130,
  130,  130,  130,  130,  130,  119,  234,  100,  121,  237,
  119,  238,   31,  249,  167,   30,  239,  260,  265,  121,
  168,  104,   31,  266,  172,   77,  267,  269,   31,   31,
  273,   93,  284,  285,  286,  287,  196,   31,  288,   31,
  105,  291,    5,   90,    4,  290,   88,  123,  124,  126,
  293,   34,   31,   31,  294,  111,  295,   65,   31,   96,
  298,  299,   96,   96,   96,  183,   43,  210,   96,  160,
  127,  106,  141,   96,   56,  164,  113,  214,  215,  118,
    0,  218,    0,  244,    0,  245,  183,    0,    0,    0,
  144,  183,    0,  247,  156,    0,    0,  251,    4,  149,
    0,    5,    0,    6,    0,    4,    0,    0,    5,  166,
    6,    0,    8,  253,    7,    0,    0,  256,    0,    8,
    0,   31,  173,  174,  176,  178,  179,    4,  169,  268,
    5,    0,    6,  270,    0,    4,    7,  271,    5,    0,
    6,    8,    0,    0,  191,    4,  207,    0,    5,    8,
    6,    0,    4,  274,    7,    5,    0,    6,    4,    8,
  275,    5,    4,    6,    0,    5,    8,    6,  276,    0,
    0,    0,    8,  217,    4,  277,    8,    5,    0,    6,
  226,  243,    0,  278,  229,    0,    0,  232,    8,    0,
  131,  131,  131,  131,  131,   31,  242,    0,  240,  279,
  280,    0,  246,    0,  248,    0,  282,  283,    0,    0,
  252,    0,    0,  254,  255,    0,  257,  258,  259,    4,
  261,  262,    5,    4,    6,  289,    5,    0,    6,  292,
    0,    4,  272,    8,    5,    4,    6,    8,    5,    0,
    6,    0,    0,  281,    0,    8,    0,    0,    0,    8,
    0,    4,    0,    0,    5,    4,    6,    0,    5,    0,
    6,    0,    0,    0,    0,    8,    0,    4,    0,    8,
    5,    4,    6,    0,    5,    4,    6,    0,    5,    0,
    6,    8,    0,    0,    0,    8,    0,    0,    0,    8,
    0,    4,    0,    0,    5,    0,    6,    0,    4,    0,
    0,    5,    0,    6,    0,    8,    4,    0,    0,    5,
    0,    6,    8,    4,    0,    0,    5,    0,    6,    0,
    8,    4,    0,    0,    5,    0,    6,    8,    0,    0,
    0,    0,    0,    0,    0,    8,    0,    4,    4,    0,
    5,    5,    6,    6,    4,    4,    0,    5,    5,    6,
    6,    8,    8,    0,    0,    0,    0,    0,    8,    8,
    0,    0,    0,    4,    0,    0,    5,    4,    6,    0,
    5,    0,    6,    0,    0,    0,    0,    8,    0,    0,
    0,    8,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                          1,
    2,    0,   44,   40,   40,   40,   59,    9,   10,   45,
   44,   59,   44,  262,    0,   41,   41,   59,   45,   45,
   45,   44,   24,  123,   41,   59,    0,   41,   41,   61,
   84,  269,  269,   41,    0,   44,   45,   40,   61,  277,
   94,    2,   45,   40,   41,   47,    0,   41,    9,   46,
   59,   42,  263,   40,    0,  266,   47,  268,  271,  272,
  273,   45,   40,   43,  277,   45,  277,  277,   46,   42,
   43,   40,   45,   41,   47,   40,   44,   40,  277,   59,
  123,   46,   41,   46,  263,   44,   41,  266,  267,  268,
   40,   42,   43,  272,   45,   45,   47,   41,  277,   41,
   44,   41,   41,   45,   44,   44,  123,  123,   45,  123,
  123,   41,   45,  115,   45,  123,   43,   45,   45,  263,
  274,  275,  266,   45,  268,   45,  125,   41,  272,  123,
   44,   42,   43,  277,   45,   59,   47,  277,   43,  125,
   45,  277,  144,  272,   41,   42,   43,  149,   45,   41,
   47,  125,   44,   43,   41,   45,   43,  159,   45,  125,
  261,   41,   59,   60,   44,   62,  274,  169,   43,   59,
   45,  125,   59,   60,  123,   62,   41,  277,  180,  125,
  264,  265,   59,  185,   41,   60,   43,   62,   45,  191,
   59,   42,   43,   41,   45,   43,   47,   45,  264,  265,
  264,  265,   59,   60,   41,   62,   43,   41,   45,  264,
  265,  264,  265,  270,  256,  217,  123,  265,  270,  270,
  263,   41,  256,  266,  226,  268,  123,  229,  277,  272,
  232,   59,  277,   59,  277,  277,  123,  123,  274,  275,
  277,  277,  277,  277,  246,  277,  248,  274,  274,  274,
  252,  123,  254,  255,  277,  257,  258,  259,   41,  261,
  262,  123,  261,   41,  263,  274,  123,  266,  267,  268,
  272,  274,  275,  272,  277,  261,  256,  263,  277,  281,
  266,  267,  268,  256,  262,  269,  272,  261,  261,  263,
  274,  277,  266,  267,  268,  261,   41,  263,  272,  262,
  266,  267,  268,  277,   41,  256,  272,  261,   40,  263,
  261,  277,  266,  267,  268,  261,   10,  263,  272,  256,
  266,  267,  268,  277,  274,  275,  272,  277,  256,  256,
   24,  277,  274,  275,  276,  277,  256,  274,  275,  270,
  277,  274,  275,  274,  277,  256,  274,  275,  270,  277,
  261,  256,  274,   47,  274,  275,  261,  277,  123,  256,
  257,  258,  259,  260,  261,  125,  256,  125,   59,  256,
  257,  258,  259,  260,  261,   41,  123,   43,   59,   45,
  123,  256,  257,  258,  259,  260,   59,   59,    4,  125,
  123,    4,  123,  123,   60,   59,   62,  125,  123,  256,
  257,  258,  259,  260,  261,  256,  123,  125,  256,  123,
  261,  123,   28,  123,  125,   28,  125,  123,   41,  256,
  125,   52,   38,   41,  125,   38,   41,  265,   44,   45,
  265,   44,   59,  265,   59,  265,  125,   53,  265,   55,
   53,  265,    0,  261,    0,   59,  261,   78,   79,   80,
   59,  125,   68,   69,   59,   68,   59,  123,   74,  263,
   59,   59,  266,  267,  268,  159,    7,  180,  272,  132,
   81,   55,  103,  277,   28,  137,   69,  185,  185,   74,
   -1,  125,   -1,  212,   -1,  125,  180,   -1,   -1,   -1,
  107,  185,   -1,  125,  125,   -1,   -1,  125,  263,  116,
   -1,  266,   -1,  268,   -1,  263,   -1,   -1,  266,  140,
  268,   -1,  277,  125,  272,   -1,   -1,  125,   -1,  277,
   -1,  137,  153,  154,  155,  156,  157,  263,  145,  125,
  266,   -1,  268,  125,   -1,  263,  272,  125,  266,   -1,
  268,  277,   -1,   -1,  161,  263,  177,   -1,  266,  277,
  268,   -1,  263,  125,  272,  266,   -1,  268,  263,  277,
  125,  266,  263,  268,   -1,  266,  277,  268,  125,   -1,
   -1,   -1,  277,  190,  263,  125,  277,  266,   -1,  268,
  197,  212,   -1,  125,  201,   -1,   -1,  204,  277,   -1,
  256,  257,  258,  259,  260,  211,  212,   -1,  211,  125,
  125,   -1,  219,   -1,  221,   -1,  125,  125,   -1,   -1,
  227,   -1,   -1,  230,  231,   -1,  233,  234,  235,  263,
  237,  238,  266,  263,  268,  125,  266,   -1,  268,  125,
   -1,  263,  249,  277,  266,  263,  268,  277,  266,   -1,
  268,   -1,   -1,  260,   -1,  277,   -1,   -1,   -1,  277,
   -1,  263,   -1,   -1,  266,  263,  268,   -1,  266,   -1,
  268,   -1,   -1,   -1,   -1,  277,   -1,  263,   -1,  277,
  266,  263,  268,   -1,  266,  263,  268,   -1,  266,   -1,
  268,  277,   -1,   -1,   -1,  277,   -1,   -1,   -1,  277,
   -1,  263,   -1,   -1,  266,   -1,  268,   -1,  263,   -1,
   -1,  266,   -1,  268,   -1,  277,  263,   -1,   -1,  266,
   -1,  268,  277,  263,   -1,   -1,  266,   -1,  268,   -1,
  277,  263,   -1,   -1,  266,   -1,  268,  277,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,  277,   -1,  263,  263,   -1,
  266,  266,  268,  268,  263,  263,   -1,  266,  266,  268,
  268,  277,  277,   -1,   -1,   -1,   -1,   -1,  277,  277,
   -1,   -1,   -1,  263,   -1,   -1,  266,  263,  268,   -1,
  266,   -1,  268,   -1,   -1,   -1,   -1,  277,   -1,   -1,
   -1,  277,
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
"expr : expr error ')'",
"expr : expr operador_expr error",
"expr : term",
};

//#line 227 "grammar.y"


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
//#line 710 "Parser.java"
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
//#line 92 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de asignacion multiple");}
break;
case 46:
//#line 93 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia multiple_assign");}
break;
case 47:
//#line 96 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(12).obj).getNumberLine() + ": sentencia IF con rama ELSE");}
break;
case 48:
//#line 97 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": sentencia IF sin rama ELSE");}
break;
case 49:
//#line 98 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF con rama ELSE");}
break;
case 50:
//#line 99 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(10).obj).getNumberLine() + ": Error: falta de ambos parentesis en condicion de IF con rama ELSE");}
break;
case 51:
//#line 100 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(11).obj).getNumberLine() + ": Error: falta de parentesis de cierre en condicion de IF con rama ELSE");}
break;
case 52:
//#line 101 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(11).obj).getNumberLine() + ": Error: falta de parentesis de inicio en condicion de IF con rama ELSE");}
break;
case 53:
//#line 102 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF con rama ELSE");}
break;
case 54:
//#line 103 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(7).obj).getNumberLine()+1) + ": Error: falta de cuerpo en primera rama de IF");}
break;
case 55:
//#line 104 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(3).obj).getNumberLine()+1) + ": Error: falta de cuerpo en segunda rama de IF");}
break;
case 56:
//#line 105 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF sin rama ELSE");}
break;
case 57:
//#line 106 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(10).obj).getNumberLine() + ": Error: falta de cuerpo en ambas ramas de IF");}
break;
case 58:
//#line 107 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(6).obj).getNumberLine() + ": Error: falta de ambos parentesis en condicion de IF sin rama ELSE");}
break;
case 59:
//#line 108 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(7).obj).getNumberLine() + ": Error: falta de parentesis de cierre en condicion de IF sin rama ELSE");}
break;
case 60:
//#line 109 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(7).obj).getNumberLine() + ": Error: falta de parentesis de inicio en condicion de IF sin rama ELSE");}
break;
case 61:
//#line 110 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF sin rama ELSE");}
break;
case 62:
//#line 111 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(3).obj).getNumberLine()+1) + ": Error: falta de cuerpo en IF");}
break;
case 64:
//#line 115 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": Error: falta de segundo operando en condicion de if");}
break;
case 65:
//#line 116 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": Error: falta de comparador entre expresiones en condicion de if");}
break;
case 73:
//#line 128 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre variables en declacion de variables");}
break;
case 76:
//#line 133 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre constantes en declaracion de constantes");}
break;
case 78:
//#line 137 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion");}
break;
case 79:
//#line 138 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ';' en sentencia de llamado a funcion");}
break;
case 80:
//#line 141 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": llamado a funcion");}
break;
case 85:
//#line 150 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 86:
//#line 151 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 87:
//#line 154 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": definicion de funcion lambda");}
break;
case 88:
//#line 155 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(0).obj).getNumberLine()+1) + ": Error: falta de llave de cierre en declaracion de lambda");}
break;
case 89:
//#line 156 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine() + ": Error: falta de llave de inicio en declaracion de lambda");}
break;
case 90:
//#line 157 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": Error: falta de ambas llaves de declaracion de lambda");}
break;
case 95:
//#line 166 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion lambda");}
break;
case 96:
//#line 167 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de llamado a funcion lambda");}
break;
case 97:
//#line 170 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 98:
//#line 171 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 99:
//#line 172 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 100:
//#line 173 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 101:
//#line 174 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de argumento en sentencia de PRINT");}
break;
case 102:
//#line 177 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(10).obj).getNumberLine() + ": sentencia de FOR");}
break;
case 103:
//#line 178 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": falta de ambos parentesis en condicion de FOR");}
break;
case 104:
//#line 179 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta parentesis de cierre en condicion de FOR");}
break;
case 105:
//#line 180 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta parentesis de inicio en condicion de FOR");}
break;
case 106:
//#line 181 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(1).obj).getNumberLine()+1) + ": falta cuerpo de FOR");}
break;
case 107:
//#line 182 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de identificador de variable de condicion de FOR");}
break;
case 108:
//#line 183 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de FROM en FOR");}
break;
case 109:
//#line 184 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de TO en FOR");}
break;
case 110:
//#line 185 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de primera constante en condicion de FOR");}
break;
case 111:
//#line 186 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de segunda constante en condicion de FOR");}
break;
case 112:
//#line 187 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": falta de ambas constantes en condicion de FOR");}
break;
case 115:
//#line 194 "grammar.y"
{check_integer_const_bounds( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 117:
//#line 198 "grammar.y"
{check_float_const_bounds( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 128:
//#line 217 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
case 131:
//#line 222 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en expresion");}
break;
case 132:
//#line 223 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
//#line 1135 "Parser.java"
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
