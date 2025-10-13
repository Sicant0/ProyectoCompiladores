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
   25,   25,   20,   20,   20,   20,   21,   21,   19,   19,
   19,   19,   19,   19,   19,   19,   19,   19,   19,   19,
   19,   19,   19,   19,   28,   28,   29,   29,   29,   29,
   29,   29,    7,    7,    7,   27,   27,   27,   23,   23,
   32,   31,   31,   33,   33,   33,   33,   34,   34,   34,
   34,   35,   35,   35,   35,   17,   17,   24,   24,   24,
   24,   24,   22,   22,   22,   22,   22,   22,   22,   22,
   22,   22,   22,   26,   30,   30,   36,   36,   37,   37,
   37,   37,   37,   38,   38,   39,   39,   40,   40,   40,
   18,   18,   18,   18,
};
final static short yylen[] = {                            2,
    4,    3,    3,    3,    2,    2,    1,    1,    1,    1,
    1,    3,    3,    8,    7,    3,    1,    1,    1,    1,
    1,    2,    1,    2,    2,    1,    2,    1,    2,    1,
    1,    1,    5,    4,    1,    1,    1,    1,    1,    1,
    2,    1,    4,    4,    5,    5,    4,    3,   13,    9,
   12,   11,   12,   12,   12,   12,   12,    8,   11,    7,
    8,    8,    8,    8,    3,    3,    1,    1,    1,    1,
    1,    1,    3,    2,    1,    3,    2,    1,    5,    4,
    4,    3,    1,    3,    3,    2,    2,    6,    5,    5,
    4,    4,    4,    4,    4,    2,    1,    5,    5,    4,
    4,    4,   11,    9,   10,   10,   10,   10,   10,   10,
   10,   10,    9,    3,    1,    2,    1,    2,    1,    1,
    1,    1,    1,    1,    1,    1,    1,    3,    4,    1,
    3,    3,    4,    1,
};
final static short yydefred[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    7,    8,    9,   10,   11,    0,   35,   36,   37,   38,
   39,   40,    0,    0,  115,  117,    0,    0,    0,    0,
  122,    0,  119,  123,  120,  130,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    3,    6,   74,
    0,    0,    0,    2,    0,    0,  116,  118,    0,   67,
   68,   69,   70,   71,   72,  127,  126,    0,    0,    0,
    0,  124,  125,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,   21,    0,   17,   18,   19,   20,
   13,   12,    0,    0,    0,    0,   83,    0,  114,    1,
   73,    0,    0,   78,    0,    0,    0,    0,    0,    0,
    0,    0,   42,    0,    0,    0,  128,    0,  102,    0,
    0,    0,    0,    0,    0,    0,   25,   22,   24,    0,
    0,    0,   43,    0,    0,    0,    0,    0,   47,    0,
   77,    0,   44,   81,    0,    0,  133,    0,   41,    0,
  129,   99,  132,   98,    0,    0,    0,    0,    0,    0,
    0,   16,   45,    0,   84,   79,   82,   85,   76,   46,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   31,    0,    0,   28,
   30,   32,    0,    0,    0,    0,    0,    0,    0,    0,
    0,   60,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   15,   27,   29,   96,
    0,   90,    0,   61,    0,   64,    0,    0,   63,    0,
    0,   62,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,   14,    0,    0,    0,    0,    0,   88,    0,
    0,    0,    0,   50,    0,    0,  104,    0,    0,  113,
    0,    0,    0,    0,    0,    0,    0,   92,   93,   94,
   95,    0,    0,    0,    0,    0,    0,    0,  106,  108,
  111,  112,  105,  107,    0,  110,  109,   33,    0,   59,
    0,    0,    0,   52,    0,  103,   53,   56,   57,    0,
   55,   54,   49,
};
final static short yydgoto[] = {                          3,
   10,   11,  113,   13,   14,   15,   16,   86,  188,   87,
   88,   89,   90,  189,  190,  191,  192,   95,   17,   18,
   19,   20,   21,   22,  114,   23,  103,   32,   68,   33,
   96,   34,   97,   98,  193,   35,   36,   74,   69,   37,
};
final static short yysindex[] = {                       -81,
  222, -148,    0,  -38,  -16,  -24,  -23,   42, -148,  255,
    0,    0,    0,    0,    0,  -14,    0,    0,    0,    0,
    0,    0, -231,  256,    0,    0,   37,   63, -158,  154,
    0,  -20,    0,    0,    0,    0,   44,   52, -221, -209,
   23, -201,  -25,   63,  -34, -192,  292,    0,    0,    0,
 -172,   -7,   63,    0,  -34,  -13,    0,    0,   66,    0,
    0,    0,    0,    0,    0,    0,    0,   63,   59, -176,
  -12,    0,    0,   67,   68,   64,   -6,   -7,   -7,   29,
 -201, -145, -141, -126,    0,   20,    0,    0,    0,    0,
    0,    0,   22, -126,  114,   81,    0, -113,    0,    0,
    0, -119,  -41,    0,  142,  112, -176,   75,    0,   76,
  124,   44,    0,  322, -176,  135,    0,  108,    0,  151,
  130,  -70,  -68,   61,  -66,  122,    0,    0,    0,   83,
 -201,  -27,    0,  180,  -43,  183,  -34,  -31,    0,   -7,
    0,   10,    0,    0,  330,  334,    0, -166,    0,  342,
    0,    0,    0,    0,   -7,   -7,   -5,   69,   -7,  125,
 -188,    0,    0,  232,    0,    0,    0,    0,    0,    0,
 -137, -123,  346,  133,  236,  -53,    3,  266,  201,  268,
    9,  306,  315, -188,  325,   56,    0,  242, -188,    0,
    0,    0,  310, -176,  352,  248,  317,  254,  319,  -47,
 -176,    0,  261,  320, -176,  263,  267, -176,  271,  273,
    8,  276,  278,  264,   63,  -30,    0,    0,    0,    0,
  358,    0, -176,    0,  359,    0,  279,  332,    0,  371,
 -176,    0,  377, -176, -176,  378, -176, -176, -176,  280,
 -176, -176,    0,   14,   54,  365,  366,  367,    0,  390,
  150,  405,  406,    0,  163,  413,    0,  423,  431,    0,
  438,  446,  450,  462,  466,  470,  372,    0,    0,    0,
    0,  165,  376,  171,  172,  488,  379,  175,    0,    0,
    0,    0,    0,    0,  492,    0,    0,    0,  383,    0,
  385,  389,  -37,    0,  402,    0,    0,    0,    0,  404,
    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,   12,    0,  460,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   92,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  102,    0,    0,    0,
  -18,    0,    0,    0,    0,    0,  464,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  169,  178,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    5,    0,    0,    0,    0,    0,  323,   17,
    0,  164,    0,    0,    0,    0,    0,   13,    0,    0,
   25,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  186,   33,    0,  313,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,   12,    0,    0,    0,    0,
    0,    0,  398,    0,  204,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  205,    0,    0,    0,    0,    0,    0,   45,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  126,  132,  139,  148,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  343,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,   53,
    0,    0,    0,
};
final static short yygindex[] = {                         0,
   18,   19,   -1,    0,    0,    0,  463,  391,  289,  347,
  -32,    0,    0,    0,  285,  290,    0,  401,    0,    0,
    0,    0,    0,    0,  312,  388,    0,  452,    0,  294,
  426,    0,  345,    0,    0,  270,  415,    0,    0,  418,
};
final static int YYTABLESIZE=769;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         12,
   12,   28,  140,  102,   48,   94,   29,   12,   12,   94,
   29,  229,  101,  153,   29,   40,   42,  139,   51,   24,
   71,  301,   12,   38,  100,   75,   47,  108,   49,   51,
   53,  163,   80,   92,  121,  179,   67,  102,   66,  102,
   75,    2,   49,  206,   58,   12,   52,   78,  240,  210,
  153,  129,   51,  102,  267,   75,   67,   65,   66,   79,
  130,  134,   81,  131,   67,   49,   66,   80,  170,   82,
   83,   84,   75,  102,    4,   85,   55,    5,  185,    6,
  133,   45,   46,    7,   99,   72,    4,   46,  186,    5,
   73,    6,   76,   55,  268,  216,   29,  174,  175,   46,
    8,   46,   70,   29,  101,  102,  109,   29,  118,  107,
  115,   29,  149,  102,    4,   57,   58,    5,   67,    6,
   66,  136,  119,    7,  137,  205,  196,  197,    8,   48,
  239,  127,  121,  121,  121,  128,  121,  101,  121,   65,
  198,  199,  134,  149,  134,   83,  134,  138,  149,  100,
  121,  121,  144,  121,   57,  137,   67,   80,   66,   12,
  134,  134,  160,  134,  147,  131,  152,  121,  121,   58,
  121,  149,  121,  122,  122,  151,  122,   51,  122,  187,
  119,  119,   12,  119,   67,  119,   66,   12,  154,  120,
  120,  153,  120,  149,  120,    1,   67,  146,   66,  155,
  143,  156,  187,  159,  131,  161,  131,  187,  131,   26,
  203,  204,   26,   65,  121,   64,  227,  228,   23,  149,
  164,   23,  131,  131,  134,  131,   86,  300,  149,   86,
   91,  149,   25,  165,  149,   25,   26,   75,   27,   25,
   26,  166,   27,   25,   26,  168,  245,  184,  149,  120,
  149,   50,   39,   41,  149,  201,  149,  149,   75,  149,
  149,  149,   50,  149,  149,   48,   25,   48,   25,  120,
   48,   48,   48,  101,  149,  101,   48,  132,  101,  101,
  101,   48,   25,  149,  101,  100,  131,  100,   75,  101,
  100,  100,  100,   80,  202,   80,  100,  124,   80,   80,
   80,  100,   25,   44,   80,   58,  207,   58,  209,   80,
   58,   58,   58,   51,  111,   51,   58,   44,   51,   51,
   51,   58,  116,  208,   51,   25,   26,   75,   27,   51,
  157,  120,   25,   26,   25,   27,   25,   26,  181,   27,
   25,   26,   25,   27,    9,  104,  212,  121,  121,  121,
  121,  121,  121,   87,  194,  213,   87,  134,  134,  134,
  134,  134,  134,   66,  215,  132,  217,  132,  220,  120,
  223,  122,  123,  125,  135,  224,  225,  226,  232,   48,
   54,  121,  132,  231,  132,  234,  121,  122,  243,  235,
  254,   31,  122,  237,  119,  238,  141,  142,  241,  119,
  242,  253,  264,  120,   30,  269,  270,  271,  120,   59,
   60,   61,   62,   63,  273,   31,  100,  158,  145,  131,
  131,  131,  131,  131,  131,   31,  150,  277,   30,  289,
  288,   31,   31,  169,  290,  291,  292,  294,   77,  295,
   31,  297,   31,  298,   93,   66,  148,  299,  177,  178,
  180,  182,  183,  105,  171,   31,   31,  173,  172,    5,
  302,   31,  303,    4,   91,   89,  176,   34,  110,   43,
  200,  126,  214,  218,  211,  195,  222,  162,  219,   56,
  106,  167,  249,  251,    4,  248,  112,    5,  117,    6,
    0,    0,    0,    7,    4,  255,    0,    5,    8,    6,
    0,  257,  260,    0,    0,  221,    0,    0,    8,  247,
    0,    0,  230,    0,  272,    0,  233,    4,    4,  236,
    5,    5,    6,    6,   31,    0,    7,    7,    0,  274,
  275,    8,    8,    0,  250,    0,  252,  278,    0,    0,
    0,    0,  256,    0,    0,  258,  259,  279,  261,  262,
  263,    0,  265,  266,    4,  280,    0,    5,    0,    6,
    0,    0,  281,    7,  276,    0,    0,    0,    8,    0,
  282,    0,    0,    0,  283,  285,    0,    0,  132,  132,
  132,  132,  132,    0,    4,    0,  284,    5,    0,    6,
  286,    0,    4,    0,  287,    5,    4,    6,    8,    5,
    0,    6,   31,  246,    4,    0,    8,    5,    4,    6,
    8,    5,  293,    6,    4,  244,  296,    5,    8,    6,
    4,    4,    8,    5,    5,    6,    6,    0,    8,    0,
    0,    0,    0,    4,    8,    8,    5,    0,    6,    4,
    4,    0,    5,    5,    6,    6,    0,    8,    0,    0,
    0,    0,    4,    8,    8,    5,    0,    6,    0,    0,
   97,    0,    0,   97,   97,   97,    8,    4,    4,   97,
    5,    5,    6,    6,   97,    4,    0,    0,    5,    0,
    6,    8,    8,    0,    0,    4,    0,    0,    5,    8,
    6,    0,    0,    4,    0,    0,    5,    0,    6,    8,
    4,    0,    0,    5,    0,    6,    0,    8,    4,    0,
    0,    5,    4,    6,    8,    5,    0,    6,    0,    0,
    0,    0,    8,    0,    4,    0,    8,    5,    4,    6,
    0,    5,    4,    6,    0,    5,    0,    6,    8,    0,
    0,    0,    8,    0,    0,    0,    8,    0,    0,    0,
    4,    0,    0,    5,    4,    6,    0,    5,    0,    6,
    0,    0,    0,    0,    8,    0,    0,    0,    8,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                          1,
    2,   40,   44,   45,    0,   40,   45,    9,   10,   40,
   45,   59,    0,   41,   45,   40,   40,   59,   44,    2,
   41,   59,   24,   40,    0,   44,    9,   41,   10,   44,
  262,   59,    0,   59,   41,   41,   43,   45,   45,   45,
   59,  123,   24,   41,    0,   47,   61,  269,   41,   41,
   41,   84,    0,   45,   41,   44,   43,   41,   45,  269,
   41,   94,   40,   44,   43,   47,   45,  277,   59,  271,
  272,  273,   61,   45,  263,  277,   40,  266,  267,  268,
   59,   40,   46,  272,  277,   42,  263,   46,  277,  266,
   47,  268,   41,   40,   41,   40,   45,  264,  265,   46,
  277,   46,  123,   45,  277,   45,   41,   45,   41,  123,
  123,   45,  114,   45,  263,  274,  275,  266,   43,  268,
   45,   41,   59,  272,   44,  123,  264,  265,  277,  125,
  123,  277,   41,   42,   43,  277,   45,  125,   47,  123,
  264,  265,   41,  145,   43,  272,   45,  261,  150,  125,
   59,   60,   41,   62,  274,   44,   43,  125,   45,  161,
   59,   60,   41,   62,   41,   44,   59,   42,   43,  125,
   45,  173,   47,   42,   43,   41,   45,  125,   47,  161,
   42,   43,  184,   45,   43,   47,   45,  189,   59,   42,
   43,   41,   45,  195,   47,  277,   43,  123,   45,  270,
   59,  270,  184,  270,   41,  123,   43,  189,   45,   41,
  264,  265,   44,   60,  123,   62,  264,  265,   41,  221,
   41,   44,   59,   60,  123,   62,   41,  265,  230,   44,
  256,  233,  274,  277,  236,  274,  275,  256,  277,  274,
  275,   59,  277,  274,  275,  277,  277,  123,  250,  256,
  252,  277,  277,  277,  256,  123,  258,  259,  277,  261,
  262,  263,  277,  265,  266,  261,  274,  263,  274,  256,
  266,  267,  268,  261,  276,  263,  272,  256,  266,  267,
  268,  277,  274,  285,  272,  261,  123,  263,  277,  277,
  266,  267,  268,  261,   59,  263,  272,  269,  266,  267,
  268,  277,  274,  262,  272,  261,   41,  263,   41,  277,
  266,  267,  268,  261,  256,  263,  272,  262,  266,  267,
  268,  277,  256,  123,  272,  274,  275,  276,  277,  277,
  270,  256,  274,  275,  274,  277,  274,  275,  270,  277,
  274,  275,  274,  277,  123,   52,   41,  256,  257,  258,
  259,  260,  261,   41,  123,   41,   44,  256,  257,  258,
  259,  260,  261,   41,   40,   43,  125,   45,   59,  256,
  123,   78,   79,   80,  261,   59,  123,   59,   59,  125,
  125,  256,   60,  123,   62,  123,  261,  256,  125,  123,
   59,    4,  261,  123,  256,  123,  103,  256,  123,  261,
  123,  123,  123,  256,    4,   41,   41,   41,  261,  256,
  257,  258,  259,  260,  265,   28,  125,  124,  107,  256,
  257,  258,  259,  260,  261,   38,  115,  265,   28,  265,
   59,   44,   45,  140,   59,  265,  265,   59,   38,  265,
   53,   59,   55,   59,   44,  123,  125,   59,  155,  156,
  157,  158,  159,   53,  125,   68,   69,  146,  125,    0,
   59,   74,   59,    0,  261,  261,  125,  125,   68,    7,
  125,   81,  184,  189,  181,  164,  125,  131,  189,   28,
   55,  137,  125,  125,  263,  216,   69,  266,   74,  268,
   -1,   -1,   -1,  272,  263,  125,   -1,  266,  277,  268,
   -1,  125,  125,   -1,   -1,  194,   -1,   -1,  277,  216,
   -1,   -1,  201,   -1,  125,   -1,  205,  263,  263,  208,
  266,  266,  268,  268,  137,   -1,  272,  272,   -1,  125,
  125,  277,  277,   -1,  223,   -1,  225,  125,   -1,   -1,
   -1,   -1,  231,   -1,   -1,  234,  235,  125,  237,  238,
  239,   -1,  241,  242,  263,  125,   -1,  266,   -1,  268,
   -1,   -1,  125,  272,  253,   -1,   -1,   -1,  277,   -1,
  125,   -1,   -1,   -1,  125,  264,   -1,   -1,  256,  257,
  258,  259,  260,   -1,  263,   -1,  125,  266,   -1,  268,
  125,   -1,  263,   -1,  125,  266,  263,  268,  277,  266,
   -1,  268,  215,  216,  263,   -1,  277,  266,  263,  268,
  277,  266,  125,  268,  263,  215,  125,  266,  277,  268,
  263,  263,  277,  266,  266,  268,  268,   -1,  277,   -1,
   -1,   -1,   -1,  263,  277,  277,  266,   -1,  268,  263,
  263,   -1,  266,  266,  268,  268,   -1,  277,   -1,   -1,
   -1,   -1,  263,  277,  277,  266,   -1,  268,   -1,   -1,
  263,   -1,   -1,  266,  267,  268,  277,  263,  263,  272,
  266,  266,  268,  268,  277,  263,   -1,   -1,  266,   -1,
  268,  277,  277,   -1,   -1,  263,   -1,   -1,  266,  277,
  268,   -1,   -1,  263,   -1,   -1,  266,   -1,  268,  277,
  263,   -1,   -1,  266,   -1,  268,   -1,  277,  263,   -1,
   -1,  266,  263,  268,  277,  266,   -1,  268,   -1,   -1,
   -1,   -1,  277,   -1,  263,   -1,  277,  266,  263,  268,
   -1,  266,  263,  268,   -1,  266,   -1,  268,  277,   -1,
   -1,   -1,  277,   -1,   -1,   -1,  277,   -1,   -1,   -1,
  263,   -1,   -1,  266,  263,  268,   -1,  266,   -1,  268,
   -1,   -1,   -1,   -1,  277,   -1,   -1,   -1,  277,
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
"assign_stmt : ID WA_ASSIGN expr error ';'",
"assign_stmt : prefix_var WA_ASSIGN expr error ';'",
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
"term : term operador_term error ')'",
"term : factor",
"expr : expr operador_expr term",
"expr : expr error ')'",
"expr : expr operador_expr error ')'",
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
//#line 89 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia assign");}
break;
case 46:
//#line 90 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia assign");}
break;
case 47:
//#line 93 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de asignacion multiple");}
break;
case 48:
//#line 94 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia multiple_assign");}
break;
case 49:
//#line 97 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(12).obj).getNumberLine() + ": sentencia IF con rama ELSE");}
break;
case 50:
//#line 98 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": sentencia IF sin rama ELSE");}
break;
case 51:
//#line 99 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF con rama ELSE");}
break;
case 52:
//#line 100 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(10).obj).getNumberLine() + ": Error: falta de ambos parentesis en condicion de IF con rama ELSE");}
break;
case 53:
//#line 101 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(11).obj).getNumberLine() + ": Error: falta de parentesis de cierre en condicion de IF con rama ELSE");}
break;
case 54:
//#line 102 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(11).obj).getNumberLine() + ": Error: falta de parentesis de inicio en condicion de IF con rama ELSE");}
break;
case 55:
//#line 103 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF con rama ELSE");}
break;
case 56:
//#line 104 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(7).obj).getNumberLine()+1) + ": Error: falta de cuerpo en primera rama de IF");}
break;
case 57:
//#line 105 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(3).obj).getNumberLine()+1) + ": Error: falta de cuerpo en segunda rama de IF");}
break;
case 58:
//#line 106 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF sin rama ELSE");}
break;
case 59:
//#line 107 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(10).obj).getNumberLine() + ": Error: falta de cuerpo en ambas ramas de IF");}
break;
case 60:
//#line 108 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(6).obj).getNumberLine() + ": Error: falta de ambos parentesis en condicion de IF sin rama ELSE");}
break;
case 61:
//#line 109 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(7).obj).getNumberLine() + ": Error: falta de parentesis de cierre en condicion de IF sin rama ELSE");}
break;
case 62:
//#line 110 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(7).obj).getNumberLine() + ": Error: falta de parentesis de inicio en condicion de IF sin rama ELSE");}
break;
case 63:
//#line 111 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF sin rama ELSE");}
break;
case 64:
//#line 112 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(3).obj).getNumberLine()+1) + ": Error: falta de cuerpo en IF");}
break;
case 66:
//#line 116 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": Error: falta de comparador entre expresiones en condicion de if");}
break;
case 74:
//#line 128 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre variables en declacion de variables");}
break;
case 77:
//#line 133 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre constantes en declaracion de constantes");}
break;
case 79:
//#line 137 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion");}
break;
case 80:
//#line 138 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ';' en sentencia de llamado a funcion");}
break;
case 81:
//#line 141 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": llamado a funcion");}
break;
case 86:
//#line 150 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 87:
//#line 151 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 88:
//#line 154 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": definicion de funcion lambda");}
break;
case 89:
//#line 155 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(0).obj).getNumberLine()+1) + ": Error: falta de llave de cierre en declaracion de lambda");}
break;
case 90:
//#line 156 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine() + ": Error: falta de llave de inicio en declaracion de lambda");}
break;
case 91:
//#line 157 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": Error: falta de ambas llaves de declaracion de lambda");}
break;
case 96:
//#line 166 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion lambda");}
break;
case 97:
//#line 167 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de llamado a funcion lambda");}
break;
case 98:
//#line 170 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 99:
//#line 171 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 100:
//#line 172 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 101:
//#line 173 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 102:
//#line 174 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de argumento en sentencia de PRINT");}
break;
case 103:
//#line 177 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(10).obj).getNumberLine() + ": sentencia de FOR");}
break;
case 104:
//#line 178 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": falta de ambos parentesis en condicion de FOR");}
break;
case 105:
//#line 179 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta parentesis de cierre en condicion de FOR");}
break;
case 106:
//#line 180 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta parentesis de inicio en condicion de FOR");}
break;
case 107:
//#line 181 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(1).obj).getNumberLine()+1) + ": falta cuerpo de FOR");}
break;
case 108:
//#line 182 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de identificador de variable de condicion de FOR");}
break;
case 109:
//#line 183 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de FROM en FOR");}
break;
case 110:
//#line 184 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de TO en FOR");}
break;
case 111:
//#line 185 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de primera constante en condicion de FOR");}
break;
case 112:
//#line 186 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de segunda constante en condicion de FOR");}
break;
case 113:
//#line 187 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": falta de ambas constantes en condicion de FOR");}
break;
case 116:
//#line 194 "grammar.y"
{check_integer_const_bounds( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 118:
//#line 198 "grammar.y"
{check_float_const_bounds( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 129:
//#line 217 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
case 132:
//#line 222 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en expresion");}
break;
case 133:
//#line 223 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
//#line 1139 "Parser.java"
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
