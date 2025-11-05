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






//#line 2 "grammar4.y"
    import lexer.lexicalanalyzer.LexicalAnalyzer;
    import lexer.symboltable.*;
    import lexer.token.Token;
//#line 21 "Parser.java"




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
    0,    0,    0,    0,    0,    1,    1,    2,    2,    2,
    4,    4,    5,    6,    6,    8,    8,   10,   10,   10,
   10,   11,   11,   12,   13,   13,    9,    9,   14,   14,
   16,   16,   15,   15,    3,    3,    3,    3,    3,    3,
   25,   25,   20,   20,   20,   20,   21,   21,   19,   29,
   29,   29,   29,   29,   29,   29,   30,   30,   30,   31,
   31,   31,   28,   28,   28,   28,   28,   28,   28,   28,
   28,   32,   32,   32,   32,   32,   32,    7,    7,    7,
   27,   27,   27,   23,   23,   36,   35,   35,   37,   37,
   37,   37,   38,   38,   38,   38,   39,   39,   39,   39,
   39,   17,   17,   24,   24,   24,   24,   24,   22,   41,
   42,   42,   42,   42,   42,   42,   42,   42,   42,   42,
   42,   43,   43,   43,   26,   34,   34,   40,   44,   45,
   45,   45,   47,   47,   48,   48,   49,   49,   49,   18,
   18,   18,   18,   33,   33,   46,   46,   46,   46,   46,
};
final static short yylen[] = {                            2,
    4,    3,    3,    3,    2,    2,    1,    1,    1,    2,
    1,    1,    3,    8,    7,    3,    1,    1,    1,    1,
    1,    2,    1,    2,    2,    1,    2,    1,    2,    1,
    1,    1,    5,    4,    1,    1,    1,    1,    1,    1,
    2,    1,    4,    4,    5,    5,    4,    3,    3,    3,
    5,    2,    4,    4,    2,    3,    3,    2,    2,    3,
    2,    2,    5,    4,    4,    3,    4,    3,    3,    2,
    2,    1,    1,    1,    1,    1,    1,    3,    2,    1,
    3,    2,    1,    5,    4,    4,    3,    1,    3,    3,
    2,    2,    6,    5,    5,    4,    4,    4,    4,    4,
    4,    2,    1,    5,    5,    4,    4,    4,    3,    1,
    7,    5,    6,    6,    6,    6,    6,    6,    6,    5,
    2,    3,    2,    2,    3,    1,    1,    2,    2,    1,
    1,    1,    1,    1,    1,    1,    3,    3,    1,    3,
    2,    3,    1,    3,    1,    1,    1,    1,    1,    1,
};
final static short yydefred[] = {                         0,
    0,    0,    0,    0,    0,    0,  110,    0,    0,    0,
    0,    7,    8,    9,   11,   12,    0,   35,   36,   37,
   38,   39,   40,    0,    0,    0,   10,    0,  146,  147,
    0,    0,    0,    0,  149,    0,  150,  130,  131,  139,
  132,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    3,    6,   79,    0,    0,    0,    0,    0,    0,    0,
    2,   71,    0,    0,  129,  128,   72,   73,   74,   75,
   76,   77,  136,  135,    0,    0,  145,    0,    0,    0,
   49,    0,  133,  134,    0,    0,    0,    0,    0,    0,
    0,    0,   21,    0,   17,   18,   19,   20,   13,    0,
    0,    0,    0,   88,    0,  125,    1,   78,  126,    0,
    0,   83,  127,    0,  121,    0,    0,    0,    0,    0,
  109,    0,    0,    0,    0,   69,    0,  142,    0,   59,
   58,   42,    0,    0,    0,    0,   52,  138,  137,    0,
  108,    0,    0,    0,   25,   22,   24,    0,    0,    0,
   43,    0,    0,    0,    0,    0,   47,    0,   82,    0,
   44,    0,    0,    0,    0,  124,  123,    0,   86,    0,
   67,   65,  144,   57,   41,   56,    0,    0,    0,   50,
  105,  104,    0,    0,   16,   45,    0,   89,   84,   87,
   90,   81,   46,    0,    0,    0,    0,    0,  122,   63,
   62,   61,    0,    0,   53,    0,    0,    0,   31,    0,
    0,   28,   30,   32,    0,    0,    0,    0,    0,  120,
    0,    0,    0,    0,   60,   51,    0,    0,    0,   15,
   27,   29,  102,    0,   95,  113,  115,  118,  119,    0,
  117,  116,   14,    0,    0,    0,    0,    0,    0,    0,
    0,   93,  111,    0,  101,   97,   98,   99,  100,   33,
};
final static short yydgoto[] = {                          3,
   11,   12,   13,   14,   15,   16,   17,   94,  210,   95,
   96,   97,   98,  211,  212,  213,  214,  102,   18,   19,
   20,   21,   22,   23,  133,   35,  111,   36,   81,   82,
  179,   75,  143,  112,  103,   37,  104,  105,  215,   38,
   25,   60,  121,   39,   40,   41,  127,   78,   42,
};
final static short yysindex[] = {                      -115,
  234,  476,    0,  -11,  -40,  -12,    0,  -28,   22,  476,
  272,    0,    0,    0,    0,    0,  -31,    0,    0,    0,
    0,    0,    0, -218,  -38,  376,    0,  -69,    0,    0,
   17,  181, -204,  310,    0, -116,    0,    0,    0,    0,
    0,   37,  -16,   16,  -74,  -21,  181,  -34, -213,  391,
    0,    0,    0, -205,  -26,  181,  -43, -172, -243, -109,
    0,    0,  -34,  310,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  181,   18,    0,  208,  -17,  284,
    0,  224,    0,    0,  218,   50,   42,   72,  -74, -167,
 -156, -149,    0,   45,    0,    0,    0,    0,    0,  172,
 -149,  176,  101,    0, -133,    0,    0,    0,    0, -144,
    8,    0,    0,  330,    0,  -26,  -26,  -42,   10,  412,
    0,  152,  181,   62,  118,    0,  238,    0,   37,    0,
    0,    0,  432,   28,  -92,   82,    0,    0,    0,  111,
    0,  115,   37,  179,    0,    0,    0,   63,  -74,  129,
    0,  124,  -86,  146,  -34,  -82,    0,  -26,    0,  153,
    0,  -56,  -48,   86,  -46,    0,    0,  433,    0,  130,
    0,    0,    0,    0,    0,    0,  104,  449,  -55,    0,
    0,    0,  119, -190,    0,    0,  268,    0,    0,    0,
    0,    0,    0,  -26,  -26,  -24,  106,  -26,    0,    0,
    0,    0,  450,  177,    0, -190,  215,   35,    0,  164,
 -190,    0,    0,    0,  212, -178,  456,  253,  265,    0,
  266,   -8,  288,  289,    0,    0,  206,  181,  -30,    0,
    0,    0,    0,  457,    0,    0,    0,    0,    0,  298,
    0,    0,    0,  136,    0,  307,   92,  309,  321,  328,
    0,    0,    0,  312,    0,    0,    0,    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,   -3,    0,
  378,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
   77,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,   84,    0,    2,    0,    0,    0,    0,    0,  386,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  334,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  184,
  261,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    1,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  340,  -88,    0,    0,    0,  107,    0,
    0,    0,    0,    0,    0,    9,    0,    0,    0,   24,
    0,   32,  -23,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  276,   47,    0,  362,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  -80,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,   55,    0,    0,    0,   -3,    0,    0,
    0,    0,    0,    0, -161,    0,  137,  -78,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  138,    0,    0,    0,    0,    0,  -72,
    0,    0,    0,    0,   51,  140,  147,  159,    0,  166,
  113,    0,    0,  287,    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
   40,  418,  339,    0,    0,    0,  408,  329,  217,  277,
  -52,    0,    0,    0,  214,  220,    0,  430,    0,    0,
    0,    0,    0,    0, -104,  468,    0,    0,    0,    0,
    0,  368,    5,  619,  375,    0,  290,    0,    0,  210,
    0,    0,    0,  509,  357,  396,  -15,    0,  370,
};
final static int YYTABLESIZE=848;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         32,
   48,   59,  110,  205,   33,  101,   80,    2,   55,  101,
   33,   45,   54,  120,   33,  168,  220,  141,  110,  141,
  110,  141,   54,  107,   87,  117,   85,   43,   33,   55,
  178,  106,  239,  118,   66,  141,  110,   99,   76,  147,
   80,   26,   64,   56,  112,   80,   85,   27,  152,   50,
  114,  158,  110,   62,   54,   89,   63,   80,  126,   83,
   80,   48,   49,  106,   84,    4,  157,   49,  124,   65,
   66,  108,    5,  203,  229,    6,  207,    7,   83,  115,
   49,    8,  217,   84,    5,  148,  208,    6,  149,    7,
  140,  126,  146,  146,  103,  146,  116,  146,    9,  141,
  141,  103,  171,   83,  103,  103,  103,  130,   84,  145,
  103,  234,  142,   85,   74,  103,   73,  148,  148,  148,
  146,  148,   91,  148,  143,   48,  143,  156,  143,   65,
  110,   63,  256,   55,  166,  148,  148,   49,  148,   79,
  180,  154,  143,  143,  155,  143,  119,  140,  107,  140,
  110,  140,  176,  127,  131,  131,  106,  131,  172,  131,
   74,    1,   73,  177,  187,  140,  140,   66,  140,  181,
  200,   85,   74,  182,   73,   64,  254,  112,   74,   54,
   73,  147,  147,  114,  147,  184,  147,  186,  148,  148,
  188,  148,  169,  148,  191,  155,   90,   91,   92,  148,
  149,  149,   93,  149,  189,  149,  143,  130,  130,  204,
  130,  193,  130,  194,   74,   28,   73,   57,   74,  183,
   73,  195,  149,  198,   26,   33,  164,   26,  201,  140,
  151,  109,  141,   29,   30,  226,   31,  141,   58,   29,
   30,  206,   31,  245,  246,   53,  247,  109,   44,  109,
  141,  141,   33,  141,  228,   53,   48,   29,   30,   86,
   31,   48,   33,   48,   55,  109,   48,   48,   48,   55,
  233,   55,   48,   80,   55,   55,   55,   48,   80,  107,
   55,  109,  137,   47,  107,   55,  107,  106,  230,  107,
  107,  107,  106,  236,  106,  107,   47,  106,  106,  106,
  107,   23,   85,  106,   23,  237,  238,   85,  106,   85,
   54,  146,   85,   85,   85,   54,   91,   54,   85,   91,
   54,   54,   54,   85,  146,  146,   54,  146,  241,  242,
  243,   54,  148,  148,  148,  148,  148,  148,  253,  143,
  143,  143,  143,  143,  143,   29,   30,  255,   31,  257,
  148,  148,   74,  148,   73,  196,   10,  143,  143,  109,
  143,  258,  140,  140,  140,  140,  140,  140,  259,   72,
  260,   71,   74,  131,   73,  222,  141,    5,  141,  109,
  140,  140,  141,  140,  141,    4,  131,  131,  161,  131,
  216,   29,   30,  141,   31,  141,   51,   96,   94,  141,
  147,  141,   92,   29,   30,   92,   31,  148,  131,   29,
   30,   34,   31,  147,  147,   46,  147,  144,  132,  149,
  148,  148,  227,  148,  231,  185,  130,  150,   52,   77,
  232,  123,  149,  149,   34,  149,  153,  122,  250,  130,
  130,  139,  130,   52,  190,   29,   30,  129,   31,   29,
   30,    0,   31,    0,   29,   30,   70,   31,  132,   77,
    0,   64,   68,  128,    0,    0,    0,   52,   24,   24,
    0,  175,   88,  138,    0,    0,  100,   24,   24,  134,
    0,   29,   30,   77,   31,  114,    0,  135,  136,    4,
    0,   29,   30,   24,   31,   77,    5,   77,    0,    6,
   61,    7,    0,    0,  125,    8,  175,    0,    0,   77,
    9,   29,   30,    0,   31,  107,  132,   24,    0,    0,
   77,    0,  173,    0,    0,  132,    0,    4,    0,    0,
    5,    0,    0,    6,    5,    7,  167,    6,    0,    7,
    0,  175,    0,    8,    9,    0,    5,   24,    9,    6,
    0,    7,  170,    0,  132,  175,  174,  199,    0,    0,
    9,    0,    0,  113,    0,   77,   67,   68,   69,   70,
    0,    0,  175,  202,  225,    0,    0,    0,    0,    0,
  235,  252,    0,   29,   30,  160,   31,   24,    0,   70,
  141,  141,  141,  141,    0,   68,  141,  141,  141,  141,
   24,  209,    0,   29,   30,    0,   31,  141,  141,    0,
  141,    0,    0,  141,  141,    0,  141,    0,    0,  113,
    0,    0,    0,  209,  113,  113,  113,    0,  209,    0,
    0,    4,    0,    0,    0,   24,    0,    0,    5,   77,
    0,    6,    0,    7,    0,   24,    4,    8,    0,    0,
    0,   24,    9,    5,   24,    0,    6,  244,    7,    0,
    0,    0,    8,    0,    0,    0,  113,    9,    0,    0,
   24,    0,  113,   24,    5,    0,    0,    6,   24,    7,
    0,    0,    0,   24,   24,    0,    0,    0,    9,    0,
    0,    0,    0,    0,    5,    5,  248,    6,    6,    7,
    7,   24,  113,  113,  113,  113,  113,    0,    9,    9,
    0,    5,    5,    0,    6,    6,    7,    7,    5,    5,
    0,    6,    6,    7,    7,    9,    9,    0,    0,  159,
  113,    4,    9,    9,  162,  163,  165,  251,    5,    0,
    0,    6,    0,    7,    0,    0,    0,    8,    0,    0,
    0,    0,    9,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  192,    0,    0,    0,
    0,    0,  197,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  218,  219,  221,  223,  224,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  240,    0,    0,    0,    0,    0,    0,  249,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         40,
    0,   40,   45,   59,   45,   40,  123,  123,    0,   40,
   45,   40,   44,  123,   45,  120,   41,   41,   45,   43,
   45,   45,   44,    0,   41,  269,   42,   40,   45,   61,
  123,    0,   41,  277,  123,   59,   45,   59,   34,   92,
   44,    2,  123,  262,  123,   44,    0,   59,  101,   10,
  123,   44,   45,  123,    0,   40,   40,   61,   41,   42,
   59,   40,   46,  277,   47,  256,   59,   46,   64,  274,
  275,  277,  263,  178,   40,  266,  267,  268,   42,  123,
   46,  272,  187,   47,  263,   41,  277,  266,   44,  268,
   41,   41,   42,   43,  256,   45,  269,   47,  277,  123,
   59,  263,   41,   42,  266,  267,  268,  125,   47,  277,
  272,  216,   41,  129,   43,  277,   45,   41,   42,   43,
  277,   45,  272,   47,   41,  125,   43,  261,   45,  274,
   45,   40,   41,  125,  125,   59,   60,   46,   62,  256,
   59,   41,   59,   60,   44,   62,  256,   41,  125,   43,
   45,   45,  125,   41,   42,   43,  125,   45,   41,   47,
   43,  277,   45,  256,   41,   59,   60,  256,   62,   59,
   41,  125,   43,   59,   45,  256,   41,  256,   43,  125,
   45,   42,   43,  256,   45,  123,   47,   59,   42,   43,
  277,   45,   41,   47,  277,   44,  271,  272,  273,  123,
   42,   43,  277,   45,   59,   47,  123,   42,   43,  265,
   45,   59,   47,  270,   43,  256,   45,  256,   43,   41,
   45,  270,   44,  270,   41,   45,  269,   44,  125,  123,
   59,  274,  256,  274,  275,   59,  277,  261,  277,  274,
  275,  123,  277,  274,  275,  277,  277,  274,  277,  274,
  274,  275,   45,  277,   40,  277,  256,  274,  275,  276,
  277,  261,   45,  263,  256,  274,  266,  267,  268,  261,
   59,  263,  272,  277,  266,  267,  268,  277,  277,  256,
  272,  274,   59,  262,  261,  277,  263,  256,  125,  266,
  267,  268,  261,   41,  263,  272,  262,  266,  267,  268,
  277,   41,  256,  272,   44,   41,   41,  261,  277,  263,
  256,  261,  266,  267,  268,  261,   41,  263,  272,   44,
  266,  267,  268,  277,  274,  275,  272,  277,   41,   41,
  125,  277,  256,  257,  258,  259,  260,  261,   41,  256,
  257,  258,  259,  260,  261,  274,  275,   41,  277,   41,
  274,  275,   43,  277,   45,  270,  123,  274,  275,  274,
  277,   41,  256,  257,  258,  259,  260,  261,   41,   60,
   59,   62,   43,  261,   45,  270,   43,    0,   45,  274,
  274,  275,   43,  277,   45,    0,  274,  275,   59,  277,
  123,  274,  275,   60,  277,   62,  125,  261,  261,   60,
  261,   62,   41,  274,  275,   44,  277,  261,  125,  274,
  275,  125,  277,  274,  275,    8,  277,   89,   80,  261,
  274,  275,  206,  277,  211,  149,  261,  256,   11,   34,
  211,   64,  274,  275,    5,  277,  261,   63,  229,  274,
  275,   85,  277,   26,  155,  274,  275,   78,  277,  274,
  275,   -1,  277,   -1,  274,  275,  123,  277,  120,   64,
   -1,   32,  123,  256,   -1,   -1,   -1,   50,    1,    2,
   -1,  133,   43,  256,   -1,   -1,   47,   10,   11,  256,
   -1,  274,  275,   88,  277,   56,   -1,  264,  265,  256,
   -1,  274,  275,   26,  277,  100,  263,  102,   -1,  266,
  125,  268,   -1,   -1,   75,  272,  168,   -1,   -1,  114,
  277,  274,  275,   -1,  277,  125,  178,   50,   -1,   -1,
  125,   -1,  127,   -1,   -1,  187,   -1,  256,   -1,   -1,
  263,   -1,   -1,  266,  263,  268,  125,  266,   -1,  268,
   -1,  203,   -1,  272,  277,   -1,  263,   80,  277,  266,
   -1,  268,  123,   -1,  216,  217,  125,  125,   -1,   -1,
  277,   -1,   -1,   55,   -1,  170,  257,  258,  259,  260,
   -1,   -1,  234,  125,  125,   -1,   -1,   -1,   -1,   -1,
  125,  125,   -1,  274,  275,  256,  277,  120,   -1,  256,
  257,  258,  259,  260,   -1,  256,  257,  258,  259,  260,
  133,  184,   -1,  274,  275,   -1,  277,  274,  275,   -1,
  277,   -1,   -1,  274,  275,   -1,  277,   -1,   -1,  111,
   -1,   -1,   -1,  206,  116,  117,  118,   -1,  211,   -1,
   -1,  256,   -1,   -1,   -1,  168,   -1,   -1,  263,  244,
   -1,  266,   -1,  268,   -1,  178,  256,  272,   -1,   -1,
   -1,  184,  277,  263,  187,   -1,  266,  228,  268,   -1,
   -1,   -1,  272,   -1,   -1,   -1,  158,  277,   -1,   -1,
  203,   -1,  164,  206,  263,   -1,   -1,  266,  211,  268,
   -1,   -1,   -1,  216,  217,   -1,   -1,   -1,  277,   -1,
   -1,   -1,   -1,   -1,  263,  263,  229,  266,  266,  268,
  268,  234,  194,  195,  196,  197,  198,   -1,  277,  277,
   -1,  263,  263,   -1,  266,  266,  268,  268,  263,  263,
   -1,  266,  266,  268,  268,  277,  277,   -1,   -1,  111,
  222,  256,  277,  277,  116,  117,  118,  229,  263,   -1,
   -1,  266,   -1,  268,   -1,   -1,   -1,  272,   -1,   -1,
   -1,   -1,  277,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,  158,   -1,   -1,   -1,
   -1,   -1,  164,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,  194,  195,  196,  197,  198,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
  222,   -1,   -1,   -1,   -1,   -1,   -1,  229,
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
"sent : error ';'",
"decl_sent : var_decl",
"decl_sent : func_decl",
"var_decl : INT_TYPE l_var ';'",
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
"assign_stmt : ID WA_ASSIGN expr error ';'",
"assign_stmt : prefix_var WA_ASSIGN expr error ';'",
"m_assign_stmt : l_var '=' l_const ';'",
"m_assign_stmt : l_var '=' l_const",
"if_stmt : IF cond cpo_if",
"cpo_if : cpo_then ENDIF ';'",
"cpo_if : cpo_then ELSE cpo_else ENDIF ';'",
"cpo_if : cpo_then ';'",
"cpo_if : cpo_then ELSE cpo_else ';'",
"cpo_if : cpo_then ELSE cpo_else ENDIF",
"cpo_if : cpo_then ENDIF",
"cpo_if : cpo_then error '}'",
"cpo_then : '{' l_exec_sent '}'",
"cpo_then : '{' '}'",
"cpo_then : error '}'",
"cpo_else : '{' l_exec_sent '}'",
"cpo_else : '{' '}'",
"cpo_else : error '}'",
"cond : '(' expr comparator expr ')'",
"cond : '(' expr comparator expr",
"cond : expr comparator expr ')'",
"cond : expr comparator expr",
"cond : '(' expr term_simple ')'",
"cond : '(' expr term_simple",
"cond : expr term_simple ')'",
"cond : expr term_simple",
"cond : error '{'",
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
"lamb_func_call : ID '(' neg_fl_const ')'",
"lamb_func_call : ID '(' FL_CONST ')'",
"lambda_stmt : lamb_func_call ';'",
"lambda_stmt : lamb_func_call",
"print_stmt : PRINT '(' expr ')' ';'",
"print_stmt : PRINT '(' M_STRING ')' ';'",
"print_stmt : PRINT '(' expr ')'",
"print_stmt : PRINT '(' M_STRING ')'",
"print_stmt : PRINT '(' ')' ';'",
"for_stmt : inicio_for cond_for cpo_for",
"inicio_for : FOR",
"cond_for : '(' ID FROM int_const TO int_const ')'",
"cond_for : ID FROM int_const TO int_const",
"cond_for : ID FROM int_const TO int_const ')'",
"cond_for : '(' ID FROM int_const TO int_const",
"cond_for : '(' FROM int_const TO int_const ')'",
"cond_for : '(' ID int_const TO int_const ')'",
"cond_for : '(' ID FROM int_const int_const ')'",
"cond_for : '(' ID FROM TO int_const ')'",
"cond_for : '(' ID FROM int_const TO ')'",
"cond_for : '(' ID FROM TO ')'",
"cond_for : error '{'",
"cpo_for : '{' l_exec_sent '}'",
"cpo_for : '{' '}'",
"cpo_for : error '}'",
"prefix_var : ID '.' ID",
"int_const : INT_CONST",
"int_const : neg_i_const",
"neg_fl_const : '-' FL_CONST",
"neg_i_const : '-' INT_CONST",
"factor : neg_fl_const",
"factor : neg_i_const",
"factor : factor_simple",
"operador_term : '*'",
"operador_term : '/'",
"operador_expr : '+'",
"operador_expr : '-'",
"term : term operador_term factor",
"term : term operador_term error",
"term : factor",
"expr : expr operador_expr term",
"expr : expr term_simple",
"expr : expr operador_expr error",
"expr : term",
"term_simple : term_simple operador_term factor_simple",
"term_simple : factor_simple",
"factor_simple : INT_CONST",
"factor_simple : FL_CONST",
"factor_simple : ID",
"factor_simple : prefix_var",
"factor_simple : n_func_call",
};

