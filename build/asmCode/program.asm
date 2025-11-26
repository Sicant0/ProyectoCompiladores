include \masm32\include\masm32rt.inc
includelib \masm32\lib\kernel32.lib
includelib \masm32\lib\masm32.lib
printf PROTO C : VARARG

.DATA
msg_div_zero DB "Error: division por cero", 0
msg_overflow DB "Error: overflow en operacion de multiplicacion", 0
msg_lost_info DB "Error: ha habido perdida de informacion en la conversion de una constante flotante a una constante entera", 0
_var1_main DW ?
int_const1 DW 220
int_const0 DW 22
_ret_value_f1_main DW ?
_var2_main DW ?
AuxVar0 DW ?
_a_f1_main DW ?
_b_f1_main DW ?
buffer DB 4 DUP(?)
.CODE
start:
MOV AX, _var2_main
MOV _a_f1_main, AX
MOV AX, _var2_main
MOV _b_f1_main, AX
CALL f1_main
MOV AX, _ret_value_f1_main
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

f1_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV AX, int_const0
MOV _a_f1_main, AX
MOV AX, int_const1
MOV _b_f1_main, AX
MOV AX, _a_f1_main
MOV DX, _b_f1_main
ADD AX, DX
MOV AuxVar0, AX
MOV AX, AuxVar0
MOV _ret_value_f1_main, AX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

END start
