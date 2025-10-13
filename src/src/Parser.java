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
    import lexer.symboltable.*;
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
   16,   16,   15,   15,    3,    3,    3,    3,    3,    3,
   25,   25,   20,   20,   21,   21,   19,   19,   19,   19,
   19,   19,   19,   19,   19,   19,   19,   19,   19,   19,
   19,   19,   28,   29,   29,   29,   29,   29,   29,    7,
    7,    7,   27,   27,   27,   23,   23,   32,   31,   31,
   33,   33,   33,   33,   34,   34,   34,   34,   35,   35,
   35,   35,   17,   17,   24,   24,   24,   24,   24,   22,
   22,   22,   22,   22,   22,   22,   22,   22,   22,   22,
   26,   30,   30,   36,   36,   37,   37,   37,   37,   37,
   38,   38,   39,   39,   40,   40,   40,   18,   18,   18,
};
final static short yylen[] = {                            2,
    4,    3,    3,    3,    2,    2,    1,    1,    1,    1,
    1,    3,    3,    8,    7,    3,    1,    1,    1,    1,
    1,    2,    1,    2,    2,    1,    2,    1,    2,    1,
    1,    1,    5,    4,    1,    1,    1,    1,    1,    1,
    2,    1,    4,    4,    4,    3,   13,    9,   12,   11,
   12,   12,   12,   12,   12,    8,   11,    7,    8,    8,
    8,    8,    3,    1,    1,    1,    1,    1,    1,    3,
    2,    1,    3,    2,    1,    5,    4,    4,    3,    1,
    3,    3,    2,    2,    6,    5,    5,    4,    4,    4,
    4,    4,    2,    1,    5,    5,    4,    4,    4,   11,
    9,   10,   10,   10,   10,   10,   10,   10,   10,    9,
    3,    1,    2,    1,    2,    1,    1,    1,    1,    1,
    1,    1,    1,    1,    3,    4,    1,    3,    4,    1,
};
final static short yydefred[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    7,    8,    9,   10,   11,    0,   35,   36,   37,   38,
   39,   40,    0,    0,  112,  114,    0,    0,    0,    0,
  119,    0,  116,  120,  117,  127,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    3,    6,   71,
    0,    0,    0,    2,    0,    0,  113,  115,   64,   65,
   66,   67,   68,   69,  124,  123,    0,    0,    0,    0,
  121,  122,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,   21,    0,   17,   18,   19,   20,   13,
   12,    0,    0,    0,    0,   80,    0,  111,    1,   70,
    0,    0,   75,    0,    0,    0,    0,    0,    0,    0,
   42,    0,    0,    0,  125,    0,   99,    0,    0,    0,
    0,    0,    0,   25,   22,   24,    0,    0,   43,    0,
    0,    0,    0,    0,   45,    0,   74,   44,   78,    0,
    0,  129,    0,   41,    0,  126,   96,   95,    0,    0,
    0,    0,    0,    0,    0,   16,    0,   81,   76,   79,
   82,   73,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   31,    0,
    0,   28,   30,   32,    0,    0,    0,    0,    0,    0,
    0,    0,    0,   58,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   15,   27,
   29,   93,    0,   87,    0,   59,    0,   62,    0,    0,
   61,    0,    0,   60,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,   14,    0,    0,    0,    0,    0,
   85,    0,    0,    0,    0,   48,    0,    0,  101,    0,
    0,  110,    0,    0,    0,    0,    0,    0,    0,   89,
   90,   91,   92,    0,    0,    0,    0,    0,    0,    0,
  103,  105,  108,  109,  102,  104,    0,  107,  106,   33,
    0,   57,    0,    0,    0,   50,    0,  100,   51,   54,
   55,    0,   53,   52,   47,
};
final static short yydgoto[] = {                          3,
   10,   11,  111,   13,   14,   15,   16,   85,  180,   86,
   87,   88,   89,  181,  182,  183,  184,   94,   17,   18,
   19,   20,   21,   22,  112,   23,  102,   32,   67,   33,
   95,   34,   96,   97,  185,   35,   36,   73,   68,   37,
};
final static short yysindex[] = {                      -113,
  -80, -154,    0,  -38,    8,  -22,  -18,  -32, -154,  -65,
    0,    0,    0,    0,    0,  -44,    0,    0,    0,    0,
    0,    0, -234,  180,    0,    0,   13,   59, -236,  133,
    0,  -17,    0,    0,    0,    0,   77,   48, -199, -203,
   33, -174,  -14,   59,  -34, -198,  195,    0,    0,    0,
 -172,  -26,   59,    0,  -34,  -16,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   59,   55, -141,    7,
    0,    0,   63,   70,   80,  110,  -26,  -26,  -42, -174,
 -132, -130, -110,    0,  100,    0,    0,    0,    0,    0,
    0,   -1, -110,   39,  136,    0,  -94,    0,    0,    0,
 -105,   17,    0,   12,  173, -141,   76,   43,  131,   77,
    0,  227, -141,  148,    0,  151,    0,  160,  -46,  -24,
   57,    4,  174,    0,    0,    0,  111, -174,    0,  262,
   37,  269,  -34,   67,    0,  -26,    0,    0,    0,  228,
  240,    0, -170,    0,  244,    0,    0,    0,  -26,  -26,
   -8,   65,  -26,  219, -176,    0,  -72,    0,    0,    0,
    0,    0, -144, -136,  248,  238,  308,  -56,  -10,  333,
  249,  334,   11,  337,  341, -176,  336,   32,    0,  258,
 -176,    0,    0,    0,  325, -141,  252,  271,  326,  273,
  340,  -43, -141,    0,  279,  344, -141,  282,  288, -141,
  289,  291,   -7,  294,  295,  297,   59,  -25,    0,    0,
    0,    0,  275,    0, -141,    0,  276,    0,  301,  367,
    0,  303, -141,    0,  307, -141, -141,  311, -141, -141,
 -141,  306, -141, -141,    0,  159,  141,  392,  393,  396,
    0,  315,  170,  319,  331,    0,  176,  335,    0,  339,
  343,    0,  351,  358,  359,  374,  375,  394,  379,    0,
    0,    0,    0,  177,  380,  184,  186,  398,  386,  188,
    0,    0,    0,    0,    0,    0,  402,    0,    0,    0,
  388,    0,  395,  400,  -36,    0,  403,    0,    0,    0,
    0,  407,    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    2,    0,  455,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   90,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   97,    0,    0,    0,
  -12,    0,    0,    0,    0,    0,  469,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  182,  194,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    1,    0,    0,    0,    0,    0,   -6,    0,  300,
    0,    0,    0,    0,    0,    9,    0,   21,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  322,   29,    0,  327,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    2,    0,    0,
    0,    0,    0,    0,  153,    0,  209,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  210,    0,    0,    0,    0,    0,    0,   41,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   22,   38,  118,  128,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  348,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,   49,    0,    0,    0,
};
final static short yygindex[] = {                         0,
   66,   30,    3,    0,    0,    0,  467,  397,  309,  361,
  -57,    0,    0,    0,  305,  316,    0,  360,    0,    0,
    0,    0,    0,    0,  517,  342,    0,  459,    0,  329,
  433,    0,  365,    0,    0,  284,  428,    0,    0,  441,
};
final static int YYTABLESIZE=773;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         51,
   46,   28,  101,   12,   12,   93,   29,   45,   98,    2,
   29,   12,   12,   46,   93,  221,   52,   40,  101,   29,
   97,   42,  293,   70,  107,  126,   12,   53,   77,   51,
  198,   72,  171,  232,   63,  130,  101,   57,   58,   49,
   56,   66,    9,   65,   91,   72,   72,   38,   49,   12,
  186,  202,   55,   49,   66,  101,   65,  129,   46,   48,
  136,  101,   72,  118,  118,   78,  118,   24,  118,   77,
  138,  208,   80,   79,   47,  135,   49,   46,   98,  119,
  119,   66,  119,   65,  119,   66,    4,   65,   75,    5,
  177,    6,   29,  166,  167,    7,   81,   82,   83,   29,
  178,  101,   84,   29,  100,   69,  106,   29,    4,  101,
  116,    5,  197,    6,  144,  231,   63,    7,   71,  188,
  189,    4,    8,   72,    5,   46,    6,  190,  191,  113,
  118,  118,  118,   98,  118,    8,  118,  130,  117,  130,
  127,  130,  144,  128,  124,   97,  125,  144,  118,  118,
  118,  118,   66,   77,   65,  130,  130,   12,  130,  116,
  116,   82,  116,    1,  116,   56,  134,  144,   57,  117,
  117,  142,  117,   49,  117,   66,  132,   65,   12,  133,
   55,  260,    4,   12,  179,    5,   46,    6,  146,  144,
    4,    7,   64,    5,   63,    6,    8,    4,  141,  259,
    5,   66,    6,   65,    8,  179,    7,  195,  196,  147,
  179,    8,  118,  139,  154,  144,  133,  128,  148,  130,
  219,  220,   26,  149,  144,   26,  121,  144,  292,   44,
  144,   25,   50,  155,   23,   25,   26,   23,   27,   25,
   26,   90,   27,   72,  144,  150,  144,   25,   25,   26,
  144,  237,  144,  144,   39,  144,  144,  144,   41,  144,
  144,   46,   50,   46,   72,   25,   46,   46,   46,   98,
  144,   98,   46,  153,   98,   98,   98,   46,   72,  144,
   98,   97,  118,   97,   25,   98,   97,   97,   97,   77,
   25,   77,   97,   44,   77,   77,   77,   97,  119,  131,
   77,   56,  157,   56,   54,   77,   56,   56,   56,   49,
  109,   49,   56,  158,   49,   49,   49,   56,  114,   99,
   49,   25,   26,   74,   27,   49,  151,  159,   25,   26,
   25,   27,   25,   26,  173,   27,   25,   26,   25,   27,
  128,  176,  128,  161,  128,   31,  118,  118,  118,  118,
  118,  143,  163,  130,  130,  130,  130,  130,  128,  128,
  193,  128,   83,   30,  164,   83,  194,   84,  168,   31,
   84,  200,  192,  199,  201,  207,  214,  204,  116,   31,
  103,  205,  209,  212,  216,   31,   31,   30,  117,   59,
   60,   61,   62,  215,   31,  217,   31,   76,  218,  241,
  243,  223,  224,   92,  226,  119,  120,  122,   31,   31,
  227,  229,  104,  230,   31,   94,  233,  234,   94,   94,
   94,  235,  128,  245,   94,  246,  108,  247,  256,   94,
  137,  249,  261,  262,  265,  252,  263,  280,  282,  264,
  269,  281,    4,  266,  286,    5,  289,    6,  283,  152,
  284,    7,  287,  290,    5,  267,    8,    4,  291,  270,
    5,  294,    6,  271,  162,  295,    7,  272,    4,   88,
   86,    8,   34,   43,   31,  273,  123,  169,  170,  172,
  174,  175,  274,  275,  206,  210,   56,  105,  156,    4,
    4,  240,    5,    5,    6,    6,  211,  160,  276,  278,
  115,  203,    4,    8,    8,    5,    4,    6,  110,    5,
    4,    6,    0,    5,    4,    6,    8,    5,  279,    6,
    8,    0,  285,    0,    8,    0,  288,    0,    8,    0,
    0,    0,    0,    0,    0,    0,  239,    4,    4,    0,
    5,    5,    6,    6,    0,    0,    0,    0,   31,  238,
    0,    8,    8,    0,    0,    0,  128,  128,  128,  128,
  128,    0,    0,    0,    0,    4,  236,    0,    5,    4,
    6,    0,    5,    4,    6,    0,    5,    4,    6,    8,
    5,    4,    6,    8,    5,    0,    6,    8,    0,    0,
    0,    8,    0,    4,    0,    8,    5,    4,    6,    0,
    5,    4,    6,    0,    5,    4,    6,    8,    5,    0,
    6,    8,    0,    4,    0,    8,    5,    0,    6,    8,
    4,    4,  140,    5,    5,    6,    6,    8,    0,  145,
    0,    0,    0,    0,    8,    8,    4,    4,    0,    5,
    5,    6,    6,    0,    0,    0,    0,    0,    0,    0,
    8,    8,    0,    0,    0,    0,    4,  165,    0,    5,
    4,    6,    0,    5,    4,    6,    0,    5,    0,    6,
    8,    0,    0,  187,    8,    0,    0,    0,    8,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  213,    0,    0,    0,    0,    0,    0,  222,
    0,    0,    0,  225,    0,    0,  228,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  242,    0,  244,    0,    0,    0,    0,    0,  248,
    0,    0,  250,  251,    0,  253,  254,  255,    0,  257,
  258,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  268,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  277,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         44,
    0,   40,   45,    1,    2,   40,   45,   40,    0,  123,
   45,    9,   10,   46,   40,   59,   61,   40,   45,   45,
    0,   40,   59,   41,   41,   83,   24,  262,    0,   44,
   41,   44,   41,   41,   41,   93,   45,  274,  275,   10,
    0,   43,  123,   45,   59,   44,   59,   40,    0,   47,
  123,   41,   40,   24,   43,   45,   45,   59,   46,  125,
   44,   45,   61,   42,   43,  269,   45,    2,   47,  269,
   59,   40,   40,  277,    9,   59,   47,   46,  277,   42,
   43,   43,   45,   45,   47,   43,  263,   45,   41,  266,
  267,  268,   45,  264,  265,  272,  271,  272,  273,   45,
  277,   45,  277,   45,  277,  123,  123,   45,  263,   45,
   41,  266,  123,  268,  112,  123,  123,  272,   42,  264,
  265,  263,  277,   47,  266,  125,  268,  264,  265,  123,
   41,   42,   43,  125,   45,  277,   47,   41,   59,   43,
   41,   45,  140,   44,  277,  125,  277,  145,   59,   60,
   41,   62,   43,  125,   45,   59,   60,  155,   62,   42,
   43,  272,   45,  277,   47,  125,  261,  165,  274,   42,
   43,   41,   45,  125,   47,   43,   41,   45,  176,   44,
   40,   41,  263,  181,  155,  266,   46,  268,   41,  187,
  263,  272,   60,  266,   62,  268,  277,  263,  123,   41,
  266,   43,  268,   45,  277,  176,  272,  264,  265,   59,
  181,  277,  123,   41,   41,  213,   44,   44,   59,  123,
  264,  265,   41,  270,  222,   44,  269,  225,  265,  262,
  228,  274,  277,  123,   41,  274,  275,   44,  277,  274,
  275,  256,  277,  256,  242,  270,  244,  274,  274,  275,
  248,  277,  250,  251,  277,  253,  254,  255,  277,  257,
  258,  261,  277,  263,  277,  274,  266,  267,  268,  261,
  268,  263,  272,  270,  266,  267,  268,  277,  277,  277,
  272,  261,  261,  263,  274,  277,  266,  267,  268,  261,
  274,  263,  272,  262,  266,  267,  268,  277,  261,  261,
  272,  261,   41,  263,  125,  277,  266,  267,  268,  261,
  256,  263,  272,  277,  266,  267,  268,  277,  256,  125,
  272,  274,  275,  276,  277,  277,  270,   59,  274,  275,
  274,  277,  274,  275,  270,  277,  274,  275,  274,  277,
   41,  123,   43,  277,   45,    4,  257,  258,  259,  260,
  261,  125,  125,  257,  258,  259,  260,  261,   59,   60,
  123,   62,   41,    4,  125,   44,   59,   41,  125,   28,
   44,  123,  125,   41,   41,   40,  125,   41,  261,   38,
   52,   41,  125,   59,   59,   44,   45,   28,  261,  257,
  258,  259,  260,  123,   53,  123,   55,   38,   59,  125,
  125,  123,   59,   44,  123,   77,   78,   79,   67,   68,
  123,  123,   53,  123,   73,  263,  123,  123,  266,  267,
  268,  125,  123,  123,  272,   59,   67,  125,  123,  277,
  102,  125,   41,   41,  265,  125,   41,   59,   59,  125,
  265,  265,  263,  125,   59,  266,   59,  268,  265,  121,
  265,  272,  265,   59,    0,  125,  277,  263,   59,  125,
  266,   59,  268,  125,  136,   59,  272,  125,    0,  261,
  261,  277,  125,    7,  133,  125,   80,  149,  150,  151,
  152,  153,  125,  125,  176,  181,   28,   55,  128,  263,
  263,  208,  266,  266,  268,  268,  181,  133,  125,  125,
   73,  173,  263,  277,  277,  266,  263,  268,   68,  266,
  263,  268,   -1,  266,  263,  268,  277,  266,  125,  268,
  277,   -1,  125,   -1,  277,   -1,  125,   -1,  277,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,  208,  263,  263,   -1,
  266,  266,  268,  268,   -1,   -1,   -1,   -1,  207,  208,
   -1,  277,  277,   -1,   -1,   -1,  257,  258,  259,  260,
  261,   -1,   -1,   -1,   -1,  263,  207,   -1,  266,  263,
  268,   -1,  266,  263,  268,   -1,  266,  263,  268,  277,
  266,  263,  268,  277,  266,   -1,  268,  277,   -1,   -1,
   -1,  277,   -1,  263,   -1,  277,  266,  263,  268,   -1,
  266,  263,  268,   -1,  266,  263,  268,  277,  266,   -1,
  268,  277,   -1,  263,   -1,  277,  266,   -1,  268,  277,
  263,  263,  106,  266,  266,  268,  268,  277,   -1,  113,
   -1,   -1,   -1,   -1,  277,  277,  263,  263,   -1,  266,
  266,  268,  268,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
  277,  277,   -1,   -1,   -1,   -1,  263,  141,   -1,  266,
  263,  268,   -1,  266,  263,  268,   -1,  266,   -1,  268,
  277,   -1,   -1,  157,  277,   -1,   -1,   -1,  277,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,  186,   -1,   -1,   -1,   -1,   -1,   -1,  193,
   -1,   -1,   -1,  197,   -1,   -1,  200,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,  215,   -1,  217,   -1,   -1,   -1,   -1,   -1,  223,
   -1,   -1,  226,  227,   -1,  229,  230,  231,   -1,  233,
  234,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,  245,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,  256,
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
"expr : expr operador_expr error ')'",
"expr : term",
};

