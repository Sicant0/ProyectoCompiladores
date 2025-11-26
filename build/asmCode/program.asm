include \masm32\include\masm32rt.inc
includelib \masm32\lib\kernel32.lib
includelib \masm32\lib\masm32.lib
printf PROTO C : VARARG

.DATA
msg_div_zero DB "Error: division por cero", 0
msg_overflow DB "Error: overflow en operacion de multiplicacion", 0
msg_lost_info DB "Error: ha habido perdida de informacion en la conversion de una constante flotante a una constante entera", 0
int_const2 DW 22
_var1_main DW ?
int_const1 DW 0
int_const0 DW 1
_ret_value_f1_main DW ?
_var2_main DW ?
AuxVar5 DW ?
AuxVar4 DW ?
AuxVar3 DW ?
AuxVar2 DW ?
AuxVar1 DW ?
AuxVar0 DW ?
fl_const0 DD -2200.0
_a_f1_main DW ?
_b_f1_main DW ?
int_const3 DW 200
buffer DB 4 DUP(?)
.CODE
start:
MOV AX, int_const1
MOV _var2_main, AX
MOV AX, int_const2
MOV _a_f1_main, AX
MOV AX, _var2_main
MOV _b_f1_main, AX
CALL f1_main
MOV AX, _b_f1_main
MOV _var2_main, AX
MOV AX, _ret_value_f1_main
MOV _a_f1_main, AX
MOV AX, _var2_main
MOV _b_f1_main, AX
CALL f1_main
MOV AX, _b_f1_main
MOV _var2_main, AX
MOV AX, _ret_value_f1_main
MOV DX, int_const3
ADD AX, DX
MOV AuxVar5, AX
MOV AX, AuxVar5
MOV _var1_main, AX
MOV AX, _var1_main
CWDE
INVOKE printf, cfm$("%d", 10), EAX
MOV AX, _var2_main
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

f1_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV AX, _b_f1_main
IMUL int_const0
JO error_overflow
JC error_overflow
MOV AuxVar0, AX
MOV AX, AuxVar0
MOV _a_f1_main, AX
FLD fl_const0
FLD ST(0)
FISTP AuxVar2
FILD AuxVar2
FCOM ST(1)
FSTSW AuxVar3
MOV AX, AuxVar3
SAHF
JNE error_perdida_info
MOV AX, AuxVar2
MOV AuxVar1, AX
FSTP ST(0)
MOV AX, AuxVar1
MOV DX, _a_f1_main
ADD AX, DX
MOV AuxVar4, AX
MOV AX, AuxVar4
MOV _b_f1_main, AX
MOV AX, _b_f1_main
MOV _ret_value_f1_main, AX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

END start
