include \masm32\include\masm32rt.inc
includelib \masm32\lib\kernel32.lib
includelib \masm32\lib\masm32.lib
printf PROTO C : VARARG

.DATA
msg_div_zero DB "Error: division por cero", 0
msg_overflow DB "Error: overflow en operacion de multiplicacion", 0
msg_lost_info DB "Error: ha habido perdida de informacion en la conversion de una constante flotante a una constante entera", 0
_var1_main DW ?
AuxVar2 DW ?
AuxVar1 DW ?
int_const0 DW 0
AuxVar0 DW ?
fl_const0 DD 22000.0
AuxVar3 DW ?

.CODE
start:
FLD fl_const0
FLD ST(0)
FISTP AuxVar1
FILD AuxVar1
FCOM ST(1)
FSTSW AuxVar2
MOV AX, AuxVar2
SAHF
JNE error_perdida_info
MOV AX, AuxVar1
MOV AuxVar0, AX
FSTP ST(0)
CMP int_const0, 0
JE error_div_cero
MOV AX, AuxVar0
CWD
IDIV int_const0
MOV AuxVar3, AX
MOV AX, AuxVar3
MOV _var1_main, AX
INVOKE ExitProcess, 0

error_div_cero:
INVOKE StdOut, ADDR msg_div_zero
INVOKE ExitProcess, 1

error_overflow:
INVOKE StdOut, ADDR msg_overflow
INVOKE ExitProcess, 1

error_perdida_info:
INVOKE StdOut, ADDR msg_lost_info
INVOKE ExitProcess, 1

END start