//#line 261 "grammar4.y"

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
//#line 751 "Parser.java"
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
//#line 11 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": inicio de programa");}
break;
case 2:
//#line 12 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": Error: falta de identificador de programa");}
break;
case 3:
//#line 13 "grammar4.y"
{System.out.println("Linea " + (((Token)val_peek(2).obj).getNumberLine()+1) + ": Error: falta de llave de inicio de programa");}
break;
case 4:
//#line 14 "grammar4.y"
{System.out.println("Linea " + (((Token)val_peek(0).obj).getNumberLine()+1) + ": Error: falta de llave de cierre de programa");}
break;
case 5:
//#line 15 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de ambos delimitadores de programa");}
break;
case 10:
//#line 24 "grammar4.y"
{System.out.println("Error en la sintaxis de la sentencia. Sincronizo con token ';' en linea: " + ((Token)val_peek(0).obj).getNumberLine());}
break;
case 13:
//#line 31 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": declaracion de variable/s");}
break;
case 14:
//#line 34 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(7).obj).getNumberLine() + ": declaracion de funcion");}
break;
case 15:
//#line 35 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(6).obj).getNumberLine() + ": Error: falta de identificador de funcion");}
break;
case 21:
//#line 45 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de tipo de parametro formal");}
break;
case 23:
//#line 49 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal");}
break;
case 26:
//#line 56 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal lambda");}
break;
case 33:
//#line 71 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia return");}
break;
case 34:
//#line 72 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia return");}
break;
case 43:
//#line 87 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine()  + ": sentencia de asignacion");}
break;
case 44:
//#line 88 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine()  + ": sentencia de asignacion");}
break;
case 45:
//#line 89 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
break;
case 46:
//#line 90 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
break;
case 47:
//#line 93 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": sentencia de asignacion multiple");}
break;
case 48:
//#line 94 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine()  + ": Error: falta de ';' en sentencia multiple_assign");}
break;
case 49:
//#line 97 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": sentencia de IF");}
break;
case 52:
//#line 102 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF sin rama ELSE");}
break;
case 53:
//#line 103 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF con rama ELSE");}
break;
case 54:
//#line 104 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF con rama ELSE");}
break;
case 55:
//#line 105 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF sin rama ELSE");}
break;
case 56:
//#line 106 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en uno o ambos cuerpos de IF");}
break;
case 58:
//#line 110 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de cuerpo en rama de IF");}
break;
case 59:
//#line 111 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en cuerpo THEN de IF");}
break;
case 61:
//#line 115 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de cuerpo en rama de IF");}
break;
case 62:
//#line 116 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en cuerpo ELSE de IF");}
break;
case 64:
//#line 120 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de inicio en condicion de IF");}
break;
case 65:
//#line 121 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de cierre en condicion de IF");}
break;
case 66:
//#line 122 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ambos parentesis en condicion de IF");}
break;
case 67:
//#line 123 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en condicion de if");}
break;
case 68:
//#line 124 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de inicio y de operador en condicion de if");}
break;
case 69:
//#line 125 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de cierre y de operador en condicion de if");}
break;
case 70:
//#line 126 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ambos parentesis y de operador en condicion de if");}
break;
case 71:
//#line 127 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en la condición de IF");}
break;
case 79:
//#line 139 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre variables en declaracion de variables");}
break;
case 82:
//#line 144 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre constantes en declaracion de constantes");}
break;
case 84:
//#line 148 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion");}
break;
case 85:
//#line 149 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ';' en sentencia de llamado a funcion");}
break;
case 86:
//#line 152 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": llamado a funcion");}
break;
case 91:
//#line 161 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 92:
//#line 162 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 93:
//#line 165 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": definicion de funcion lambda");}
break;
case 94:
//#line 166 "grammar4.y"
{System.out.println("Linea " + (((Token)val_peek(0).obj).getNumberLine()+1) + ": Error: falta de llave de cierre en declaracion de lambda");}
break;
case 95:
//#line 167 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine() + ": Error: falta de llave de inicio en declaracion de lambda");}
break;
case 96:
//#line 168 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": Error: falta de ambas llaves de declaracion de lambda");}
break;
case 102:
//#line 178 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion lambda");}
break;
case 103:
//#line 179 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de llamado a funcion lambda");}
break;
case 104:
//#line 182 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 105:
//#line 183 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 106:
//#line 184 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 107:
//#line 185 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 108:
//#line 186 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de argumento en sentencia de PRINT");}
break;
case 109:
//#line 189 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": sentencia de FOR*");}
break;
case 112:
//#line 196 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de ambos parentesis en condicion de FOR");}
break;
case 113:
//#line 197 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de parentesis de inicio en condicion de FOR");}
break;
case 114:
//#line 198 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de parentesis de cierre en condicion de FOR");}
break;
case 115:
//#line 199 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de identificador de variable en condicion de FOR");}
break;
case 116:
//#line 200 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de FROM en condicion de FOR");}
break;
case 117:
//#line 201 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de TO en condicion de FOR");}
break;
case 118:
//#line 202 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de primera constante en condicion de FOR");}
break;
case 119:
//#line 203 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de segunda constante en condicion de FOR");}
break;
case 120:
//#line 204 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de ambas constantes en condicion de FOR");}
break;
case 121:
//#line 205 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en la condición de FOR");}
break;
case 123:
//#line 209 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de cuerpo de FOR");}
break;
case 124:
//#line 210 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: cuerpo de FOR");}
break;
case 126:
//#line 216 "grammar4.y"
{check_integer_const_bounds_positive( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 128:
//#line 220 "grammar4.y"
{check_float_const_bounds( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 129:
//#line 223 "grammar4.y"
{check_integer_const_bounds_negative( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 138:
//#line 240 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
case 141:
//#line 245 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en expresion");}
break;
case 142:
//#line 246 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
case 146:
//#line 254 "grammar4.y"
{check_integer_const_bounds_positive( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
//#line 1204 "Parser.java"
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
