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
   33,   32,   32,   34,   34,   34,   34,   35,   35,   35,
   35,   36,   36,   36,   36,   36,   17,   17,   24,   24,
   24,   24,   24,   22,   22,   22,   22,   22,   22,   22,
   22,   22,   22,   22,   26,   31,   31,   37,   38,   39,
   39,   39,   41,   41,   42,   42,   43,   43,   43,   18,
   18,   18,   18,   30,   30,   40,   40,   40,   40,   40,
};
final static short yylen[] = {                            2,
    4,    3,    3,    3,    2,    2,    1,    1,    1,    1,
    1,    3,    3,    8,    7,    3,    1,    1,    1,    1,
    1,    2,    1,    2,    2,    1,    2,    1,    2,    1,
    1,    1,    5,    4,    1,    1,    1,    1,    1,    1,
    2,    1,    4,    4,    4,    4,    4,    3,   13,    9,
   12,   11,   12,   12,   12,   12,   12,    8,   11,    7,
    8,    8,    8,    8,    3,    2,    1,    1,    1,    1,
    1,    1,    3,    2,    1,    3,    2,    1,    5,    4,
    4,    3,    1,    3,    3,    2,    2,    6,    5,    5,
    4,    4,    4,    4,    4,    4,    2,    1,    5,    5,
    4,    4,    4,   11,    9,   10,   10,   10,   10,   10,
   10,   10,   10,    9,    3,    1,    1,    2,    2,    1,
    1,    1,    1,    1,    1,    1,    3,    3,    1,    3,
    2,    3,    1,    3,    1,    1,    1,    1,    1,    1,
};
final static short yydefred[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    7,    8,    9,   10,   11,    0,   35,   36,   37,   38,
   39,   40,    0,    0,  136,  137,    0,    0,    0,    0,
  139,    0,  140,  120,  121,  129,  122,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    3,    6,
   74,    0,    0,    0,    2,    0,    0,  119,  118,   67,
   68,   69,   70,   71,   72,  126,  125,    0,    0,  135,
    0,    0,    0,  123,  124,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   21,    0,   17,   18,
   19,   20,   13,   12,    0,    0,    0,    0,   83,    0,
  115,    1,   73,  116,    0,    0,   78,  117,    0,    0,
    0,    0,    0,    0,  132,    0,   42,    0,    0,  128,
  127,    0,  103,    0,    0,    0,    0,    0,    0,    0,
   25,   22,   24,    0,    0,   45,   43,    0,    0,    0,
    0,    0,   47,    0,   77,   46,   44,   81,    0,    0,
  134,    0,   41,    0,  100,   99,    0,    0,    0,    0,
    0,    0,    0,   16,    0,   84,   79,   82,   85,   76,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   31,    0,    0,   28,
   30,   32,    0,    0,    0,    0,    0,    0,    0,    0,
    0,   60,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   15,   27,   29,   97,
    0,   90,    0,   61,    0,   64,    0,    0,   63,    0,
    0,   62,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,   14,    0,    0,    0,    0,    0,    0,    0,
    0,   88,    0,    0,    0,    0,   50,    0,    0,  105,
    0,    0,  114,    0,    0,    0,    0,    0,    0,    0,
   96,   92,   93,   94,   95,    0,    0,    0,    0,    0,
    0,    0,  107,  109,  112,  113,  106,  108,    0,  111,
  110,   33,    0,   59,    0,    0,    0,   52,    0,  104,
   53,   56,   57,    0,   55,   54,   49,
};
final static short yydgoto[] = {                          3,
   10,   11,  117,   13,   14,   15,   16,   88,  188,   89,
   90,   91,   92,  189,  190,  191,  192,   97,   17,   18,
   19,   20,   21,   22,  118,   23,  106,   32,   68,  125,
  107,   98,   33,   99,  100,  193,   34,  108,   36,   37,
   76,   71,   38,
};
final static short yysindex[] = {                      -109,
  295, -180,    0,  -34,  -20,  -33,  -22,   69, -180,  321,
    0,    0,    0,    0,    0,  -11,    0,    0,    0,    0,
    0,    0, -214,  350,    0,    0,   -6,  185, -185,  229,
    0,  -38,    0,    0,    0,    0,    0,   13,   77, -211,
 -264,   44, -148,  -29,  185,  -28, -179,  358,    0,    0,
    0, -174,  -18,  185,    0,  -28,  -19,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  185,   13,    0,
  217,  488,    8,    0,    0,  249,   96,   62,  159,  -18,
  -18,   63, -148, -134, -132, -120,    0,   -5,    0,    0,
    0,    0,    0,    0,  255, -120,  280,   15,    0, -105,
    0,    0,    0,    0, -114,   19,    0,    0,  260,   21,
  488,   48,  112, -195,    0,   13,    0,  389,  488,    0,
    0,  105,    0,  117,   13,  -92,  -90,   91,  -85,   50,
    0,    0,    0,   67, -148,    0,    0,  151,  -74,  172,
  -28,  -59,    0,  -18,    0,    0,    0,    0,  393,  414,
    0,  127,    0,  415,    0,    0,  -18,  -18,    1,  124,
  -18,  102, -196,    0,  314,    0,    0,    0,    0,    0,
  136,  148,  421,  114,  180,  160,  -17,  218,  147,  270,
   12,  289,  294, -196,  322,   80,    0,  244, -196,    0,
    0,    0,  312,  488,  427,  252,  318,  261,  334,   79,
  488,    0,  287,  360,  488,  299,  304,  488,  309,  315,
  -10,  316,  324,  292,  185,  -24,    0,    0,    0,    0,
  431,    0,  488,    0,  437,    0,  330,  385,    0,  453,
  488,    0,  454,  488,  488,  460,  488,  488,  488,  341,
  488,  488,    0,  166,    0,  404,   87,  416,  428,  429,
    0,    0,  472,  206,  476,  480,    0,  207,  484,    0,
  500,  504,    0,  508,  516,  520,  524,  528,  543,  418,
    0,    0,    0,    0,    0,  209,  419,  215,  219,  544,
  423,  220,    0,    0,    0,    0,    0,    0,  550,    0,
    0,    0,  436,    0,  441,  443,  -55,    0,  448,    0,
    0,    0,    0,  449,    0,    0,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    7,    0,  496,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   99,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  122,    0,    0,
    0,   43,    0,    0,    0,    0,    0,  509,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   89,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,   75,  106,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,   10,    0,    0,    0,    0,
    0,    0,   -9,    0,    0,  146,    0,    0,    0,    0,
    0,   29,    0,   41,  134,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  129,   49,
    0,  344,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    7,    0,    0,    0,    0,
    0,    0, -167,    0,  256,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  258,    0,    0,    0,    0,    0,    0,   61,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  154,  181,  191,  238,    0,  325,
  174,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  396,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,   73,    0,    0,    0,
};
final static short yygindex[] = {                         0,
   36,  406,   -1,    0,    0,    0,  503,  439,  343,  398,
  -61,    0,    0,    0,  342,  349,    0,  422,    0,    0,
    0,    0,    0,    0,  409,   -2,    0,  517,    0,  514,
  718,  491,    0,  407,    0,    0,  333,  497,  474,  384,
  -50,    0,  489,
};
final static int YYTABLESIZE=934;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         12,
   12,   31,   73,  305,   81,   28,   41,   12,   12,   48,
   29,   96,   82,    2,   52,   96,   29,   43,  114,   39,
   29,  112,   12,  206,  133,   31,  105,   31,  102,   94,
  240,   65,   52,   56,  138,  134,   31,   24,  135,   47,
  101,  179,   31,   31,   48,  105,   12,   54,   80,   53,
   75,   31,  210,   31,   74,  140,  105,   80,  141,   75,
   58,  148,  144,  105,  141,   31,    4,   75,   31,    5,
  185,    6,   51,   31,  114,    7,   31,  143,   25,   26,
  186,   27,    4,   83,   72,    5,   75,    6,   58,   59,
  162,    7,   31,  135,   31,   98,    8,  101,   98,   98,
   98,   75,  103,  111,   98,  205,   31,  105,   46,   98,
   31,   31,  239,   65,   47,   26,  153,   78,   26,  216,
  123,   29,   84,   85,   86,   47,   56,  272,   87,   66,
  119,  131,   47,  131,   48,  105,  122,  229,   31,  138,
  138,  138,  131,  138,  132,  138,   23,  153,  131,   23,
  131,   85,  153,  102,   67,  142,   66,  138,  138,   58,
  138,   12,  133,  155,  133,  101,  133,    1,  105,   86,
  150,  153,   86,   80,  131,  156,  131,  157,  131,  158,
  133,  133,   12,  133,  161,   58,  130,   12,  130,  163,
  130,  165,  131,  153,  116,  136,  136,   51,  136,  124,
  136,   67,  166,   66,  130,  130,  270,  130,   67,  304,
   66,   66,   31,  248,  117,  121,  121,  169,  121,  153,
  121,  138,  137,  137,  184,  137,   93,  137,  153,   29,
  167,  153,  138,  138,  153,  138,  201,  138,  202,   25,
   26,   31,   27,   40,  133,   25,   26,   51,   27,  245,
  246,  153,  247,  153,   42,  104,  131,  153,  207,  153,
  153,   29,  153,  153,  153,   51,  153,  153,  130,  208,
   48,   67,   48,   66,  104,   48,   48,   48,  153,  139,
  139,   48,  139,   75,  139,  104,   48,  153,   65,  102,
   64,  102,  104,   29,  102,  102,  102,   67,   75,   66,
  102,  101,   67,  101,   66,  102,  101,  101,  101,   80,
  209,   80,  101,  137,   80,   80,   80,  101,  147,   75,
   80,   58,   67,   58,   66,   80,   58,   58,   58,  212,
   45,  128,   58,   51,  213,   51,  104,   58,   51,   51,
   51,   45,  227,  228,   51,  131,  131,  131,  131,   51,
   25,   26,   77,   27,  138,  138,  138,  138,  138,  138,
  159,  215,  131,  131,  104,  131,  120,  120,  217,  120,
  220,  120,  138,  138,  223,  138,  224,  133,  133,  133,
  133,  133,  133,  225,   87,   25,   26,   87,   27,  131,
  174,  175,  226,  181,  131,  133,  133,  104,  133,  196,
  197,  130,  130,  130,  130,  130,  130,  131,  131,  231,
  131,  198,  199,   70,  136,   50,  243,    9,  232,  130,
  130,  234,  130,  203,  204,   30,  235,  136,  136,   50,
  136,  237,   25,   26,  121,   27,  194,  238,  241,   25,
   26,  137,   27,  257,  271,   49,  242,  121,  121,   30,
  121,  138,  256,   50,  137,  137,  273,  137,   25,   26,
   79,   27,   70,  267,  138,  138,   95,  138,  274,  275,
  277,  281,  115,  293,   55,  109,  292,  294,   70,  295,
   70,  298,  102,  296,  299,   60,   61,   62,   63,  113,
   25,   26,   70,   27,  301,    5,   70,  151,  139,  302,
   35,  303,   25,   26,  120,   27,  306,  307,    4,   44,
  136,  139,  139,  152,  139,  146,   91,  171,   89,  149,
   34,  130,   25,   26,   35,   27,  214,  154,   25,   26,
  218,   27,  164,   25,   26,   35,   27,  219,  172,  176,
  139,   35,   35,   69,   57,  200,  110,  168,  250,  121,
   35,  222,   35,   25,   26,  252,   27,    4,  173,  116,
    5,  254,    6,    0,   35,    0,    7,   35,  187,    0,
    0,    8,   35,  195,    0,    0,    4,  258,  260,    5,
    0,    6,    0,    4,  263,  120,    5,    0,    6,  187,
    8,    0,    7,    0,  187,    0,  276,    8,  120,  120,
  278,  120,  221,    0,  279,    0,    0,    0,  282,  230,
    0,    0,    4,  233,    0,    5,  236,    6,    0,    0,
    4,    7,    0,    5,  283,    6,    8,   70,  284,    7,
    0,  253,  285,  255,    8,    0,  244,   35,    0,  259,
  286,    0,  261,  262,  287,  264,  265,  266,  288,  268,
  269,    4,  290,    0,    5,    4,    6,    0,    5,    0,
    6,    0,    0,    0,  280,    8,    0,  291,  297,    8,
    0,    0,    0,    0,  300,  289,    4,    4,    0,    5,
    5,    6,    6,    4,    0,    0,    5,    0,    6,    4,
    8,    8,    5,    4,    6,    0,    5,    8,    6,    4,
    0,    0,    5,    8,    6,    0,    0,    8,    0,    0,
    0,   35,  251,    8,    0,    4,    4,    0,    5,    5,
    6,    6,    4,    0,    0,    5,    0,    6,    0,    8,
    8,    0,    0,    0,    4,    0,    8,    5,    4,    6,
    0,    5,    4,    6,    0,    5,    4,    6,    8,    5,
    4,    6,    8,    5,    0,    6,    8,    0,    0,    0,
    8,    0,    4,    0,    8,    5,    4,    6,    0,    5,
    4,    6,    0,    5,    0,    6,    8,    0,    4,    0,
    8,    5,    4,    6,    8,    5,    4,    6,    0,    5,
    4,    6,    8,    5,    0,    6,    8,  126,  127,  129,
    8,    0,    0,    0,    8,    4,    4,    0,    5,    5,
    6,    6,    4,    0,    0,    5,    0,    6,    0,    8,
    8,    0,    0,  145,    0,    0,    8,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  160,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  170,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  177,  178,  180,  182,  183,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  211,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  249,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                          1,
    2,    4,   41,   59,  269,   40,   40,    9,   10,    0,
   45,   40,  277,  123,   44,   40,   45,   40,   69,   40,
   45,   41,   24,   41,   86,   28,   45,   30,    0,   59,
   41,   41,   44,   40,   96,   41,   39,    2,   44,   46,
    0,   41,   45,   46,    9,   45,   48,  262,    0,   61,
   44,   54,   41,   56,   42,   41,   45,  269,   44,   47,
    0,   41,   44,   45,   44,   68,  263,   61,   71,  266,
  267,  268,    0,   76,  125,  272,   79,   59,  274,  275,
  277,  277,  263,   40,  123,  266,   44,  268,  274,  275,
   41,  272,   95,   44,   97,  263,  277,  277,  266,  267,
  268,   59,  277,  123,  272,  123,  109,   45,   40,  277,
  113,  114,  123,  123,   46,   41,  118,   41,   44,   40,
   59,   45,  271,  272,  273,   46,   40,   41,  277,   41,
  123,   43,   46,   45,  125,   45,   41,   59,  141,   41,
   42,   43,  277,   45,  277,   47,   41,  149,   60,   44,
   62,  272,  154,  125,   43,  261,   45,   59,   60,  274,
   62,  163,   41,   59,   43,  125,   45,  277,   45,   41,
  123,  173,   44,  125,   41,   59,   43,  270,   45,  270,
   59,   60,  184,   62,  270,  125,   41,  189,   43,  123,
   45,   41,   59,  195,   41,   42,   43,  125,   45,   41,
   47,   43,  277,   45,   59,   60,   41,   62,   43,  265,
   45,  123,  215,  216,   41,   42,   43,  277,   45,  221,
   47,  123,   42,   43,  123,   45,  256,   47,  230,   45,
   59,  233,   42,   43,  236,   45,  123,   47,   59,  274,
  275,  244,  277,  277,  123,  274,  275,  277,  277,  274,
  275,  253,  277,  255,  277,  274,  123,  259,   41,  261,
  262,   45,  264,  265,  266,  277,  268,  269,  123,  123,
  261,   43,  263,   45,  274,  266,  267,  268,  280,   42,
   43,  272,   45,  277,   47,  274,  277,  289,   60,  261,
   62,  263,  274,   45,  266,  267,  268,   43,  256,   45,
  272,  261,   43,  263,   45,  277,  266,  267,  268,  261,
   41,  263,  272,   59,  266,  267,  268,  277,   59,  277,
  272,  261,   43,  263,   45,  277,  266,  267,  268,   41,
  262,  269,  272,  261,   41,  263,  274,  277,  266,  267,
  268,  262,  264,  265,  272,  257,  258,  259,  260,  277,
  274,  275,  276,  277,  256,  257,  258,  259,  260,  261,
  270,   40,  274,  275,  274,  277,   42,   43,  125,   45,
   59,   47,  274,  275,  123,  277,   59,  256,  257,  258,
  259,  260,  261,  123,   41,  274,  275,   44,  277,  256,
  264,  265,   59,  270,  261,  274,  275,  274,  277,  264,
  265,  256,  257,  258,  259,  260,  261,  274,  275,  123,
  277,  264,  265,   30,  261,   10,  125,  123,   59,  274,
  275,  123,  277,  264,  265,    4,  123,  274,  275,   24,
  277,  123,  274,  275,  261,  277,  123,  123,  123,  274,
  275,  261,  277,   59,   41,  125,  123,  274,  275,   28,
  277,  261,  123,   48,  274,  275,   41,  277,  274,  275,
   39,  277,   79,  123,  274,  275,   45,  277,   41,   41,
  265,  265,  256,  265,  125,   54,   59,   59,   95,  265,
   97,   59,  125,  265,  265,  257,  258,  259,  260,   68,
  274,  275,  109,  277,   59,    0,  113,  114,  261,   59,
    4,   59,  274,  275,  256,  277,   59,   59,    0,    7,
  256,  274,  275,  125,  277,  256,  261,  125,  261,  111,
  125,   83,  274,  275,   28,  277,  184,  119,  274,  275,
  189,  277,  135,  274,  275,   39,  277,  189,  125,  125,
  261,   45,   46,   30,   28,  125,   56,  141,  216,   76,
   54,  125,   56,  274,  275,  125,  277,  263,  150,   71,
  266,  125,  268,   -1,   68,   -1,  272,   71,  163,   -1,
   -1,  277,   76,  165,   -1,   -1,  263,  125,  125,  266,
   -1,  268,   -1,  263,  125,  261,  266,   -1,  268,  184,
  277,   -1,  272,   -1,  189,   -1,  125,  277,  274,  275,
  125,  277,  194,   -1,  125,   -1,   -1,   -1,  125,  201,
   -1,   -1,  263,  205,   -1,  266,  208,  268,   -1,   -1,
  263,  272,   -1,  266,  125,  268,  277,  244,  125,  272,
   -1,  223,  125,  225,  277,   -1,  215,  141,   -1,  231,
  125,   -1,  234,  235,  125,  237,  238,  239,  125,  241,
  242,  263,  125,   -1,  266,  263,  268,   -1,  266,   -1,
  268,   -1,   -1,   -1,  256,  277,   -1,  125,  125,  277,
   -1,   -1,   -1,   -1,  125,  267,  263,  263,   -1,  266,
  266,  268,  268,  263,   -1,   -1,  266,   -1,  268,  263,
  277,  277,  266,  263,  268,   -1,  266,  277,  268,  263,
   -1,   -1,  266,  277,  268,   -1,   -1,  277,   -1,   -1,
   -1,  215,  216,  277,   -1,  263,  263,   -1,  266,  266,
  268,  268,  263,   -1,   -1,  266,   -1,  268,   -1,  277,
  277,   -1,   -1,   -1,  263,   -1,  277,  266,  263,  268,
   -1,  266,  263,  268,   -1,  266,  263,  268,  277,  266,
  263,  268,  277,  266,   -1,  268,  277,   -1,   -1,   -1,
  277,   -1,  263,   -1,  277,  266,  263,  268,   -1,  266,
  263,  268,   -1,  266,   -1,  268,  277,   -1,  263,   -1,
  277,  266,  263,  268,  277,  266,  263,  268,   -1,  266,
  263,  268,  277,  266,   -1,  268,  277,   80,   81,   82,
  277,   -1,   -1,   -1,  277,  263,  263,   -1,  266,  266,
  268,  268,  263,   -1,   -1,  266,   -1,  268,   -1,  277,
  277,   -1,   -1,  106,   -1,   -1,  277,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,  128,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,  144,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,  157,  158,  159,  160,  161,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,  181,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,  216,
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
"assign_stmt : ID WA_ASSIGN expr error",
"assign_stmt : prefix_var WA_ASSIGN expr error",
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
"cond : expr term_simple",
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

