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
    4,    4,    5,    6,    8,    8,    9,   10,   10,   12,
   12,   12,   12,   13,   13,   14,   15,   15,   11,   11,
   16,   16,   18,   18,   17,   17,    3,    3,    3,    3,
    3,    3,   27,   27,   22,   22,   22,   22,   23,   23,
   21,   31,   31,   31,   31,   31,   31,   31,   32,   32,
   32,   33,   33,   33,   30,   30,   30,   30,   30,   30,
   30,   30,   30,   34,   34,   34,   34,   34,   34,    7,
    7,    7,   29,   29,   29,   25,   25,   38,   37,   37,
   39,   39,   39,   39,   40,   40,   40,   40,   41,   41,
   41,   41,   41,   19,   19,   26,   26,   26,   26,   26,
   24,   43,   44,   44,   44,   44,   44,   44,   44,   44,
   44,   44,   44,   45,   45,   45,   28,   36,   36,   42,
   46,   47,   47,   47,   49,   49,   50,   50,   51,   51,
   51,   20,   20,   20,   20,   35,   35,   48,   48,   48,
   48,   48,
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
    2,    1,    3,    2,    1,    5,    4,    4,    3,    1,
    3,    3,    2,    2,    6,    5,    5,    4,    4,    4,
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
   39,   40,   41,   42,    0,    0,    0,   10,    0,  148,
  149,    0,    0,    0,    0,  151,    0,  152,  132,  133,
  141,  134,    0,    0,    0,    0,    0,    0,    0,    0,
    3,    6,   81,    0,    0,    0,   14,    0,    0,    0,
    0,    0,    2,   73,    0,    0,  131,  130,   74,   75,
   76,   77,   78,   79,  138,  137,    0,    0,  147,    0,
    0,    0,   51,    0,  135,  136,    0,    0,    0,    0,
   13,    0,    0,    0,    0,   90,    0,  127,    1,   80,
  128,    0,    0,   85,  129,    0,    0,    0,   23,    0,
   19,   20,   21,   22,    0,  123,    0,    0,    0,    0,
    0,  111,    0,    0,    0,    0,   71,    0,  144,    0,
   61,   60,   44,    0,    0,    0,    0,   54,  140,  139,
    0,  110,    0,    0,    0,   45,    0,    0,    0,    0,
    0,   49,    0,   84,   27,   24,   26,    0,    0,    0,
   46,    0,    0,    0,    0,  126,  125,    0,   88,    0,
   69,   67,  146,   59,   43,   58,    0,    0,    0,   52,
  107,  106,   47,    0,   91,   86,   89,   92,   83,    0,
   18,   48,    0,    0,    0,    0,    0,  124,   65,   64,
   63,    0,    0,   55,    0,    0,    0,    0,   33,    0,
    0,   30,   32,   34,    0,    0,    0,  122,    0,    0,
    0,    0,   62,   53,    0,   97,    0,    0,   17,   29,
   31,  104,  115,  117,  120,  121,    0,  119,  118,   95,
    0,    0,    0,    0,    0,    0,    0,    0,  113,    0,
  103,   99,  100,  101,  102,   35,
};
final static short yydgoto[] = {                          3,
   11,   12,   13,   14,   15,   16,   17,   18,   57,  110,
  210,  111,  112,  113,  114,  211,  212,  213,  214,   94,
   19,   20,   21,   22,   23,   24,  134,   36,  103,   37,
   83,   84,  179,   77,  144,  104,   95,   38,   96,   97,
  215,   39,   26,   62,  122,   40,   41,   42,  128,   80,
   43,
};
final static short yysindex[] = {                      -115,
  255,  491,    0,  -20,  -40,    6,    0, -221,   20,  491,
  278,    0,    0,    0,    0,    0,  -31,   45,    0,    0,
    0,    0,    0,    0, -173,  -38,  368,    0,  -32,    0,
    0,   25,  181, -163,  310,    0, -116,    0,    0,    0,
    0,    0,   28,  -16,    0,  -21,  181,  -34, -209,  381,
    0,    0,    0, -180,  -19, -167,    0,  181,  -22, -170,
 -229, -109,    0,    0,  -34,  310,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  181,   67,    0,  203,
  -18,  204,    0,  238,    0,    0,  208,   75,   64,   72,
    0,  172, -144,  176,   13,    0, -131,    0,    0,    0,
    0, -139,    5,    0,    0, -136, -124, -144,    0,   36,
    0,    0,    0,    0,  330,    0,  -19,  -19,  -42,   49,
  388,    0,  101,  181,   91,  118,    0, -187,    0,   28,
    0,    0,    0,  403,   63,  -88,  132,    0,    0,    0,
  138,    0,  144,   28,  146,    0,  158,  -65,  155,  -34,
  -53,    0,  -19,    0,    0,    0,    0,   99, -167,  170,
    0,   14,   19,   86,   35,    0,    0,  422,    0,  130,
    0,    0,    0,    0,    0,    0,  111,  447,  -55,    0,
    0,    0,    0,  263,    0,    0,    0,    0,    0, -194,
    0,    0,  -19,  -19,  -24,  106,  -19,    0,    0,    0,
    0,  455,  212,    0, -182,  463,  254,   21,    0,  177,
 -194,    0,    0,    0,  247,  266,  276,    0,  279,   -8,
  289,  290,    0,    0,  476,    0,  181,  -30,    0,    0,
    0,    0,    0,    0,    0,    0,  298,    0,    0,    0,
  136,    0,  307,  124,  309,  316,  321,    0,    0,  312,
    0,    0,    0,    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,  329,   -3,    0,
  391,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,   77,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,   84,    0,  -28,    0,    0,    0,    0,  397,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  334,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    1,    0,    0,  152,  154,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  340,  -80,    0,    0,    0,  107,
    0,    0,    0,    0,    0,    0,    9,    0,    0,    0,
   24,    0,   32,  -23,    0,    0,    0,  179,   47,    0,
  184,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  -78,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,   55,    0,    0,  137,    0,   -3,    0,    0,
    0,    0,    0,    0,  286,  -72,    0,    0,    0,    0,
    0,    0,    0,    0,  145,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  -70,    0,    0,    0,
    0,   51,  140,  147,  159,    0,  166,  113,    0,  274,
    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
   42,   52,  568,    0,    0,    0,  401,    0,    0,    0,
    0,  253,  -66,    0,    0,    0,  205,  207,    0,  421,
    0,    0,    0,    0,    0,    0, -102,  489,    0,    0,
    0,    0,    0,  353,   -7,  616,  358,    0,  275,    0,
    0,  202,    0,    0,    0,  510,  344,  394,   -9,    0,
  352,
};
final static int YYTABLESIZE=844;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         33,
   50,   61,  102,  204,   34,   93,   82,    2,   57,   93,
   34,   15,   54,  121,   34,   82,  218,  143,  168,  143,
  102,  143,   54,  109,   89,  102,  147,   78,   34,   55,
   82,  108,  236,   87,  178,  143,  102,   91,   28,  118,
   82,  157,   68,   27,   66,   44,   87,  119,  153,  102,
  114,   50,  116,  149,   56,   45,  150,   82,  125,   48,
  228,    4,   52,  152,   65,   49,   49,   98,    5,   85,
   49,    6,  207,    7,   86,  202,  158,    8,   52,  159,
    5,  206,  208,    6,   56,    7,   30,   31,   58,   32,
   64,  128,  148,  148,    9,  148,  100,  148,  117,  143,
  116,   52,  225,  106,  107,  108,  131,  127,   85,  109,
   67,   68,  143,   86,   76,  141,   75,  150,  150,  150,
   87,  150,  142,  150,  145,   50,  145,  107,  145,  151,
  102,  171,   85,   57,   67,  150,  150,   86,  150,   81,
  155,  169,  145,  145,  150,  145,  120,  142,  109,  142,
  102,  142,  156,  129,  133,  133,  108,  133,  172,  133,
   76,    1,   75,   65,  252,  142,  142,  177,  142,   49,
  199,   87,   76,  166,   75,   68,  250,   66,   76,   56,
   75,  149,  149,  114,  149,  116,  149,  176,  150,  150,
  180,  150,   28,  150,   25,   28,  181,   25,  184,  150,
  151,  151,  182,  151,  183,  151,  145,  132,  132,  203,
  132,  185,  132,  186,   76,   29,   75,   59,   76,   93,
   75,  190,   93,  188,   94,   34,  164,   94,  192,  142,
  146,  101,  143,   30,   31,  200,   32,  143,   60,   30,
   31,  209,   32,  242,  243,   53,  244,   34,   82,  101,
  143,  143,   34,  143,  101,   53,   50,   30,   31,   88,
   32,   50,  209,   50,   57,  101,   50,   50,   50,   57,
  224,   57,   50,   82,   57,   57,   57,   50,  101,  109,
   57,   47,   47,  193,  109,   57,  109,  108,  194,  109,
  109,  109,  108,  227,  108,  109,  138,  108,  108,  108,
  109,  229,   87,  108,  197,  232,  233,   87,  108,   87,
   56,  148,   87,   87,   87,   56,  234,   56,   87,  235,
   56,   56,   56,   87,  148,  148,   56,  148,  132,  238,
  239,   56,  150,  150,  150,  150,  150,  150,  249,  145,
  145,  145,  145,  145,  145,   30,   31,  251,   32,  253,
  150,  150,   76,  150,   75,  195,  254,  145,  145,  101,
  145,  255,  142,  142,  142,  142,  142,  142,   16,   74,
  256,   73,   76,  133,   75,  220,  143,   10,  143,  101,
  142,  142,  143,  142,  143,  205,  133,  133,  161,  133,
    5,   30,   31,  143,   32,  143,    4,   98,   36,  143,
  149,  143,   51,   30,   31,   96,   32,  150,   46,   30,
   31,  191,   32,  149,  149,  230,  149,  231,  124,  151,
  150,  150,  123,  150,  187,   35,  132,  145,   79,  247,
  140,  130,  151,  151,    0,  151,  148,    0,    0,  132,
  132,    0,  132,    0,    0,   30,   31,    0,   32,   30,
   31,    0,   32,   66,   30,   31,   72,   32,  129,   79,
    0,    0,   70,  139,   90,    0,    5,   92,    0,    6,
    0,    7,    0,    0,    0,    0,   30,   31,  115,   32,
    9,   30,   31,   79,   32,   79,    0,   79,    0,   25,
   25,    0,   63,  135,    0,    0,    0,  126,   25,   25,
    0,  136,  137,    0,    0,   99,    0,    0,   79,    0,
    4,    0,  167,    0,    0,   25,    0,    5,    0,   79,
    6,  173,    7,    0,    0,    5,    8,  174,    6,    0,
    7,    9,    0,    4,    0,    0,    0,    0,   25,    9,
    5,  105,    0,    6,  170,    7,  198,    0,  105,    8,
    0,  105,  105,  105,    9,    0,    0,  105,    0,    0,
    0,    0,  105,   79,  105,    0,   69,   70,   71,   72,
   25,  201,    0,    0,    0,    0,    0,    0,    0,  223,
    0,    0,    0,   30,   31,  160,   32,  226,    0,   72,
  143,  143,  143,  143,    0,   70,  143,  143,  143,  143,
  240,    0,    0,   30,   31,    0,   32,  143,  143,   25,
  143,    0,  105,  143,  143,    0,  143,    0,    0,    0,
    0,    0,   25,    4,    0,    0,  105,  105,  105,    0,
    5,    0,    0,    6,   79,    7,    4,    0,    0,    8,
    0,    0,    0,    5,    9,    0,    6,  241,    7,  133,
    5,    0,    8,    6,    0,    7,   25,    9,    0,    0,
    0,    0,  105,    0,    9,    5,   25,    0,    6,    0,
    7,    0,   25,  105,    0,    0,    0,    0,   25,    9,
    0,    0,    0,    0,    5,    0,    0,    6,  133,    7,
   25,    0,    0,   25,   25,    0,    0,    0,    9,   25,
    0,  175,  105,  105,  105,  105,  105,    0,    0,    5,
    0,    0,    6,   25,    7,    0,  245,    5,  154,    0,
    6,    0,    7,    9,    0,    5,    0,    0,    6,  105,
    7,    9,  162,  163,  165,  175,    0,  248,    5,    9,
    0,    6,    0,    7,    0,  133,    4,    0,    0,    0,
    0,  133,    9,    5,    0,    0,    6,    0,    7,    0,
    0,    0,    8,    0,    0,    0,    0,    9,  189,  175,
    0,    0,  133,  175,    0,    0,    0,    0,    0,  196,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  175,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  216,  217,
  219,  221,  222,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  237,    0,    0,    0,    0,
    0,    0,    0,  246,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         40,
    0,   40,   45,   59,   45,   40,  123,  123,    0,   40,
   45,   40,   44,  123,   45,   44,   41,   41,  121,   43,
   45,   45,   44,    0,   41,   45,   93,   35,   45,   61,
   59,    0,   41,   43,  123,   59,   45,   59,   59,  269,
   44,  108,  123,    2,  123,   40,    0,  277,   44,   45,
  123,   10,  123,   41,    0,  277,   44,   61,   66,   40,
   40,  256,   11,   59,   40,   46,   46,  277,  263,   42,
   46,  266,  267,  268,   47,  178,   41,  272,   27,   44,
  263,  184,  277,  266,   40,  268,  274,  275,  262,  277,
  123,   41,   42,   43,  277,   45,  277,   47,  269,  123,
  123,   50,  205,  271,  272,  273,  125,   41,   42,  277,
  274,  275,   41,   47,   43,   41,   45,   41,   42,   43,
  130,   45,   59,   47,   41,  125,   43,  272,   45,  261,
   45,   41,   42,  125,  274,   59,   60,   47,   62,  256,
  277,   41,   59,   60,   44,   62,  256,   41,  125,   43,
   45,   45,  277,   41,   42,   43,  125,   45,   41,   47,
   43,  277,   45,   40,   41,   59,   60,  256,   62,   46,
   41,  125,   43,  125,   45,  256,   41,  256,   43,  125,
   45,   42,   43,  256,   45,  256,   47,  125,   42,   43,
   59,   45,   41,   47,   41,   44,   59,   44,   41,  123,
   42,   43,   59,   45,   59,   47,  123,   42,   43,  265,
   45,  277,   47,   59,   43,  256,   45,  256,   43,   41,
   45,  123,   44,  277,   41,   45,  269,   44,   59,  123,
   59,  274,  256,  274,  275,  125,  277,  261,  277,  274,
  275,  190,  277,  274,  275,  277,  277,   45,  277,  274,
  274,  275,   45,  277,  274,  277,  256,  274,  275,  276,
  277,  261,  211,  263,  256,  274,  266,  267,  268,  261,
   59,  263,  272,  277,  266,  267,  268,  277,  274,  256,
  272,  262,  262,  270,  261,  277,  263,  256,  270,  266,
  267,  268,  261,   40,  263,  272,   59,  266,  267,  268,
  277,  125,  256,  272,  270,   59,   41,  261,  277,  263,
  256,  261,  266,  267,  268,  261,   41,  263,  272,   41,
  266,  267,  268,  277,  274,  275,  272,  277,  125,   41,
   41,  277,  256,  257,  258,  259,  260,  261,   41,  256,
  257,  258,  259,  260,  261,  274,  275,   41,  277,   41,
  274,  275,   43,  277,   45,  270,   41,  274,  275,  274,
  277,   41,  256,  257,  258,  259,  260,  261,   40,   60,
   59,   62,   43,  261,   45,  270,   43,  123,   45,  274,
  274,  275,   43,  277,   45,  123,  274,  275,   59,  277,
    0,  274,  275,   60,  277,   62,    0,  261,  125,   60,
  261,   62,  125,  274,  275,  261,  277,  261,    8,  274,
  275,  159,  277,  274,  275,  211,  277,  211,   66,  261,
  274,  275,   65,  277,  150,    5,  261,  256,   35,  228,
   87,   80,  274,  275,   -1,  277,  261,   -1,   -1,  274,
  275,   -1,  277,   -1,   -1,  274,  275,   -1,  277,  274,
  275,   -1,  277,   33,  274,  275,  123,  277,  256,   66,
   -1,   -1,  123,  256,   44,   -1,  263,   47,   -1,  266,
   -1,  268,   -1,   -1,   -1,   -1,  274,  275,   58,  277,
  277,  274,  275,   90,  277,   92,   -1,   94,   -1,    1,
    2,   -1,  125,  256,   -1,   -1,   -1,   77,   10,   11,
   -1,  264,  265,   -1,   -1,  125,   -1,   -1,  115,   -1,
  256,   -1,  125,   -1,   -1,   27,   -1,  263,   -1,  126,
  266,  128,  268,   -1,   -1,  263,  272,  125,  266,   -1,
  268,  277,   -1,  256,   -1,   -1,   -1,   -1,   50,  277,
  263,  256,   -1,  266,  124,  268,  125,   -1,  263,  272,
   -1,  266,  267,  268,  277,   -1,   -1,  272,   -1,   -1,
   -1,   -1,  277,  170,   55,   -1,  257,  258,  259,  260,
   82,  125,   -1,   -1,   -1,   -1,   -1,   -1,   -1,  125,
   -1,   -1,   -1,  274,  275,  256,  277,  125,   -1,  256,
  257,  258,  259,  260,   -1,  256,  257,  258,  259,  260,
  125,   -1,   -1,  274,  275,   -1,  277,  274,  275,  121,
  277,   -1,  103,  274,  275,   -1,  277,   -1,   -1,   -1,
   -1,   -1,  134,  256,   -1,   -1,  117,  118,  119,   -1,
  263,   -1,   -1,  266,  241,  268,  256,   -1,   -1,  272,
   -1,   -1,   -1,  263,  277,   -1,  266,  227,  268,   82,
  263,   -1,  272,  266,   -1,  268,  168,  277,   -1,   -1,
   -1,   -1,  153,   -1,  277,  263,  178,   -1,  266,   -1,
  268,   -1,  184,  164,   -1,   -1,   -1,   -1,  190,  277,
   -1,   -1,   -1,   -1,  263,   -1,   -1,  266,  121,  268,
  202,   -1,   -1,  205,  206,   -1,   -1,   -1,  277,  211,
   -1,  134,  193,  194,  195,  196,  197,   -1,   -1,  263,
   -1,   -1,  266,  225,  268,   -1,  228,  263,  103,   -1,
  266,   -1,  268,  277,   -1,  263,   -1,   -1,  266,  220,
  268,  277,  117,  118,  119,  168,   -1,  228,  263,  277,
   -1,  266,   -1,  268,   -1,  178,  256,   -1,   -1,   -1,
   -1,  184,  277,  263,   -1,   -1,  266,   -1,  268,   -1,
   -1,   -1,  272,   -1,   -1,   -1,   -1,  277,  153,  202,
   -1,   -1,  205,  206,   -1,   -1,   -1,   -1,   -1,  164,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,  225,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,  193,  194,
  195,  196,  197,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,  220,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,  228,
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

