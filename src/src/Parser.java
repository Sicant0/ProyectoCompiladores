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
    import java.util.ArrayList;
    import java.util.Arrays;
    import java.util.Stack;
    import java.util.List;
    import java.util.Queue;
//#line 26 "Parser.java"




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
    4,    4,    5,    6,    8,    8,    9,   10,   10,   12,
   12,   12,   12,   13,   13,   14,   15,   15,   11,   11,
   16,   16,   18,   18,   17,   17,    3,    3,    3,    3,
    3,   26,   26,   22,   22,   22,   22,   23,   23,   21,
   30,   30,   30,   30,   30,   30,   30,   31,   31,   31,
   32,   32,   32,   29,   29,   29,   29,   29,   29,   29,
   29,   29,   33,   33,   33,   33,   33,   33,    7,    7,
    7,   28,   28,   28,   38,   36,   37,   37,   39,   39,
   39,   39,   40,   41,   42,   42,   42,   42,   43,   43,
   43,   43,   43,   19,   19,   25,   25,   25,   25,   25,
   24,   45,   46,   46,   46,   46,   46,   46,   46,   46,
   46,   46,   46,   47,   47,   47,   27,   35,   35,   44,
   48,   49,   49,   49,   51,   51,   52,   52,   53,   53,
   53,   20,   20,   20,   20,   34,   34,   50,   50,   50,
   50,   50,
};
final static short yylen[] = {                            2,
    4,    3,    3,    3,    2,    2,    1,    1,    1,    2,
    1,    1,    3,    2,    2,    1,    6,    3,    1,    1,
    1,    1,    1,    2,    1,    2,    2,    1,    2,    1,
    2,    1,    1,    1,    5,    4,    1,    1,    1,    1,
    1,    2,    1,    4,    4,    5,    5,    4,    3,    3,
    3,    5,    2,    4,    4,    2,    3,    3,    2,    2,
    3,    2,    2,    5,    4,    4,    3,    4,    3,    3,
    2,    2,    1,    1,    1,    1,    1,    1,    3,    2,
    1,    3,    2,    1,    0,    5,    3,    1,    3,    3,
    2,    2,    2,    3,    3,    2,    2,    1,    4,    4,
    4,    4,    4,    2,    1,    5,    5,    4,    4,    4,
    3,    1,    7,    5,    6,    6,    6,    6,    6,    6,
    6,    5,    2,    3,    2,    2,    3,    1,    1,    2,
    2,    1,    1,    1,    1,    1,    1,    1,    3,    3,
    1,    3,    2,    3,    1,    3,    1,    1,    1,    1,
    1,    1,
};
final static short yydefred[] = {                         0,
    0,    0,    0,    0,    0,    0,  112,    0,    0,    0,
    0,    7,    8,    9,   11,   12,    0,    0,   37,   38,
   39,   40,   41,    0,    0,    0,   10,    0,  148,  149,
    0,    0,    0,    0,  151,    0,  152,  132,  133,  141,
  134,    0,    0,    0,    0,    0,    0,    0,    3,    6,
   80,    0,    0,    0,   14,    0,    0,    0,    0,    0,
    2,   72,    0,    0,  131,  130,   73,   74,   75,   76,
   77,   78,  138,  137,    0,    0,  147,    0,    0,    0,
   50,    0,  135,  136,    0,    0,    0,    0,   13,    0,
  127,    1,   79,  128,    0,    0,   84,  129,    0,    0,
    0,   23,    0,   19,   20,   21,   22,    0,  123,    0,
    0,    0,    0,    0,  111,    0,    0,    0,   88,    0,
    0,    0,    0,    0,   70,    0,  144,    0,   60,   59,
   43,    0,    0,    0,    0,   53,  140,  139,    0,  110,
    0,    0,    0,   44,   48,    0,   83,   27,   24,   26,
    0,    0,    0,   45,    0,    0,    0,    0,  126,  125,
    0,    0,    0,   85,    0,    0,    0,    0,   93,    0,
   68,   66,  146,   58,   42,   57,    0,    0,    0,   51,
  107,  106,   46,   82,    0,   18,   47,    0,    0,    0,
    0,    0,  124,   94,   89,   86,   87,   90,    0,   96,
   64,   63,   62,    0,    0,   54,    0,    0,   33,    0,
    0,   30,   32,   34,    0,    0,    0,  122,    0,    0,
    0,    0,   95,   61,   52,    0,    0,   17,   29,   31,
  104,  115,  117,  120,  121,    0,  119,  118,    0,    0,
    0,    0,    0,    0,  113,    0,  103,   99,  100,  101,
  102,   35,
};
final static short yydgoto[] = {                          3,
   11,   12,   13,   14,   15,   16,   17,   18,   55,  103,
  210,  104,  105,  106,  107,  211,  212,  213,  214,  117,
   19,   20,   21,   22,   23,  132,   35,   96,   36,   81,
   82,  179,   75,  142,   97,   37,  118,  196,  119,  120,
  121,  169,  215,   38,   25,   60,  115,   98,   40,   41,
  126,   78,   42,
};
final static short yysindex[] = {                       -95,
  109, -187,    0,  -43,  -40,   12,    0, -204,  -39, -187,
  191,    0,    0,    0,    0,    0,  -41,   49,    0,    0,
    0,    0,    0, -188,  -38,  220,    0,  -20,    0,    0,
   56,   92, -213,  142,    0,  -89,    0,    0,    0,    0,
    0,   23,  -23,    0,  -19,   92, -194,  238,    0,    0,
    0, -190,  -24,  200,    0,   92,  -10, -170, -234,  -87,
    0,    0,  -34,  142,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,   92,   51,    0,  149,   -7,  -53,
    0,   41,    0,    0,  166,   79,   63,   43,    0,  158,
    0,    0,    0,    0, -141,    5,    0,    0, -138, -136,
 -129,    0,    4,    0,    0,    0,    0,  162,    0,  -24,
  -24,   15,   20,  187,    0, -129,   87,   34,    0, -109,
 -100,   92,  167,   64,    0, -150,    0,   23,    0,    0,
    0,  245,   29,  -81,   97,    0,    0,    0,  101,    0,
  106,   23,  112,    0,    0,  -24,    0,    0,    0,    0,
   50,  200,  121,    0, -106,  -84,  -26,  -82,    0,    0,
  284,  155,  -80,    0,  -34,  -71, -200,  300,    0,  105,
    0,    0,    0,    0,    0,    0,   94,  326,  -45,    0,
    0,    0,    0,    0,  264,    0,    0,  -24,  -24,  -15,
   37,  -24,    0,    0,    0,    0,    0,    0,  333,    0,
    0,    0,    0,  345,  153,    0,  185,  -36,    0,  104,
  264,    0,    0,    0,  172,  197,  201,    0,  214,   -8,
  241,  242,    0,    0,    0,   92,  129,    0,    0,    0,
    0,    0,    0,    0,    0,  253,    0,    0,  110,  261,
   60,  281,  282,  290,    0,  283,    0,    0,    0,    0,
    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,  314,   -6,    0,
  340,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
   69,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,   76,    0,  -32,    0,    0,    0,  378,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  133,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    1,    0,    0,  186,  219,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  138,  -77,    0,    0,    0,   99,    0,    0,
    0,    0,    0,    0,    9,    0,    0,    0,   24,    0,
   32,  -28,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  308,    0,    0,  327,    0,  122,    0,  -67,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  127,    0,
    0,    0,    0,    0,   47,    0,    0,   -6,    0,    0,
    0,    0,    0,    0,  371,  -66,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  -65,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  302,    0,    0,    0,    0,
    0,    0,
};
final static short yygindex[] = {                         0,
   57,  136,  503,    0,    0,    0,  420,    0,    0,    0,
    0,  292,  -62,    0,    0,    0,  223,  231,    0,   48,
    0,    0,    0,    0,    0,  -70,  419,    0,    0,    0,
    0,    0,  382,    7,  463,    0,    0,    0,  291,    0,
    0,    0,    0,  221,    0,    0,    0,  406,  375,  397,
  -13,    0,  387,
};
final static int YYTABLESIZE=707;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         32,
   49,   59,   52,  227,   33,  116,   47,   15,   56,   47,
   33,   81,  143,  206,  143,   27,  143,   87,   95,   53,
   95,   33,  167,  109,   52,  218,   81,    2,   85,   95,
  143,  108,  235,   80,  111,  114,   95,   81,  150,   89,
   76,  178,  112,  161,  151,   67,   55,  152,  146,   95,
  168,   43,   34,  162,   81,   65,  114,  116,   26,   95,
   65,   66,    5,  145,   83,    6,   48,    7,    4,   84,
  123,  130,   44,   56,  164,    5,    9,  165,    6,   64,
    7,   95,   91,  141,    8,   74,   93,   73,   54,    9,
   88,  125,   83,   90,  143,   63,  199,   84,  110,  136,
  248,   47,   62,  108,  172,   47,   74,  204,   73,  150,
  150,  150,  109,  150,   85,  150,  145,  129,  145,  139,
  145,  140,  124,   29,   30,   49,   31,  150,  150,   74,
  150,   73,   65,   56,  145,  145,   33,  145,  148,  142,
  149,  142,  100,  142,  159,  201,   50,   74,  109,   73,
  246,  166,   74,  176,   73,  180,  108,  142,  142,  181,
  142,   50,    5,  188,  182,    6,   79,    7,  113,  170,
  183,   55,  185,   33,  177,  143,    9,  143,   67,  187,
  143,    1,  143,   50,   74,  189,   73,  192,   65,  114,
  116,  150,  143,   33,  143,  194,  195,  143,  145,  143,
   74,   72,   73,   71,   74,  198,   73,  171,   83,    5,
   33,  225,    6,   84,    7,   28,  144,   57,  202,  205,
  154,  142,   46,    9,  226,   46,   28,  143,  228,   28,
  231,   10,  143,   29,   30,   51,   31,  232,   58,   29,
   30,  233,   31,  190,   81,  143,  143,   94,  143,   94,
   29,   30,   86,   31,  234,   71,   49,   51,   94,   25,
   69,   49,   25,   49,   56,   94,   49,   49,   49,   56,
   81,   56,   49,  239,   56,   56,   56,   49,   94,  109,
   56,  237,  238,  157,  109,   56,  109,  108,   94,  109,
  109,  109,  108,  245,  108,  109,  133,  108,  108,  108,
  109,  247,   55,  108,  134,  135,  220,   55,  108,   55,
   94,  160,   55,   55,   55,   49,   29,   30,   55,   31,
  209,  249,  250,   55,  150,  150,  150,  150,  150,  150,
  251,  145,  145,  145,  145,  145,  145,   29,   30,    5,
   31,  252,  150,  150,   61,  150,  209,  163,   91,  145,
  145,   91,  145,   16,  142,  142,  142,  142,  142,  142,
   29,   30,   92,   31,    4,   29,   30,   92,   31,  174,
   92,    5,  142,  142,    6,  142,    7,    4,   29,   30,
    8,   31,   98,   29,   30,    9,   31,   97,   71,  143,
  143,  143,  143,   69,  143,  143,  143,  143,   67,   68,
   69,   70,   94,  240,  127,  241,  143,  143,  193,  143,
   39,  143,  143,  143,  143,   29,   30,  153,   31,   24,
   24,  137,   29,   30,  200,   31,   36,   45,   24,   24,
   77,   29,   30,  229,   31,   29,   30,   39,   31,   29,
   30,  230,   31,  186,   24,  122,    4,  244,   39,    5,
  203,   39,    6,    5,    7,  197,    6,  223,    7,  138,
   77,   39,    8,    9,  128,    0,   24,    9,   39,  224,
   99,  100,  101,    0,    0,    4,  102,    0,    0,    0,
   39,    0,    5,   39,   77,    6,   77,    7,    0,    0,
   39,    8,    0,    4,    0,    0,    9,    0,   24,    0,
    5,    0,    0,    6,   77,    7,    0,    5,    0,    8,
    6,    0,    7,   77,    9,    0,    0,    0,    0,    4,
   77,    9,  173,    0,    0,    0,    5,   39,    0,    6,
  207,    7,   24,    0,    0,    8,    0,    0,    0,   24,
  208,    0,    0,    0,    0,    0,    5,    0,    0,    6,
   24,    7,    0,    0,    0,    0,    0,    0,  147,    0,
    9,    0,    5,    0,    0,    6,   77,    7,    0,    0,
   39,    0,  155,  156,  158,    0,    9,    0,    0,   24,
    0,    0,  131,    0,    0,   24,   24,    0,    5,    0,
    0,    6,    0,    7,    0,    5,   24,    0,    6,    0,
    7,    0,    9,   24,    0,    0,    0,    5,  184,    9,
    6,    0,    7,    0,    0,    0,  131,   24,    0,  191,
    0,    9,   24,  131,    0,    0,  105,    0,    0,   24,
    0,   39,    0,  105,  175,   77,  105,  105,  105,    0,
    0,    0,  105,    0,    0,  242,    0,  105,    0,    0,
  216,  217,  219,  221,  222,    0,    0,    0,    0,    0,
    0,    0,    0,  175,    0,    0,    0,    0,    0,  131,
  175,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  131,    0,  236,    0,    0,    0,    0,    0,    0,  243,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  175,    0,    0,    0,    0,  175,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         40,
    0,   40,   44,   40,   45,   40,   46,   40,    0,   46,
   45,   44,   41,   59,   43,   59,   45,   41,   45,   61,
   45,   45,  123,    0,   44,   41,   59,  123,   42,   45,
   59,    0,   41,  123,  269,  123,   45,   44,  101,   59,
   34,  123,  277,  114,   41,  123,    0,   44,   44,   45,
  121,   40,    5,  116,   61,  123,  123,  123,    2,   45,
  274,  275,  263,   59,   42,  266,   10,  268,  256,   47,
   64,  125,  277,  262,   41,  263,  277,   44,  266,   32,
  268,   45,  277,   41,  272,   43,  277,   45,   40,  277,
   43,   41,   42,   46,  123,   40,  167,   47,  269,   59,
   41,   46,  123,   56,   41,   46,   43,  178,   45,   41,
   42,   43,  123,   45,  128,   47,   41,  125,   43,   41,
   45,   59,   75,  274,  275,  125,  277,   59,   60,   43,
   62,   45,  274,  125,   59,   60,   45,   62,  277,   41,
  277,   43,  272,   45,  125,   41,   11,   43,  125,   45,
   41,  261,   43,  125,   45,   59,  125,   59,   60,   59,
   62,   26,  263,  270,   59,  266,  256,  268,  256,  122,
   59,  125,  123,   45,  256,   43,  277,   45,  256,   59,
   43,  277,   45,   48,   43,  270,   45,  270,  256,  256,
  256,  123,   60,   45,   62,   41,  277,   60,  123,   62,
   43,   60,   45,   62,   43,  277,   45,   41,   42,  263,
   45,   59,  266,   47,  268,  256,   59,  256,  125,  265,
   59,  123,  262,  277,   40,  262,   41,  256,  125,   44,
   59,  123,  261,  274,  275,  277,  277,   41,  277,  274,
  275,   41,  277,  270,  277,  274,  275,  274,  277,  274,
  274,  275,  276,  277,   41,  123,  256,  277,  274,   41,
  123,  261,   44,  263,  256,  274,  266,  267,  268,  261,
  277,  263,  272,  226,  266,  267,  268,  277,  274,  256,
  272,   41,   41,  269,  261,  277,  263,  256,  274,  266,
  267,  268,  261,   41,  263,  272,  256,  266,  267,  268,
  277,   41,  256,  272,  264,  265,  270,  261,  277,  263,
  274,  125,  266,  267,  268,  125,  274,  275,  272,  277,
  185,   41,   41,  277,  256,  257,  258,  259,  260,  261,
   41,  256,  257,  258,  259,  260,  261,  274,  275,    0,
  277,   59,  274,  275,  125,  277,  211,  261,   41,  274,
  275,   44,  277,   40,  256,  257,  258,  259,  260,  261,
  274,  275,  125,  277,  256,  274,  275,   41,  277,  125,
   44,  263,  274,  275,  266,  277,  268,    0,  274,  275,
  272,  277,  261,  274,  275,  277,  277,  261,  256,  257,
  258,  259,  260,  256,  257,  258,  259,  260,  257,  258,
  259,  260,  274,  275,  256,  277,  274,  275,  125,  277,
    5,  274,  275,  256,  277,  274,  275,  256,  277,    1,
    2,  256,  274,  275,  125,  277,  125,    8,   10,   11,
   34,  274,  275,  211,  277,  274,  275,   32,  277,  274,
  275,  211,  277,  152,   26,   64,  256,  227,   43,  263,
  125,   46,  266,  263,  268,  165,  266,  125,  268,   85,
   64,   56,  272,  277,   78,   -1,   48,  277,   63,  125,
  271,  272,  273,   -1,   -1,  256,  277,   -1,   -1,   -1,
   75,   -1,  263,   78,   88,  266,   90,  268,   -1,   -1,
   85,  272,   -1,  256,   -1,   -1,  277,   -1,   80,   -1,
  263,   -1,   -1,  266,  108,  268,   -1,  263,   -1,  272,
  266,   -1,  268,  117,  277,   -1,   -1,   -1,   -1,  256,
  124,  277,  126,   -1,   -1,   -1,  263,  122,   -1,  266,
  267,  268,  114,   -1,   -1,  272,   -1,   -1,   -1,  121,
  277,   -1,   -1,   -1,   -1,   -1,  263,   -1,   -1,  266,
  132,  268,   -1,   -1,   -1,   -1,   -1,   -1,   96,   -1,
  277,   -1,  263,   -1,   -1,  266,  170,  268,   -1,   -1,
  165,   -1,  110,  111,  112,   -1,  277,   -1,   -1,  161,
   -1,   -1,   80,   -1,   -1,  167,  168,   -1,  263,   -1,
   -1,  266,   -1,  268,   -1,  263,  178,   -1,  266,   -1,
  268,   -1,  277,  185,   -1,   -1,   -1,  263,  146,  277,
  266,   -1,  268,   -1,   -1,   -1,  114,  199,   -1,  157,
   -1,  277,  204,  121,   -1,   -1,  256,   -1,   -1,  211,
   -1,  226,   -1,  263,  132,  239,  266,  267,  268,   -1,
   -1,   -1,  272,   -1,   -1,  227,   -1,  277,   -1,   -1,
  188,  189,  190,  191,  192,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,  161,   -1,   -1,   -1,   -1,   -1,  167,
  168,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
  178,   -1,  220,   -1,   -1,   -1,   -1,   -1,   -1,  227,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,  199,   -1,   -1,   -1,   -1,  204,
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
"func_decl : func_init func_final",
"func_init : INT_TYPE ID",
"func_init : INT_TYPE",
"func_final : '(' l_form_param ')' '{' func_body '}'",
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
"$$1 :",
"n_func_call : ID '(' l_real_param ')' $$1",
"l_real_param : l_real_param ',' real_param",
"l_real_param : real_param",
"real_param : expr ARROW ID",
"real_param : lambda_decl ARROW ID",
"real_param : expr ARROW",
"real_param : lambda_decl ARROW",
"lambda_decl : lambda_first lambda_cont",
"lambda_first : '(' def_param ')'",
"lambda_cont : '{' l_exec_sent '}'",
"lambda_cont : l_exec_sent '}'",
"lambda_cont : '{' l_exec_sent",
"lambda_cont : l_exec_sent",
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