//#line 224 "grammar.y"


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
//#line 704 "Parser.java"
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
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": Error: falta de ';' en declaracion de variables");}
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
case 34:
//#line 73 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia return");}
break;
case 43:
//#line 88 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de asignacion");}
break;
case 44:
//#line 89 "grammar.y"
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
case 71:
//#line 126 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre variables en declacion de variables");}
break;
case 74:
//#line 131 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre constantes en declaracion de constantes");}
break;
case 76:
//#line 135 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion");}
break;
case 77:
//#line 136 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ';' en sentencia de llamado a funcion");}
break;
case 78:
//#line 139 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": llamado a funcion");}
break;
case 83:
//#line 148 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 84:
//#line 149 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 85:
//#line 152 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": definicion de funcion lambda");}
break;
case 86:
//#line 153 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(0).obj).getNumberLine()+1) + ": Error: falta de llave de cierre en declaracion de lambda");}
break;
case 87:
//#line 154 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine() + ": Error: falta de llave de inicio en declaracion de lambda");}
break;
case 88:
//#line 155 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": Error: falta de ambas llaves de declaracion de lambda");}
break;
case 93:
//#line 164 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion lambda");}
break;
case 94:
//#line 165 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de llamado a funcion lambda");}
break;
case 95:
//#line 168 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 96:
//#line 169 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 97:
//#line 170 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 98:
//#line 171 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 99:
//#line 172 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de argumento en sentencia de PRINT");}
break;
case 100:
//#line 175 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(10).obj).getNumberLine() + ": sentencia de FOR");}
break;
case 101:
//#line 176 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": falta de ambos parentesis en condicion de FOR");}
break;
case 102:
//#line 177 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta parentesis de cierre en condicion de FOR");}
break;
case 103:
//#line 178 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta parentesis de inicio en condicion de FOR");}
break;
case 104:
//#line 179 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(1).obj).getNumberLine()+1) + ": falta cuerpo de FOR");}
break;
case 105:
//#line 180 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de identificador de variable de condicion de FOR");}
break;
case 106:
//#line 181 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de FROM en FOR");}
break;
case 107:
//#line 182 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de TO en FOR");}
break;
case 108:
//#line 183 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de primera constante en condicion de FOR");}
break;
case 109:
//#line 184 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de segunda constante en condicion de FOR");}
break;
case 110:
//#line 185 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": falta de ambas constantes en condicion de FOR");}
break;
case 113:
//#line 192 "grammar.y"
{check_integer_const_bounds( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 115:
//#line 196 "grammar.y"
{check_float_const_bounds( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 126:
//#line 215 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
case 129:
//#line 220 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
//#line 1117 "Parser.java"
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