//#line 268 "grammar4.y"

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
//#line 757 "Parser.java"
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
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": declaracion de funcion");}
break;
case 16:
//#line 38 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de identificador de funcion");}
break;
case 23:
//#line 52 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de tipo de parametro formal");}
break;
case 25:
//#line 56 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal");}
break;
case 28:
//#line 63 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de identificador de parametro formal lambda");}
break;
case 35:
//#line 78 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia return");}
break;
case 36:
//#line 79 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia return");}
break;
case 45:
//#line 94 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine()  + ": sentencia de asignacion");}
break;
case 46:
//#line 95 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine()  + ": sentencia de asignacion");}
break;
case 47:
//#line 96 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
break;
case 48:
//#line 97 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
break;
case 49:
//#line 100 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": sentencia de asignacion multiple");}
break;
case 50:
//#line 101 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine()  + ": Error: falta de ';' en sentencia multiple_assign");}
break;
case 51:
//#line 104 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": sentencia de IF");}
break;
case 54:
//#line 109 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF sin rama ELSE");}
break;
case 55:
//#line 110 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ENDIF en IF con rama ELSE");}
break;
case 56:
//#line 111 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF con rama ELSE");}
break;
case 57:
//#line 112 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(0).obj).getNumberLine() + ": Error: falta de ';' en IF sin rama ELSE");}
break;
case 58:
//#line 113 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en uno o ambos cuerpos de IF");}
break;
case 60:
//#line 117 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de cuerpo en rama de IF");}
break;
case 61:
//#line 118 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en cuerpo THEN de IF");}
break;
case 63:
//#line 122 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de cuerpo en rama de IF");}
break;
case 64:
//#line 123 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en cuerpo ELSE de IF");}
break;
case 66:
//#line 127 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de inicio en condicion de IF");}
break;
case 67:
//#line 128 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de cierre en condicion de IF");}
break;
case 68:
//#line 129 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ambos parentesis en condicion de IF");}
break;
case 69:
//#line 130 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en condicion de if");}
break;
case 70:
//#line 131 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de inicio y de operador en condicion de if");}
break;
case 71:
//#line 132 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parentesis de cierre y de operador en condicion de if");}
break;
case 72:
//#line 133 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ambos parentesis y de operador en condicion de if");}
break;
case 73:
//#line 134 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en la condición de IF");}
break;
case 81:
//#line 146 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre variables en declaracion de variables");}
break;
case 84:
//#line 151 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre constantes en declaracion de constantes");}
break;
case 86:
//#line 155 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion");}
break;
case 87:
//#line 156 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ';' en sentencia de llamado a funcion");}
break;
case 88:
//#line 159 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": llamado a funcion");}
break;
case 93:
//#line 168 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 94:
//#line 169 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de parametro formal correspondiente a parametro real");}
break;
case 95:
//#line 172 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": definicion de funcion lambda");}
break;
case 96:
//#line 173 "grammar4.y"
{System.out.println("Linea " + (((Token)val_peek(0).obj).getNumberLine()+1) + ": Error: falta de llave de cierre en declaracion de lambda");}
break;
case 97:
//#line 174 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(4).obj).getNumberLine() + ": Error: falta de llave de inicio en declaracion de lambda");}
break;
case 98:
//#line 175 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": Error: falta de ambas llaves de declaracion de lambda");}
break;
case 104:
//#line 185 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion lambda");}
break;
case 105:
//#line 186 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de llamado a funcion lambda");}
break;
case 106:
//#line 189 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 107:
//#line 190 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 108:
//#line 191 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 109:
//#line 192 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 110:
//#line 193 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de argumento en sentencia de PRINT");}
break;
case 111:
//#line 196 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine() + ": sentencia de FOR*");}
break;
case 114:
//#line 203 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de ambos parentesis en condicion de FOR");}
break;
case 115:
//#line 204 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de parentesis de inicio en condicion de FOR");}
break;
case 116:
//#line 205 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de parentesis de cierre en condicion de FOR");}
break;
case 117:
//#line 206 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de identificador de variable en condicion de FOR");}
break;
case 118:
//#line 207 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de FROM en condicion de FOR");}
break;
case 119:
//#line 208 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de TO en condicion de FOR");}
break;
case 120:
//#line 209 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de primera constante en condicion de FOR");}
break;
case 121:
//#line 210 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de segunda constante en condicion de FOR");}
break;
case 122:
//#line 211 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": falta de ambas constantes en condicion de FOR");}
break;
case 123:
//#line 212 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: en la condición de FOR");}
break;
case 125:
//#line 216 "grammar4.y"
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de cuerpo de FOR");}
break;
case 126:
//#line 217 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: cuerpo de FOR");}
break;
case 128:
//#line 223 "grammar4.y"
{check_integer_const_bounds_positive( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 130:
//#line 227 "grammar4.y"
{check_float_const_bounds( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 131:
//#line 230 "grammar4.y"
{check_integer_const_bounds_negative( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 140:
//#line 247 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
case 143:
//#line 252 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en expresion");}
break;
case 144:
//#line 253 "grammar4.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
case 148:
//#line 261 "grammar4.y"
{check_integer_const_bounds_positive( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
//#line 1210 "Parser.java"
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