//#line 238 "grammar.y"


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
//#line 752 "Parser.java"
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
case 33:
//#line 71 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia return");}
break;
case 34:
//#line 72 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia return");}
break;
case 43:
//#line 87 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine()  + ": sentencia de asignacion");}
break;
case 44:
//#line 88 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine()  + ": sentencia de asignacion");}
break;
case 45:
//#line 89 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
break;
case 46:
//#line 90 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine()  + ": falta de ';' en sentencia de asignacion");}
break;
case 47:
//#line 93 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(3).obj).getNumberLine() + ": sentencia de asignacion multiple");}
break;
case 48:
//#line 94 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(2).obj).getNumberLine()  + ": Error: falta de ';' en sentencia multiple_assign");}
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
{System.out.println("Linea " + ((Token)val_peek(1).obj).getNumberLine() + ": Error: falta de operador de condicion de if");}
break;
case 74:
//#line 128 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta ',' entre variables en declaracion de variables");}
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
case 97:
//#line 167 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de llamado a funcion lambda");}
break;
case 98:
//#line 168 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de llamado a funcion lambda");}
break;
case 99:
//#line 171 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 100:
//#line 172 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": sentencia de PRINT");}
break;
case 101:
//#line 173 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 102:
//#line 174 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de ';' en sentencia de PRINT");}
break;
case 103:
//#line 175 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de argumento en sentencia de PRINT");}
break;
case 104:
//#line 178 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(10).obj).getNumberLine() + ": sentencia de FOR");}
break;
case 105:
//#line 179 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": falta de ambos parentesis en condicion de FOR");}
break;
case 106:
//#line 180 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta parentesis de cierre en condicion de FOR");}
break;
case 107:
//#line 181 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta parentesis de inicio en condicion de FOR");}
break;
case 108:
//#line 182 "grammar.y"
{System.out.println("Linea " + (((Token)val_peek(1).obj).getNumberLine()+1) + ": falta cuerpo de FOR");}
break;
case 109:
//#line 183 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de identificador de variable de condicion de FOR");}
break;
case 110:
//#line 184 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de FROM en FOR");}
break;
case 111:
//#line 185 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de TO en FOR");}
break;
case 112:
//#line 186 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de primera constante en condicion de FOR");}
break;
case 113:
//#line 187 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(9).obj).getNumberLine() + ": falta de segunda constante en condicion de FOR");}
break;
case 114:
//#line 188 "grammar.y"
{System.out.println("Linea " + ((Token)val_peek(8).obj).getNumberLine() + ": falta de ambas constantes en condicion de FOR");}
break;
case 118:
//#line 198 "grammar.y"
{check_float_const_bounds( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 119:
//#line 201 "grammar.y"
{check_integer_const_bounds( ((Token)val_peek(0).obj).getLexeme(), ((Token)val_peek(0).obj).getNumberLine());}
break;
case 128:
//#line 218 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
case 131:
//#line 223 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de operador en expresion");}
break;
case 132:
//#line 224 "grammar.y"
{System.out.println("Linea " + lexer.getLineNumber() + ": Error: falta de segundo operando en expresion");}
break;
//#line 1185 "Parser.java"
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