//#line 274 "grammar4.y"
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
            polacaInversa.add("BEGIN " + functionName.toString());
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

    //se ejecuta cuando se hace un llamado de funcion
    void checkFunction(Token funcion) {
        Symbol functionSymbol = checkFunctionScope(funcion);
        if (functionSymbol == null) { //si la función no está al alcance da error
            System.out.println("Error: la funcion: " + funcion.getLexeme() + " no está al alcance del ámbito: " + pilaExec.peek());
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
                    StringBuilder real = new StringBuilder(parts[0] + ":" + pilaExec);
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
                        System.out.println("Error: el parametro formal: " + formal + " no es parte de la funcion: " + funcion.getLexeme() + " o es referenciado por más de un parametro real.");
                    } else {
                        //le agrego al par de parametros su nameMangling y busco sus simbolos
                        Symbol realParameterSymbol = st.getSymbol(real.toString());
                        Symbol formalParameterSymbol = st.getSymbol(formal.toString());

                        System.out.println("El error no pasa por aqui, y aqui llega el parametro formal: " + realParameterSymbol.getLexeme());

                        if (realParameterSymbol == null) {
                            //expresion, constante o llamado a funcion
                            System.out.println("el tipo de pasaje del formal param es: " + formalParameterSymbol.getTipoPasaje() + " y el formal param es: " + formalParameterSymbol.getLexeme());
                            if ( formalParameterSymbol.getTipoPasaje().equals("cvr") || formalParameterSymbol.getType().equals("lambda")) {
                                //si el parametro real que referencia al parametro formal, no es compatible con su tipo de pasaje da error
                                System.out.println("Error: el parametro real que referencia al parametro formal: " + formalParameterSymbol.getLexeme() + ", no es compatible con el tipo de pasaje del mismo (cvr) o con el tipo de parametro formal (lambda).");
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
                                System.out.println("Error: el parametro real que referencia al parametro formal: " + formalParameterSymbol.getLexeme() + ", no es compatible con el tipo de pasaje del mismo (lambda).");
                            } else if ( realParameterSymbol.getLexeme().startsWith("@") && !(formalParameterSymbol.getType().equals("lambda")) ) {
                                //si el parametro real es una lambda pero el formal no es de tipo lambda
                                System.out.println("Error: el parametro real es una función lambda que referencia al parametro formal: " + formalParameterSymbol.getLexeme() + ", el cual no es de tipo lambda.");
                            } else if ( realParameterSymbol.getLexeme().startsWith("@") && formalParameterSymbol.getType().equals("lambda") ) {
                                //parametro real nombre de lambda y parametro formal lambda NO HAGO NINGUNA ASIGNACION EN LA POLACA (PREGUNTAR)
                                formalParameterSymbol.setReferenciaLambda(realParameterSymbol.getLexeme()); //le asigno la referencia de la función lambda al parametro formal
                            } else {
                                //parametro real (variable normal o prefijada) es asignado al parametro formal
                                polacaInversa.add(realParameterSymbol.getLexeme());
                                polacaInversa.add(formalParameterSymbol.getLexeme());
                                polacaInversa.add(":=");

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
                System.out.println("Error: se pasaron menos parametros reales de la cantidad de parametros formales que tiene la función");
            } else {
                //se agrega la call a la funcion
                polacaInversa.add("CALL " + functionSymbol.getLexeme());

                //hago la asignación de VUELTA de los parametros reales respecto a los parametros reales:
                String[] pairsCVR = parametersCVR.toString().split(";");
                for (String pairCVR : pairsCVR) {
                    if (!pairCVR.isEmpty()) { // último split queda vacío
                        String[] partsCVR = pairCVR.split("\\."); // ["a", "x"]
                        String realCVR = partsCVR[0];
                        String formalCVR = partsCVR[1];
                        polacaInversa.add(formalCVR);
                        polacaInversa.add(realCVR);
                        polacaInversa.add(":=");
                    }
                }
                polacaInversa.add("!RET_VALUE"); //se agrega solo el nombre, porque puede ser usado en una asignacion o como parte de una expresion.
            }
            //aca se deberia agregar el reseteo de la lista de parametros
            parameterList.setLength(0);
        }

    }

    //esta funcion se ejecuta cuando tenemos el return de una funcion, se ASIGNA A UNA VARIABLE ESPECIAL AUXILIAR EN LA TABLA DE SIMBOLOS, LLAMADO !RET_VALUE
    void saveReturnValueOfFunction(Object expr){
        //debo guardar el valor de retorno de la expresion, si es una variable prefijada o una variable normal (ya en teoria se chequea q este al alcance en niveles inferiores de reglas), debo agregarlo asi nomas. Si es expr compuesta, debo guardarme el valor de esa expresion de alguna manera.
        Token tokenExpr = (Token)expr;
        if (expr != null){
            //es una variable prefijada o variable sin prefijar, simplemente me guardo el lexema.
            polacaInversa.add(tokenExpr.getLexeme());
        }
        polacaInversa.add("!RET_VALUE");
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
            System.out.println("funcion al alcance: " + funcionObtenida.getLexeme());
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
        String parametroFormal = parameterFormal.getLexeme();;
        if (parameterReal != null) {
            //variables normales o prefijadas o funciones lambda
            parametroReal = parameterReal.getLexeme();
        } else {
            parametroReal = "null";
            //como son solo expresiones, solo se debe chequear que el parametro formal
            polacaInversa.add("");
            filaExprParamReal.add(polacaInversa.size()-1); //guardas en la pila, la posicion donde deberia agregar el nombre del parametro formal a asignar
            polacaInversa.add(":=");
        }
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
    Token getVariable(String variable, boolean isPrefixed, boolean isNameMangled){
        System.out.println("al get llega: " + variable);
        Token varNameMangled;
        if (isPrefixed){
            varNameMangled = getVariableAtScopePrefixed(variable);
        } else {
            varNameMangled = getLocalVariable(variable, isNameMangled);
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
        //ahora agrego el parametroformal namemangled a la funcion en la tabla de simbolos
        Symbol funcSymbol = st.getSymbol(pilaExec.peek());
        if (funcSymbol != null) {
            funcSymbol.addParameter(parametro.getLexeme());
        }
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

    //utilizado para renombrar lambdas y separar lambdas en la polaca (SE EJECUTA EN LAMBDA_FIRST)
    String renameLambda(String formalParamName){
        //ingreso en la polaca la etiqueta
        StringBuilder lambdaName = new StringBuilder("@LAMBDA" + currentLambdaCounter);
        currentLambdaCounter++;
        currentLambdaName = lambdaName.toString();
        polacaInversa.add(currentLambdaName);
        //debo renombrar el parametro formal, y agregarlo a la tabla de simbolos.
        StringBuilder formalParamNameMangled = new StringBuilder(formalParamName + ":" + lambdaName);
        Symbol formalParamSymbol = new Symbol(formalParamNameMangled.toString(), "int", "parametro_formal", "cv");
        st.putSymbol(formalParamNameMangled.toString(), formalParamSymbol);
        //ahora debo agregar la funcion lambda a la tabla de simbolos, y con el, su unico parametro formal default
        Symbol lambdaSymbol = new Symbol(lambdaName.toString(), "lambda");
        lambdaSymbol.setTipoDevuelto(null);
        lambdaSymbol.addParameter(formalParamNameMangled.toString());
        return currentLambdaName;
    }

    //agrego etiqueta de finalizacion de lambda
    void addFinishLabelToLambdaDecl(){
        polacaInversa.add("END " + currentLambdaName);
    }

    //ESTA FUNCION DEBERIA EJECUTARSE EN LA REGLA (lamb_func_call)
    void checkLambdaCall(String formalParamName, String realParamName, boolean isPrefixed){
        //el formalParamName no viene namemangleado, por ello lo hago aqui.
        StringBuilder formalParamLambdaName = new StringBuilder(formalParamName + ":" + pilaExec.peek());
        Symbol symbolFormalParamLambda = st.getSymbol(formalParamLambdaName.toString());
        if (symbolFormalParamLambda == null){
            //no existe siquiera el parametro indicado de la funcion, error.
            System.out.println("Linea " + lexer.getLineNumber() + ": Error: el parametro formal indicado no existe.");
        } else {
            //existe el param formal, hay que chequear que sea de tipo lambda
            if (symbolFormalParamLambda.getType().equals("lambda")) {
                //es de tipo lambda, ahora debo chequear lo que me pasan como param_real y hacer la copia sobre el param formal de la lambda, que tengo que buscar la lambda en la tabla de simbolos.
                //el realParamName si no es null, debo chequear isPrefixed, ya que si lo es, viene namemangled, sino, debo hacer namemangling aqui.
                if (realParamName != null){
                    //es una variable, debo chequear isPrefixed. Antes, obtengo el nombre del parametro formal de la funciona lambda original.
                    String lambdaName = symbolFormalParamLambda.getReferenciaLambda(); //uso getStringValue()? no se si usar otro metodo
                    Symbol lambdaSymbol = st.getSymbol(lambdaName);
                    List<String> lambdaParam = lambdaSymbol.getParametersFunc();
                    String formalParamFromLambda = lambdaParam.get(0);
                    if (!isPrefixed){
                        //ya viene nameMangled, genero instrucciones de polaca.
                        polacaInversa.add(realParamName);
                    } else {
                        //debo ejecutar check de alcance, sin antes namemanglear el ID.
                        StringBuilder varNameMangledToSearch = new StringBuilder(realParamName + ":" + pilaExec.peek());
                        String varNameMangled = (getVariable(varNameMangledToSearch.toString(), false, true)).getLexeme();
                        //este al alcance o no, debo generar instrucciones de polaca igualmente (si no esta al alcance, agregara null)
                        polacaInversa.add(varNameMangled);
                    }
                    //CODIGO COMUN TANTO SI ES EXPR O SI ES UNA VARIABLE
                    polacaInversa.add(formalParamFromLambda);
                    polacaInversa.add(":=");
                    polacaInversa.add("CALL " + lambdaName);
                }
            } else {
                System.out.println("Linea " + lexer.getLineNumber() + ": Error: el parametro formal indicado no es de tipo lambda.");
            }
        }
    }

    void funcAddPrintToPolaca(String mString){
        //cualquier cosa que haya antes, excepto que sea un M_STRING, esta en la polaca
        if (mString != null){
            polacaInversa.add(mString);
        }
        polacaInversa.add("PRINT");
    }
//#line 1359 "Parser.java"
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
//#line 16 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": inicio de programa");}
break;
case 2:
//#line 17 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": Error: falta de identificador de programa");}
break;
case 3:
//#line 18 "grammar4.y"
{System.out.println("Linea " + (((Token)val_peek(2).obj).getNumberLine()+1) + ": Error: falta de llave de inicio de programa");}
break;
case 4:
//#line 19 "grammar4.y"
{System.out.println("Linea " + (((Token)val_peek(0).obj).getNumberLine()+1) + ": Error: falta de llave de cierre de programa");}
break;
case 5:
//#line 20 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de ambos delimitadores de programa");}
break;
case 10:
//#line 29 "grammar4.y"
{System.out.println("Error en la sintaxis de la sentencia. Sincronizo con token ';' en linea: " + ((Token)val_peek(0).obj).getNumberLine());}
break;
case 13:
//#line 36 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": declaracion de variable/s"); restartLvarList();}
break;
case 14:
//#line 39 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": declaracion de funcion");}
break;
case 15:
//#line 42 "grammar4.y"
{addScopeToStack((Token)val_peek(0).obj, lexer.getLineNumber());}
break;
case 16:
//#line 43 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de identificador de funcion");}
break;
case 17:
//#line 46 "grammar4.y"
{deleteScopeFromStack();}
break;
case 20:
//#line 54 "grammar4.y"
{addFormalParameter((Token)val_peek(0).obj);}
break;
case 21:
//#line 55 "grammar4.y"
{addFormalParameter((Token)val_peek(0).obj);}
break;
case 22:
//#line 56 "grammar4.y"
{addFormalParameter((Token)val_peek(0).obj);}
break;
case 23:
//#line 57 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de tipo de parametro formal");}
break;
case 24:
//#line 60 "grammar4.y"
{addDefaultFormalParameter(((Token)val_peek(0).obj), "def"); yyval.obj = val_peek(0).obj;}
break;
case 25:
//#line 61 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal");}
break;
case 26:
//#line 64 "grammar4.y"
{changeParameterSemantic(((Token)val_peek(0).obj));}
break;
case 27:
//#line 67 "grammar4.y"
{addDefaultFormalParameter(((Token)val_peek(0).obj), "lambda"); yyval.obj = val_peek(0).obj;}
break;
case 28:
//#line 68 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal lambda");}
break;
case 35:
//#line 83 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia return"); saveReturnValueOfFunction(val_peek(2).obj);}
break;
case 36:
//#line 84 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia return");}
break;
case 44:
//#line 98 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine()  + ": sentencia de asignacion"); addAssignmentOperation( getVariable( ((Token)val_peek(3).obj).getLexeme(), false, false) );}
break;
case 45:
//#line 99 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine()  + ": sentencia de asignacion"); addAssignmentOperation( getVariable( ((Token)val_peek(3).obj).getLexeme(), true, false) );}
break;
case 46:
//#line 100 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
break;
case 47:
//#line 101 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
break;
case 48:
//#line 104 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": sentencia de asignacion multiple"); checkMassign(); restartLvarList(); restartLconstList();}
break;
case 49:
//#line 105 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine()  + ": Error: falta de ';' en sentencia multiple_assign");}
break;
case 50:
//#line 108 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": sentencia de IF");}
break;
case 51:
//#line 111 "grammar4.y"
{thirdPartOfIf();}
break;
case 53:
//#line 113 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF sin rama ELSE");}
break;
case 54:
//#line 114 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF con rama ELSE");}
break;
case 55:
//#line 115 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF con rama ELSE");}
break;
case 56:
//#line 116 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF sin rama ELSE");}
break;
case 57:
//#line 117 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en uno o ambos cuerpos de IF");}
break;
case 58:
//#line 120 "grammar4.y"
{secondPartOfIf();}
break;
case 59:
//#line 121 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de cuerpo en rama de IF");}
break;
case 60:
//#line 122 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en cuerpo THEN de IF");}
break;
case 61:
//#line 125 "grammar4.y"
{thirdPartOfIf();}
break;
case 62:
//#line 126 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de cuerpo en rama de IF");}
break;
case 63:
//#line 127 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en cuerpo ELSE de IF");}
break;
case 64:
//#line 130 "grammar4.y"
{firstPartOfIf();}
break;
case 65:
//#line 131 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de inicio en condicion de IF");}
break;
case 66:
//#line 132 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de cierre en condicion de IF");}
break;
case 67:
//#line 133 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ambos parentesis en condicion de IF");}
break;
case 68:
//#line 134 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en condicion de if");}
break;
case 69:
//#line 135 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de inicio y de operador en condicion de if");}
break;
case 70:
//#line 136 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de cierre y de operador en condicion de if");}
break;
case 71:
//#line 137 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ambos parentesis y de operador en condicion de if");}
break;
case 72:
//#line 138 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en la condición de IF");}
break;
case 73:
//#line 141 "grammar4.y"
{assignComparator((Token)val_peek(0).obj);}
break;
case 74:
//#line 142 "grammar4.y"
{assignComparator((Token)val_peek(0).obj);}
break;
case 75:
//#line 143 "grammar4.y"
{assignComparator((Token)val_peek(0).obj);}
break;
case 76:
//#line 144 "grammar4.y"
{assignComparator((Token)val_peek(0).obj);}
break;
case 77:
//#line 145 "grammar4.y"
{ operadorComparacion = ">" ;}
break;
case 78:
//#line 146 "grammar4.y"
{ operadorComparacion = "<" ;}
break;
case 79:
//#line 149 "grammar4.y"
{manageNameMangling((Token)val_peek(0).obj); addLvarList(getVariable( ((Token)val_peek(0).obj).getLexeme(), false, true ), false);}
break;
case 80:
//#line 150 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre variables en declaracion de variables");}
break;
case 81:
//#line 151 "grammar4.y"
{manageNameMangling((Token)val_peek(0).obj); addLvarList( getVariable( ((Token)val_peek(0).obj).getLexeme(), false, true), true);}
break;
case 82:
//#line 154 "grammar4.y"
{ addLconstList((Token)val_peek(0).obj, false); }
break;
case 83:
//#line 155 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre constantes en declaracion de constantes");}
break;
case 84:
//#line 156 "grammar4.y"
{addLconstList((Token)val_peek(0).obj, true); }
break;
case 85:
//#line 159 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": llamado a funcion");}
break;
case 86:
//#line 159 "grammar4.y"
{checkFunction((Token)val_peek(4).obj);}
break;
case 89:
//#line 166 "grammar4.y"
{addParameterList((Token)val_peek(2).obj, (Token)val_peek(0).obj);}
break;
case 90:
//#line 167 "grammar4.y"
{addParameterList((Token)val_peek(2).obj, (Token)val_peek(0).obj);}
break;
case 91:
//#line 168 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 92:
//#line 169 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 93:
//#line 172 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": definicion de funcion lambda"); yyval.obj = val_peek(1);}
break;
case 94:
//#line 175 "grammar4.y"
{ yyval.obj = renameLambda( (String)val_peek(1).obj ); }
break;
case 95:
//#line 178 "grammar4.y"
{ addFinishLabelToLambdaDecl(); }
break;
case 96:
//#line 179 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de llave de inicio en declaracion de lambda");}
break;
case 97:
//#line 180 "grammar4.y"
{System.out.println("Linea " + (((Token)val_peek(1).obj).getNumberLine()) + ": Error: falta de llave de cierre en declaracion de lambda");}
break;
case 98:
//#line 181 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ambas llaves de declaracion de lambda");}
break;
case 104:
//#line 191 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion lambda");}
break;
case 105:
//#line 192 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de llamado a funcion lambda");}
break;
case 106:
//#line 195 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT"); funcAddPrintToPolaca(null);}
break;
case 107:
//#line 196 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT"); funcAddPrintToPolaca( ((Token)val_peek(2).obj).getLexeme() );}
break;
case 108:
//#line 197 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 109:
//#line 198 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 110:
//#line 199 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de argumento en sentencia de PRINT");}
break;
case 111:
//#line 202 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": sentencia de FOR");}
break;
case 113:
//#line 208 "grammar4.y"
{conditionOfFor( ((Token)val_peek(5).obj), ((Token)val_peek(3).obj), ((Token)val_peek(1).obj) );}
break;
case 114:
//#line 209 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de ambos parentesis en condicion de FOR");}
break;
case 115:
//#line 210 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de parentesis de inicio en condicion de FOR");}
break;
case 116:
//#line 211 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de parentesis de cierre en condicion de FOR");}
break;
case 117:
//#line 212 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de identificador de variable en condicion de FOR");}
break;
case 118:
//#line 213 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de FROM en condicion de FOR");}
break;
case 119:
//#line 214 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de TO en condicion de FOR");}
break;
case 120:
//#line 215 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de primera constante en condicion de FOR");}
break;
case 121:
//#line 216 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de segunda constante en condicion de FOR");}
break;
case 122:
//#line 217 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de ambas constantes en condicion de FOR");}
break;
case 123:
//#line 218 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en la condición de FOR");}
break;
case 124:
//#line 221 "grammar4.y"
{bodyOfFor();}
break;
case 125:
//#line 222 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de cuerpo de FOR");}
break;
case 126:
//#line 223 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: cuerpo de FOR");}
break;
case 127:
//#line 226 "grammar4.y"
{ yyval.obj = getVariable( ((Token)val_peek(2).obj).getLexeme() + "." + ((Token)val_peek(0).obj).getLexeme(), true, false); }
break;
case 128:
//#line 229 "grammar4.y"
{check_integer_const_bounds_positive( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine()); yyval.obj = (Token)val_peek(0).obj;}
break;
case 129:
//#line 230 "grammar4.y"
{yyval.obj = (Token)val_peek(0).obj;}
break;
case 130:
//#line 233 "grammar4.y"
{check_float_const_bounds( ((Token)val_peek(0).obj), ((Token)val_peek(0).obj).getNumberLine()); yyval.obj = (Token)val_peek(0).obj;}
break;
case 131:
//#line 236 "grammar4.y"
{check_integer_const_bounds_negative( ((Token)val_peek(0).obj), ((Token)val_peek(0).obj).getNumberLine()); yyval.obj = (Token)val_peek(0).obj;}
break;
case 132:
//#line 239 "grammar4.y"
{yyval.obj = null; addFactor((Token)val_peek(0).obj);}
break;
case 133:
//#line 240 "grammar4.y"
{yyval.obj = null; addFactor((Token)val_peek(0).obj);}
break;
case 134:
//#line 241 "grammar4.y"
{yyval.obj = val_peek(0).obj;}
break;
case 135:
//#line 244 "grammar4.y"
{addOperatorToPolaca("*");}
break;
case 136:
//#line 245 "grammar4.y"
{addOperatorToPolaca("/");}
break;
case 137:
//#line 248 "grammar4.y"
{addOperatorToPolaca("+");}
break;
case 138:
//#line 249 "grammar4.y"
{addOperatorToPolaca("-");}
break;
case 139:
//#line 252 "grammar4.y"
{yyval.obj = null;}
break;
case 140:
//#line 253 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
case 141:
//#line 254 "grammar4.y"
{yyval.obj = val_peek(0).obj;}
break;
case 142:
//#line 257 "grammar4.y"
{yyval.obj = null;}
break;
case 143:
//#line 258 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en expresion");}
break;
case 144:
//#line 259 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
case 145:
//#line 260 "grammar4.y"
{yyval.obj = val_peek(0).obj;}
break;
case 148:
//#line 267 "grammar4.y"
{check_integer_const_bounds_positive( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine()); yyval.obj = null; addFactor(((Token)val_peek(0).obj));}
break;
case 149:
//#line 268 "grammar4.y"
{yyval.obj = null; addFactor(((Token)val_peek(0).obj));}
break;
case 150:
//#line 269 "grammar4.y"
{ yyval.obj = addVariableToPolaca( getVariable( ((Token)val_peek(0).obj).getLexeme(), false, false) ); }
break;
case 151:
//#line 270 "grammar4.y"
{ yyval.obj = addVariableToPolaca((Token)val_peek(0).obj); }
break;
case 152:
//#line 271 "grammar4.y"
{ yyval.obj = null;}
break;
//#line 1988 "Parser.java"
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
