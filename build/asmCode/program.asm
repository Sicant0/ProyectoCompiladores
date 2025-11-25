include \masm32\include\masm32rt.inc
includelib \masm32\lib\kernel32.lib
includelib \masm32\lib\masm32.lib
printf PROTO C : VARARG

.DATA
msg_div_zero DB "Error: division por cero", 0
msg_overflow DB "Error: overflow en operacion de multiplicacion", 0
msg_lost_info DB "Error: ha habido perdida de informacion en la conversion de una constante flotante a una constante entera", 0
_var1_main DW ?
int_const2 DW 24
int_const1 DW 240
int_const0 DW 22
AuxVar5 DW ?
AuxVar4 DW ?
AuxVar3 DW ?
AuxVar2 DW ?
AuxVar1 DW ?
AuxVar0 DW ?
fl_const0 DD 2.45E-29
buffer DB 4 DUP(?)
.CODE
start:
MOV AX, int_const0
MOV DX, int_const1
ADD AX, DX
MOV AuxVar0, AX
MOV AX, AuxVar0
MOV DX, int_const2
SUB AX, DX
MOV AuxVar1, AX
FLD fl_const0
FLD ST(0)
FISTP AuxVar3
FILD AuxVar3
FCOM ST(1)
FSTSW AuxVar4
MOV AX, AuxVar4
SAHF
JNE error_perdida_info
MOV AX, AuxVar3
MOV AuxVar2, AX
FSTP ST(0)
MOV AX, AuxVar1
MOV DX, AuxVar2
ADD AX, DX
MOV AuxVar5, AX
MOV AX, AuxVar5
MOV _var1_main, AX
MOV AX, _var1_main
CWDE
INVOKE printf, cfm$("%d", 10), EAX
INVOKE StdIn, addr buffer, 1
INVOKE ExitProcess, 0

error_div_cero:
INVOKE StdOut, ADDR msg_div_zero
INVOKE StdIn, addr buffer, 1
INVOKE ExitProcess, 1

error_overflow:
INVOKE StdOut, ADDR msg_overflow
INVOKE StdIn, addr buffer, 1
INVOKE ExitProcess, 1

error_perdida_info:
INVOKE StdOut, ADDR msg_lost_info
INVOKE StdIn, addr buffer, 1
INVOKE ExitProcess, 1

END start
