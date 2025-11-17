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
//#line 25 "Parser.java"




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
    3,    3,   27,   27,   22,   22,   22,   22,   23,   23,
   21,   31,   31,   31,   31,   31,   31,   31,   32,   32,
   32,   33,   33,   33,   30,   30,   30,   30,   30,   30,
   30,   30,   30,   34,   34,   34,   34,   34,   34,    7,
    7,    7,   29,   29,   29,   25,   25,   39,   38,   37,
   37,   40,   40,   40,   40,   41,   42,   43,   43,   43,
   43,   44,   44,   44,   44,   44,   19,   19,   26,   26,
   26,   26,   26,   24,   46,   47,   47,   47,   47,   47,
   47,   47,   47,   47,   47,   47,   48,   48,   48,   28,
   36,   36,   45,   49,   50,   50,   50,   52,   52,   53,
   53,   54,   54,   54,   20,   20,   20,   20,   35,   35,
   51,   51,   51,   51,   51,
};
final static short yylen[] = {                            2,
    4,    3,    3,    3,    2,    2,    1,    1,    1,    2,
    1,    1,    3,    2,    2,    1,    6,    3,    1,    1,
    1,    1,    1,    2,    1,    2,    2,    1,    2,    1,
    2,    1,    1,    1,    5,    4,    1,    1,    1,    1,
    1,    1,    2,    1,    4,    4,    5,    5,    4,    3,
    3,    3,    5,    2,    4,    4,    2,    3,    3,    2,
    2,    3,    2,    2,    5,    4,    4,    3,    4,    3,
    3,    2,    2,    1,    1,    1,    1,    1,    1,    3,
    2,    1,    3,    2,    1,    5,    4,    0,    5,    3,
    1,    3,    3,    2,    2,    2,    3,    3,    2,    2,
    1,    4,    4,    4,    4,    4,    2,    1,    5,    5,
    4,    4,    4,    3,    1,    7,    5,    6,    6,    6,
    6,    6,    6,    6,    5,    2,    3,    2,    2,    3,
    1,    1,    2,    2,    1,    1,    1,    1,    1,    1,
    1,    3,    3,    1,    3,    2,    3,    1,    3,    1,
    1,    1,    1,    1,    1,
};
final static short yydefred[] = {                         0,
    0,    0,    0,    0,    0,    0,  115,    0,    0,    0,
    0,    7,    8,    9,   11,   12,    0,    0,   37,   38,
   39,   40,   41,   42,    0,    0,    0,   10,    0,  151,
  152,    0,    0,    0,    0,  154,    0,  155,  135,  136,
  144,  137,    0,    0,    0,    0,    0,    0,    0,    0,
    3,    6,   81,    0,    0,    0,   14,    0,    0,    0,
    0,    0,    2,   73,    0,    0,  134,  133,   74,   75,
   76,   77,   78,   79,  141,  140,    0,    0,  150,    0,
    0,    0,   51,    0,  138,  139,    0,    0,    0,    0,
   13,    0,    0,    0,    0,   91,    0,    0,  130,    1,
   80,  131,    0,    0,   85,  132,    0,    0,    0,   23,
    0,   19,   20,   21,   22,    0,  126,    0,    0,    0,
    0,    0,  114,    0,    0,    0,    0,   71,    0,  147,
    0,   61,   60,   44,    0,    0,    0,    0,   54,  143,
  142,    0,  113,    0,    0,    0,   45,    0,    0,    0,
    0,    0,    0,    0,   96,   49,    0,   84,   27,   24,
   26,    0,    0,    0,   46,    0,    0,    0,    0,  129,
  128,    0,   88,    0,   69,   67,  149,   59,   43,   58,
    0,    0,    0,   52,  110,  109,   47,   97,   92,   86,
   90,   93,    0,   99,   83,    0,   18,   48,    0,    0,
    0,    0,    0,  127,   89,   65,   64,   63,    0,    0,
   55,   98,    0,    0,   33,    0,    0,   30,   32,   34,
    0,    0,    0,  125,    0,    0,    0,    0,   62,   53,
    0,    0,   17,   29,   31,  107,  118,  120,  123,  124,
    0,  122,  121,    0,    0,    0,    0,    0,    0,    0,
    0,  116,    0,  106,  102,  103,  104,  105,   35,
};
final static short yydgoto[] = {                          3,
   11,   12,   13,   14,   15,   16,   17,   18,   57,  111,
  216,  112,  113,  114,  115,  217,  218,  219,  220,   94,
   19,   20,   21,   22,   23,   24,  135,   36,  104,   37,
   83,   84,  183,   77,  145,  105,   95,   38,  205,   96,
   97,   98,  155,  221,   39,   26,   62,  123,   40,   41,
   42,  129,   80,   43,
};
final static short yysindex[] = {                      -115,
  246,  398,    0,  -20,  -40,   19,    0, -214,   20,  398,
  281,    0,    0,    0,    0,    0,  -31,   31,    0,    0,
    0,    0,    0,    0, -173,  -38,  363,    0,  -48,    0,
    0,    2,  181, -187,  310,    0, -116,    0,    0,    0,
    0,    0,   10,  -16,    0,  -21,  181,  -34, -182,  397,
    0,    0,    0, -180,  -19, -169,    0,  181,  -22, -160,
 -250, -109,    0,    0,  -34,  310,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  181,   43,    0,  203,
  -11,  261,    0,  225,    0,    0,  208,   82,   71,   72,
    0,  172, -137,  176,   35,    0, -120,  268,    0,    0,
    0,    0, -121,    5,    0,    0, -113, -112, -137,    0,
  101,    0,    0,    0,    0,  330,    0,  -19,  -19,  -42,
   45,  371,    0,  179,  181,   64,  118,    0,  -79,    0,
   10,    0,    0,    0,  410,   49,  -88,  129,    0,    0,
    0,  132,    0,  134,   10,  138,    0,  158,  -74,  146,
  -34,  -65, -156,  426,    0,    0,  -19,    0,    0,    0,
    0,   91, -169,  163,    0,  -46,  -41,   86,   -7,    0,
    0,  427,    0,  130,    0,    0,    0,    0,    0,    0,
  111,  446,  -55,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  453,    0,    0, -194,    0,    0,  -19,  -19,
  -24,  106,  -19,    0,    0,    0,    0,    0,  470,  183,
    0,    0,  231,   21,    0,  164, -194,    0,    0,    0,
  243,  264,  265,    0,  266,   -8,  288,  289,    0,    0,
  181,  -30,    0,    0,    0,    0,    0,    0,    0,    0,
  290,    0,    0,  136,    0,  298,   92,  307,  309,  316,
    0,    0,  303,    0,    0,    0,    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,  331,   -3,    0,
  378,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,   77,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,   84,    0,  -28,    0,    0,    0,    0,  399,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  334,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    1,    0,    0,  184,  253,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  340,  -80,    0,    0,    0,
  107,    0,    0,    0,    0,    0,    0,    9,    0,    0,
    0,   24,    0,   32,  -23,    0,    0,    0,  276,   47,
    0,  368,    0,  137,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  -78,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  142,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,   55,
    0,    0,    0,   -3,    0,    0,    0,    0,    0,    0,
 -186,  -72,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  -70,    0,    0,    0,   51,  140,  147,  159,    0,  166,
  113,    0,  272,    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
   44,  434,  619,    0,    0,    0,  408,    0,    0,    0,
    0,  255,  -53,    0,    0,    0,  202,  206,    0,  421,
    0,    0,    0,    0,    0,    0,  -54,  490,    0,    0,
    0,    0,    0,  359,   -1,  606,  364,    0,    0,  279,
    0,    0,    0,    0,  199,    0,    0,    0,  456,  345,
  403,  -15,    0,  355,
};
final static int YYTABLESIZE=838;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         33,
   50,   61,  103,  211,   34,   93,   82,    2,   57,   93,
   34,   15,   54,  122,   34,   82,  224,  146,  119,  146,
  103,  146,   54,  112,   89,  103,  120,   87,   34,   55,
   82,  111,  240,   78,  182,  146,  103,   91,   28,  148,
   82,   65,   68,  154,   66,   27,   87,   49,  157,  103,
  117,   85,  119,   50,   56,  161,   86,   82,   44,   48,
  232,    4,   45,  156,  126,   49,   49,  172,    5,  108,
   56,    6,  213,    7,   64,  150,  108,    8,  151,  108,
  108,  108,  214,  128,   85,  108,   67,   68,   58,   86,
  108,  131,  151,  151,   99,  151,  101,  151,  193,  146,
  117,  107,  108,  109,  175,   85,    5,  110,  118,    6,
   86,    7,  144,  132,   76,   87,   75,  153,  153,  153,
    9,  153,  142,  153,  148,   50,  148,  209,  148,  143,
  103,   65,  255,   57,  108,  153,  153,   49,  153,   81,
  152,  162,  148,  148,  163,  148,  121,  145,  112,  145,
  103,  145,   67,  132,  136,  136,  111,  136,  176,  136,
   76,    1,   75,  159,  160,  145,  145,  181,  145,  170,
  206,   87,   76,  180,   75,   68,  253,   66,   76,   56,
   75,  152,  152,  117,  152,  119,  152,  184,  153,  153,
  185,  153,  186,  153,   30,   31,  187,   32,  188,  153,
  154,  154,  189,  154,  190,  154,  148,  135,  135,  210,
  135,  192,  135,  196,   76,   29,   75,   59,   76,  173,
   75,  198,  151,  199,   28,   34,  168,   28,  200,  145,
  147,  102,  146,   30,   31,  207,   32,  146,   60,   30,
   31,  230,   32,  245,  246,   53,  247,   34,   82,  102,
  146,  146,   34,  146,  102,   53,   50,   30,   31,   88,
   32,   50,  203,   50,   57,  102,   50,   50,   50,   57,
  231,   57,   50,   82,   57,   57,   57,   50,  102,  112,
   57,   47,   47,  139,  112,   57,  112,  111,  233,  112,
  112,  112,  111,   25,  111,  112,   25,  111,  111,  111,
  112,  236,   87,  111,  237,  238,  239,   87,  111,   87,
   56,  151,   87,   87,   87,   56,   94,   56,   87,   94,
   56,   56,   56,   87,  151,  151,   56,  151,  242,  243,
  252,   56,  153,  153,  153,  153,  153,  153,  254,  148,
  148,  148,  148,  148,  148,   30,   31,  256,   32,  257,
  153,  153,   76,  153,   75,  201,  258,  148,  148,  102,
  148,  259,  145,  145,  145,  145,  145,  145,   10,   74,
   16,   73,   76,  136,   75,  226,  146,    5,  146,  102,
  145,  145,  146,  145,  146,  133,  136,  136,  165,  136,
  153,   30,   31,  146,   32,  146,   36,  101,    4,  146,
  152,  146,  100,   30,   31,   51,   32,  153,   95,   30,
   31,   95,   32,  152,  152,   46,  152,  197,  234,  154,
  153,  153,  235,  153,  125,   35,  135,  146,  124,  191,
  250,  141,  154,  154,  131,  154,  149,   79,    0,  135,
  135,    0,  135,    0,   52,   30,   31,    0,   32,   30,
   31,    0,   32,   66,   30,   31,   72,   32,  130,    0,
   52,    0,   70,  140,   90,    0,    0,   92,   79,    0,
    0,    0,    0,    0,    0,    0,   30,   31,  116,   32,
  136,   30,   31,   52,   32,    0,    0,   63,  137,  138,
   25,   25,   79,    0,   79,  171,   79,  127,    0,   25,
   25,    4,    0,    0,    0,    0,    0,    0,    5,    0,
  106,    6,    0,    7,    0,    0,   25,    8,   79,    0,
    0,  100,    9,    5,    0,    0,    6,    0,    7,   79,
    5,  177,    0,    6,  178,    7,    4,    9,    0,   25,
    0,    0,    0,    5,    9,  174,    6,    0,    7,    0,
  194,  204,    8,    0,    0,    0,    0,    9,    0,  106,
    0,    0,    0,    0,    0,    0,   69,   70,   71,   72,
  208,   25,    0,  106,  106,  106,   79,  212,    0,    0,
    0,    0,    0,   30,   31,  164,   32,   25,    0,   72,
  146,  146,  146,  146,  229,   70,  146,  146,  146,  146,
    0,    0,    0,   30,   31,    0,   32,  146,  146,    0,
  146,   25,  106,  146,  146,    0,  146,    0,    4,    0,
    0,    0,    0,  106,   25,    5,    0,    0,    6,  215,
    7,    0,    0,    5,    8,    0,    6,    0,    7,    9,
    0,    0,   25,   25,    0,    0,   79,    9,    0,    0,
  215,  244,    4,    4,  106,  106,  106,  106,  106,    5,
    5,   25,    6,    6,    7,    7,    0,    0,    8,    8,
    0,   25,    5,    9,    9,    6,    0,    7,    0,    0,
    0,  106,   25,    0,    0,   25,    9,  251,    5,    5,
    0,    6,    6,    7,    7,    0,    0,    0,   25,    0,
  134,    0,    9,    9,    0,    0,   25,    0,    5,  158,
    0,    6,    0,    7,    0,    5,  134,    0,    6,    0,
    7,  248,    9,  166,  167,  169,    0,    0,    0,    9,
    0,    0,    5,    0,    0,    6,    0,    7,    0,    0,
  134,    0,    0,    0,    0,    0,    9,    0,    0,    0,
    0,    0,    0,  179,    0,    0,    0,    0,    0,    0,
    0,    0,  195,    0,    0,    0,    0,    0,    0,    0,
    0,  134,  179,  202,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  179,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  134,    0,    0,    0,  222,  223,  225,  227,  228,    0,
    0,  179,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  179,    0,    0,
    0,  241,    0,    0,    0,    0,    0,  249,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         40,
    0,   40,   45,   59,   45,   40,  123,  123,    0,   40,
   45,   40,   44,  123,   45,   44,   41,   41,  269,   43,
   45,   45,   44,    0,   41,   45,  277,   43,   45,   61,
   59,    0,   41,   35,  123,   59,   45,   59,   59,   93,
   44,   40,  123,   98,  123,    2,    0,   46,   44,   45,
  123,   42,  123,   10,    0,  109,   47,   61,   40,   40,
   40,  256,  277,   59,   66,   46,   46,  122,  263,  256,
   40,  266,  267,  268,  123,   41,  263,  272,   44,  266,
  267,  268,  277,   41,   42,  272,  274,  275,  262,   47,
  277,   41,   42,   43,  277,   45,  277,   47,  153,  123,
  123,  271,  272,  273,   41,   42,  263,  277,  269,  266,
   47,  268,   41,  125,   43,  131,   45,   41,   42,   43,
  277,   45,   41,   47,   41,  125,   43,  182,   45,   59,
   45,   40,   41,  125,  272,   59,   60,   46,   62,  256,
  261,   41,   59,   60,   44,   62,  256,   41,  125,   43,
   45,   45,  274,   41,   42,   43,  125,   45,   41,   47,
   43,  277,   45,  277,  277,   59,   60,  256,   62,  125,
   41,  125,   43,  125,   45,  256,   41,  256,   43,  125,
   45,   42,   43,  256,   45,  256,   47,   59,   42,   43,
   59,   45,   59,   47,  274,  275,   59,  277,   41,  123,
   42,   43,  277,   45,   59,   47,  123,   42,   43,  265,
   45,  277,   47,  123,   43,  256,   45,  256,   43,   41,
   45,   59,   44,  270,   41,   45,  269,   44,  270,  123,
   59,  274,  256,  274,  275,  125,  277,  261,  277,  274,
  275,   59,  277,  274,  275,  277,  277,   45,  277,  274,
  274,  275,   45,  277,  274,  277,  256,  274,  275,  276,
  277,  261,  270,  263,  256,  274,  266,  267,  268,  261,
   40,  263,  272,  277,  266,  267,  268,  277,  274,  256,
  272,  262,  262,   59,  261,  277,  263,  256,  125,  266,
  267,  268,  261,   41,  263,  272,   44,  266,  267,  268,
  277,   59,  256,  272,   41,   41,   41,  261,  277,  263,
  256,  261,  266,  267,  268,  261,   41,  263,  272,   44,
  266,  267,  268,  277,  274,  275,  272,  277,   41,   41,
   41,  277,  256,  257,  258,  259,  260,  261,   41,  256,
  257,  258,  259,  260,  261,  274,  275,   41,  277,   41,
  274,  275,   43,  277,   45,  270,   41,  274,  275,  274,
  277,   59,  256,  257,  258,  259,  260,  261,  123,   60,
   40,   62,   43,  261,   45,  270,   43,    0,   45,  274,
  274,  275,   43,  277,   45,  125,  274,  275,   59,  277,
  123,  274,  275,   60,  277,   62,  125,  261,    0,   60,
  261,   62,  261,  274,  275,  125,  277,  261,   41,  274,
  275,   44,  277,  274,  275,    8,  277,  163,  217,  261,
  274,  275,  217,  277,   66,    5,  261,  256,   65,  151,
  232,   87,  274,  275,   80,  277,  261,   35,   -1,  274,
  275,   -1,  277,   -1,   11,  274,  275,   -1,  277,  274,
  275,   -1,  277,   33,  274,  275,  123,  277,  256,   -1,
   27,   -1,  123,  256,   44,   -1,   -1,   47,   66,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,  274,  275,   58,  277,
  256,  274,  275,   50,  277,   -1,   -1,  125,  264,  265,
    1,    2,   90,   -1,   92,  125,   94,   77,   -1,   10,
   11,  256,   -1,   -1,   -1,   -1,   -1,   -1,  263,   -1,
   55,  266,   -1,  268,   -1,   -1,   27,  272,  116,   -1,
   -1,  125,  277,  263,   -1,   -1,  266,   -1,  268,  127,
  263,  129,   -1,  266,  125,  268,  256,  277,   -1,   50,
   -1,   -1,   -1,  263,  277,  125,  266,   -1,  268,   -1,
  125,  125,  272,   -1,   -1,   -1,   -1,  277,   -1,  104,
   -1,   -1,   -1,   -1,   -1,   -1,  257,  258,  259,  260,
  125,   82,   -1,  118,  119,  120,  174,  125,   -1,   -1,
   -1,   -1,   -1,  274,  275,  256,  277,   98,   -1,  256,
  257,  258,  259,  260,  125,  256,  257,  258,  259,  260,
   -1,   -1,   -1,  274,  275,   -1,  277,  274,  275,   -1,
  277,  122,  157,  274,  275,   -1,  277,   -1,  256,   -1,
   -1,   -1,   -1,  168,  135,  263,   -1,   -1,  266,  196,
  268,   -1,   -1,  263,  272,   -1,  266,   -1,  268,  277,
   -1,   -1,  153,  154,   -1,   -1,  244,  277,   -1,   -1,
  217,  231,  256,  256,  199,  200,  201,  202,  203,  263,
  263,  172,  266,  266,  268,  268,   -1,   -1,  272,  272,
   -1,  182,  263,  277,  277,  266,   -1,  268,   -1,   -1,
   -1,  226,  193,   -1,   -1,  196,  277,  232,  263,  263,
   -1,  266,  266,  268,  268,   -1,   -1,   -1,  209,   -1,
   82,   -1,  277,  277,   -1,   -1,  217,   -1,  263,  104,
   -1,  266,   -1,  268,   -1,  263,   98,   -1,  266,   -1,
  268,  232,  277,  118,  119,  120,   -1,   -1,   -1,  277,
   -1,   -1,  263,   -1,   -1,  266,   -1,  268,   -1,   -1,
  122,   -1,   -1,   -1,   -1,   -1,  277,   -1,   -1,   -1,
   -1,   -1,   -1,  135,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,  157,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,  153,  154,  168,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
  172,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
  182,   -1,   -1,   -1,  199,  200,  201,  202,  203,   -1,
   -1,  193,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,  209,   -1,   -1,
   -1,  226,   -1,   -1,   -1,   -1,   -1,  232,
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

//#line 278 "grammar4.y"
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
            polacaInversa.add(functionName.toString());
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
        System.out.println("Elimine el simbolo: " + formalParameter.getLexeme() + st.existSymbol(formalParameter.getLexeme()));
        //ahora debo agregarlo a la tabla de simbolos, ya tengo el ambito dado el scope, asi que hago lo que tengo que hacer
        String latestScope = pilaExec.peek(); //obtengo el ultimo ambito con sus respectivos ámbitos superiores
        StringBuilder nameMangledFormalParameter =  new StringBuilder(formalParameter.getLexeme() + ":" + latestScope);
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
        Token tokenVariable = getLocalVariable(nombreVariableNameMangled.toString());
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

    //ejecutada en la regla return_stmt
    void addFunctionResult(){
        polacaInversa.add("func_result");
        polacaInversa.add(":=");
    }

    //se ejecuta cuando se hace una asignacion de parametro real a parametro formal
    void checkParameters(String parameterReal, String parameterFormal) {
        //si el parametro formal referenciado existe, lo quito de la lista para asegurar que no es referenciado mas de una vez
        //ademas verifico que el parametro real se asignable respecto del tipo de pasaje del parametro formal
        addParameterList(parameterReal, parameterFormal);
        Symbol formalParameterSymbol = st.getSymbol(parameterFormal);
        Symbol realParameterSymbol = st.getSymbol(parameterReal);
        if ( realParameterSymbol.getLexeme().equals("null") && formalParameterSymbol.getTipoPasaje().equals("cvr") ) {
            //si el parametro real que referencia al parametro formal, no es compatible con su tipo de pasaje da error
            System.out.println("Error: el parametro real que referencia al parametro formal: " + formalParameterSymbol.getLexeme() + ", no es compatible con el tipo de pasaje del mismo (cvr).");
        } else if ( !(realParameterSymbol.getLexeme().startsWith("@")) && formalParameterSymbol.getTipoPasaje().equals("lambda")) {
            //si el parametro real que referencia al parametro formal, no es compatible con su tipo de pasaje da error
            System.out.println("Error: el parametro real que referencia al parametro formal: " + formalParameterSymbol.getLexeme() + ", no es compatible con el tipo de pasaje del mismo (lambda).");
        } else if ( realParameterSymbol.getLexeme().startsWith("@") && !(formalParameterSymbol.getTipoPasaje().equals("lambda")) ) {
            //si el parametro real es una lambda pero el formal no es de tipo lambda
            System.out.println("Error: el parametro real es una función lambda que referencia al parametro formal: " + formalParameterSymbol.getLexeme() + ", el cual no es de tipo lambda.");
        } else {
            //construir codigo de polaca, i
            polacaInversa.add(formalParameterSymbol.getLexeme());
            polacaInversa.add(":=");
        }
    }

    //se ejecuta cuando se hace un llamado de funcion
    void checkFunction(Token funcion) {
        Symbol functionSymbol = checkFunctionScope(funcion);
        if (functionSymbol == null) { //si la función no está al alcance da error
            System.out.println("Error: la funcion: " + funcion.getLexeme() + " no está al alcance del ámbito: " + pilaExec.peek());
        } else {
            polacaInversa.add("call " + funcion.getLexeme());
            List<String> parametrosFormales = new ArrayList<>(functionSymbol.getParametersFunc());
            String[] pairs = parameterList.toString().split(";");
            for (String pair : pairs) {
                if (!pair.isEmpty()) { // último split queda vacío
                    String[] parts = pair.split("\\."); // ["a", "x"]
                    String real = parts[0];
                    String formal = parts[1];
                    if (!parametrosFormales.remove(formal)) {
                        //si el parametro formal referenciado no existe en la función entonces da error
                        System.out.println("Error: el parametro formal: " + formal + " no es parte de la funcion: " + funcion.getLexeme() + " o es referenciado por más de un parametro real.");
                    } else {
                        //preguntar si es cvr, si es cvr, hacer asignacion de vuelta.
                        Symbol paramFormal =  st.getSymbol(formal);
                        if (paramFormal.getTipoPasaje().equals("cvr")){
                            polacaInversa.add(formal);
                            polacaInversa.add(real);
                            polacaInversa.add(":=");
                        }
                    }
                }
            }
            if (!parametrosFormales.isEmpty()) {
                System.out.println("Error: se pasaron menos parametros reales de la cantidad de parametros formales que tiene la función");
            } else {
                //esta bien
                polacaInversa.add("func_result"); //se agrega solo el nombre, porque puede ser usado en una asignacion o como parte de una expresion.
            }
        }
    }

    //esta funcion se ejecuta cuando tenemos el return de una funcion (HACER DE NUEVO)
    void saveReturnValueOfFunction(Token expr){
        //debo guardar el valor de retorno de la expresion, si es una variable prefijada o una variable normal (ya en teoria se chequea q este al alcance en niveles inferiores de reglas), debo agregarlo asi nomas. Si es expr compuesta, debo guardarme el valor de esa expresion de alguna manera.
        if (expr.getLexeme() != null){
            //es una variable prefijada o variable sin prefijar, simplemente me guardo el lexema en returnValue
            returnValue = expr.getLexeme();
        } else {
            //
        }
    }

    //es invocada por la funcion checkFunction y se ejecuta al hacer un llamado de funcion
    Symbol checkFunctionScope(Token funcion) {
        StringBuilder funcionAlAlcance = new StringBuilder(funcion.getLexeme());
        String latestScope = pilaExec.peek(); //obtengo el ultimo ambito con sus respectivos ámbitos superiores
        String[] parts = latestScope.split(":"); //divido por partes los ambitos
        Symbol funcionObtenida;
        //ciclo por los ambitos superiores del scope actual para ver si la función esta al alcance
        for(int i=0; i<parts.length; i++){
            funcionAlAlcance.append(parts[i]);
            funcionObtenida = st.getSymbol(funcionAlAlcance.toString());
            if (funcionObtenida != null){ //la funcion esta dentro del ambito alcanzable
                return funcionObtenida;
            }
        }
        //si llego hasta significa que la función que se queria llamar no estaba al alcance
        return null;
    }

    //funcion que se ejecuta al asignar un parametro real a un parametro formal
    void addParameterList(String parametroReal, String parametroFormal) {
        //uso el string parameterList para tener los parametros con el formato: parametroReal1.parametroFormal1;parametroReal2.parametroFormal2; etc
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
                System.out.println("Warning: la asignación múltiple posee más variables dónde asignar que constantes asignables, se asignará 0 a las variables paraa las que no haya constantes definidas.");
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
    Token getLocalVariable(String variable){
        if (st.existSymbol(variable)){
            return new Token(0, variable, true, 0);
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
    Token getVariable(String variable, boolean isPrefixed){
        System.out.println("al get llega: " + variable);
        Token varNameMangled;
        if (isPrefixed){
            varNameMangled = getVariableAtScopePrefixed(variable);
        } else {
            varNameMangled = getLocalVariable(variable);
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
        String parameterName = parametro.getLexeme();
        String latestScope =  pilaExec.peek(); //obtengo el ultimo ambito con sus respectivos ámbitos superiores
        st.getSymbol(latestScope).addParameter(parameterName); //agrego el parametro a la lista de parametros formales de la funcion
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

    //utilizado para renombrar lambdas y separar lambdas en la polaca
    String renameLambda(){
        //ingreso en la polaca la etiqueta
        StringBuilder lambdaName = new StringBuilder("@LAMBDA" + currentLambdaCounter);
        currentLambdaCounter++;
        currentLambdaName = lambdaName.toString();
        polacaInversa.add(currentLambdaName);
        return currentLambdaName;
    }

    //agrego etiqueta de finalizacion de lambda
    void addFinishLabelToLambdaDecl(){
        polacaInversa.add("END " + currentLambdaName);
    }
//#line 1252 "Parser.java"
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
//#line 15 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": inicio de programa");}
break;
case 2:
//#line 16 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": Error: falta de identificador de programa");}
break;
case 3:
//#line 17 "grammar4.y"
{System.out.println("Linea " + (((Token)val_peek(2).obj).getNumberLine()+1) + ": Error: falta de llave de inicio de programa");}
break;
case 4:
//#line 18 "grammar4.y"
{System.out.println("Linea " + (((Token)val_peek(0).obj).getNumberLine()+1) + ": Error: falta de llave de cierre de programa");}
break;
case 5:
//#line 19 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de ambos delimitadores de programa");}
break;
case 10:
//#line 28 "grammar4.y"
{System.out.println("Error en la sintaxis de la sentencia. Sincronizo con token ';' en linea: " + ((Token)val_peek(0).obj).getNumberLine());}
break;
case 13:
//#line 35 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": declaracion de variable/s"); restartLvarList();}
break;
case 14:
//#line 38 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": declaracion de funcion");}
break;
case 15:
//#line 41 "grammar4.y"
{addScopeToStack((Token)val_peek(0).obj, lexer.getLineNumber());}
break;
case 16:
//#line 42 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de identificador de funcion");}
break;
case 17:
//#line 45 "grammar4.y"
{deleteScopeFromStack();}
break;
case 20:
//#line 53 "grammar4.y"
{addFormalParameter((Token)val_peek(0).obj);}
break;
case 21:
//#line 54 "grammar4.y"
{addFormalParameter((Token)val_peek(0).obj);}
break;
case 22:
//#line 55 "grammar4.y"
{addFormalParameter((Token)val_peek(0).obj);}
break;
case 23:
//#line 56 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de tipo de parametro formal");}
break;
case 24:
//#line 59 "grammar4.y"
{addDefaultFormalParameter(((Token)val_peek(0).obj), "def"); yyval = val_peek(0);}
break;
case 25:
//#line 60 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal");}
break;
case 26:
//#line 63 "grammar4.y"
{changeParameterSemantic(((Token)val_peek(0).obj));}
break;
case 27:
//#line 66 "grammar4.y"
{addDefaultFormalParameter(((Token)val_peek(0).obj), "lambda"); yyval = val_peek(0);}
break;
case 28:
//#line 67 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal lambda");}
break;
case 35:
//#line 82 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia return");}
break;
case 36:
//#line 83 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia return");}
break;
case 45:
//#line 98 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine()  + ": sentencia de asignacion"); addAssignmentOperation( getVariable( ((Token)val_peek(3).obj).getLexeme(), false) );}
break;
case 46:
//#line 99 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine()  + ": sentencia de asignacion"); addAssignmentOperation( getVariable( ((Token)val_peek(3).obj).getLexeme(), true) );}
break;
case 47:
//#line 100 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
break;
case 48:
//#line 101 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
break;
case 49:
//#line 104 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": sentencia de asignacion multiple"); checkMassign(); restartLvarList(); restartLconstList();}
break;
case 50:
//#line 105 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine()  + ": Error: falta de ';' en sentencia multiple_assign");}
break;
case 51:
//#line 108 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": sentencia de IF");}
break;
case 52:
//#line 111 "grammar4.y"
{thirdPartOfIf();}
break;
case 54:
//#line 113 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF sin rama ELSE");}
break;
case 55:
//#line 114 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF con rama ELSE");}
break;
case 56:
//#line 115 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF con rama ELSE");}
break;
case 57:
//#line 116 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF sin rama ELSE");}
break;
case 58:
//#line 117 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en uno o ambos cuerpos de IF");}
break;
case 59:
//#line 120 "grammar4.y"
{secondPartOfIf();}
break;
case 60:
//#line 121 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de cuerpo en rama de IF");}
break;
case 61:
//#line 122 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en cuerpo THEN de IF");}
break;
case 62:
//#line 125 "grammar4.y"
{thirdPartOfIf();}
break;
case 63:
//#line 126 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de cuerpo en rama de IF");}
break;
case 64:
//#line 127 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en cuerpo ELSE de IF");}
break;
case 65:
//#line 130 "grammar4.y"
{firstPartOfIf();}
break;
case 66:
//#line 131 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de inicio en condicion de IF");}
break;
case 67:
//#line 132 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de cierre en condicion de IF");}
break;
case 68:
//#line 133 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ambos parentesis en condicion de IF");}
break;
case 69:
//#line 134 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en condicion de if");}
break;
case 70:
//#line 135 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de inicio y de operador en condicion de if");}
break;
case 71:
//#line 136 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de cierre y de operador en condicion de if");}
break;
case 72:
//#line 137 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ambos parentesis y de operador en condicion de if");}
break;
case 73:
//#line 138 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en la condición de IF");}
break;
case 74:
//#line 141 "grammar4.y"
{assignComparator((Token)val_peek(0).obj);}
break;
case 75:
//#line 142 "grammar4.y"
{assignComparator((Token)val_peek(0).obj);}
break;
case 76:
//#line 143 "grammar4.y"
{assignComparator((Token)val_peek(0).obj);}
break;
case 77:
//#line 144 "grammar4.y"
{assignComparator((Token)val_peek(0).obj);}
break;
case 78:
//#line 145 "grammar4.y"
{ operadorComparacion = ">" ;}
break;
case 79:
//#line 146 "grammar4.y"
{ operadorComparacion = "<" ;}
break;
case 80:
//#line 149 "grammar4.y"
{manageNameMangling((Token)val_peek(0).obj); addLvarList(getVariable( ((Token)val_peek(0).obj).getLexeme(), false ), false);}
break;
case 81:
//#line 150 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre variables en declaracion de variables");}
break;
case 82:
//#line 151 "grammar4.y"
{manageNameMangling((Token)val_peek(0).obj); addLvarList( getVariable( ((Token)val_peek(0).obj).getLexeme(), false), true);}
break;
case 83:
//#line 154 "grammar4.y"
{ addLconstList((Token)val_peek(0).obj, false); }
break;
case 84:
//#line 155 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre constantes en declaracion de constantes");}
break;
case 85:
//#line 156 "grammar4.y"
{addLconstList((Token)val_peek(0).obj, true); }
break;
case 86:
//#line 159 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion");}
break;
case 87:
//#line 160 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ';' en sentencia de llamado a funcion");}
break;
case 88:
//#line 163 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": llamado a funcion");}
break;
case 89:
//#line 163 "grammar4.y"
{checkFunction((Token)val_peek(4).obj);}
break;
case 92:
//#line 170 "grammar4.y"
{checkParameters((String)val_peek(2).obj, (String)val_peek(0).obj);}
break;
case 93:
//#line 171 "grammar4.y"
{checkParameters((String)val_peek(2).obj, (String)val_peek(0).obj);}
break;
case 94:
//#line 172 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 95:
//#line 173 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 96:
//#line 176 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": definicion de funcion lambda"); yyval.obj = val_peek(1);}
break;
case 97:
//#line 179 "grammar4.y"
{ yyval.obj = renameLambda(); }
break;
case 98:
//#line 182 "grammar4.y"
{ addFinishLabelToLambdaDecl(); }
break;
case 99:
//#line 183 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de llave de inicio en declaracion de lambda");}
break;
case 100:
//#line 184 "grammar4.y"
{System.out.println("Linea " + (((Token)val_peek(1).obj).getNumberLine()) + ": Error: falta de llave de cierre en declaracion de lambda");}
break;
case 101:
//#line 185 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ambas llaves de declaracion de lambda");}
break;
case 107:
//#line 195 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion lambda");}
break;
case 108:
//#line 196 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de llamado a funcion lambda");}
break;
case 109:
//#line 199 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 110:
//#line 200 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 111:
//#line 201 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 112:
//#line 202 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 113:
//#line 203 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de argumento en sentencia de PRINT");}
break;
case 114:
//#line 206 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": sentencia de FOR");}
break;
case 116:
//#line 212 "grammar4.y"
{conditionOfFor( ((Token)val_peek(5).obj), ((Token)val_peek(3).obj), ((Token)val_peek(1).obj) );}
break;
case 117:
//#line 213 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de ambos parentesis en condicion de FOR");}
break;
case 118:
//#line 214 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de parentesis de inicio en condicion de FOR");}
break;
case 119:
//#line 215 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de parentesis de cierre en condicion de FOR");}
break;
case 120:
//#line 216 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de identificador de variable en condicion de FOR");}
break;
case 121:
//#line 217 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de FROM en condicion de FOR");}
break;
case 122:
//#line 218 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de TO en condicion de FOR");}
break;
case 123:
//#line 219 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de primera constante en condicion de FOR");}
break;
case 124:
//#line 220 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de segunda constante en condicion de FOR");}
break;
case 125:
//#line 221 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de ambas constantes en condicion de FOR");}
break;
case 126:
//#line 222 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en la condición de FOR");}
break;
case 127:
//#line 225 "grammar4.y"
{bodyOfFor();}
break;
case 128:
//#line 226 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de cuerpo de FOR");}
break;
case 129:
//#line 227 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: cuerpo de FOR");}
break;
case 130:
//#line 230 "grammar4.y"
{ yyval.obj = getVariable( ((Token)val_peek(2).obj).getLexeme() + "." + ((Token)val_peek(0).obj).getLexeme(), true); }
break;
case 131:
//#line 233 "grammar4.y"
{check_integer_const_bounds_positive( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine()); yyval.obj = (Token)val_peek(0).obj;}
break;
case 132:
//#line 234 "grammar4.y"
{yyval.obj = (Token)val_peek(0).obj;}
break;
case 133:
//#line 237 "grammar4.y"
{check_float_const_bounds( ((Token)val_peek(0).obj), ((Token)val_peek(0).obj).getNumberLine()); yyval.obj = (Token)val_peek(0).obj;}
break;
case 134:
//#line 240 "grammar4.y"
{check_integer_const_bounds_negative( ((Token)val_peek(0).obj), ((Token)val_peek(0).obj).getNumberLine()); yyval.obj = (Token)val_peek(0).obj;}
break;
case 135:
//#line 243 "grammar4.y"
{yyval.obj = null; addFactor((Token)val_peek(0).obj);}
break;
case 136:
//#line 244 "grammar4.y"
{yyval.obj = null; addFactor((Token)val_peek(0).obj);}
break;
case 137:
//#line 245 "grammar4.y"
{yyval.obj = val_peek(0);}
break;
case 138:
//#line 248 "grammar4.y"
{addOperatorToPolaca("*");}
break;
case 139:
//#line 249 "grammar4.y"
{addOperatorToPolaca("/");}
break;
case 140:
//#line 252 "grammar4.y"
{addOperatorToPolaca("+");}
break;
case 141:
//#line 253 "grammar4.y"
{addOperatorToPolaca("-");}
break;
case 142:
//#line 256 "grammar4.y"
{yyval.obj = null;}
break;
case 143:
//#line 257 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
case 145:
//#line 261 "grammar4.y"
{yyval.obj = null;}
break;
case 146:
//#line 262 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en expresion");}
break;
case 147:
//#line 263 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
case 151:
//#line 271 "grammar4.y"
{check_integer_const_bounds_positive( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine()); yyval.obj = null; addFactor(((Token)val_peek(0).obj));}
break;
case 152:
//#line 272 "grammar4.y"
{yyval.obj = null; addFactor(((Token)val_peek(0).obj));}
break;
case 153:
//#line 273 "grammar4.y"
{ yyval.obj = addVariableToPolaca( getVariable( ((Token)val_peek(0).obj).getLexeme(), false) ); }
break;
case 154:
//#line 274 "grammar4.y"
{ yyval.obj = addVariableToPolaca((Token)val_peek(0).obj); }
break;
case 155:
//#line 275 "grammar4.y"
{ yyval.obj = null;}
break;
//#line 1881 "Parser.java"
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
