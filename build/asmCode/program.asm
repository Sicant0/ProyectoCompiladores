include \masm32\include\masm32rt.inc
includelib \masm32\lib\kernel32.lib
includelib \masm32\lib\masm32.lib
printf PROTO C : VARARG

.DATA
msg_div_zero DB "Error: division por cero", 0
msg_overflow DB "Error: overflow en operacion de multiplicacion", 0
msg_lost_info DB "Error: ha habido perdida de informacion en la conversion de una constante flotante a una constante entera", 0
int_const2 DW 10
_var1_main DW ?
_d_f1_main DW ?
int_const1 DW -10
int_const0 DW 20
_d_f1_f1_main DW ?
c_f1_f1_main_pointer DD ?
_b_f2_main DW ?
AuxVar12 DW ?
int_const12 DW -220
AuxVar13 DW ?
_a_f1_main DW ?
_a_f2_main DW ?
int_const10 DW -20
AuxVar10 DW ?
AuxVar11 DW ?
int_const11 DW -221
_b_f1_main DW ?
_ret_value_f1_main DW ?
AuxVar9 DW ?
AuxVar8 DW ?
_var2_main DW ?
AuxVar7 DW ?
AuxVar6 DW ?
AuxVar5 DW ?
_ret_value_f1_f1_main DW ?
AuxVar4 DW ?
AuxVar3 DW ?
AuxVar2 DW ?
AuxVar1 DW ?
AuxVar0 DW ?
_c_f2_main DW ?
_f_lambda0_f1_main DW ?
fl_const0 DD -2450.0
c_f1_f1_main_data DD ?
int_const9 DW 12
int_const8 DW -2
int_const7 DW 2
_ret_value_f2_main DW ?
int_const6 DW -24
int_const5 DW 220
int_const4 DW 1
int_const3 DW 0
buffer DB 4 DUP(?)
.CODE
start:
MOV AX, int_const9
MOV _var2_main, AX
MOV AX, int_const11
MOV _var1_main, AX
MOV AX, _var1_main
MOV _a_f1_main, AX
MOV AX, int_const12
MOV _b_f1_main, AX
CALL f1_main
MOV AX, _a_f1_main
MOV _var1_main, AX
MOV AX, _ret_value_f1_main
MOV _var1_main, AX
MOV AX, _var1_main
CWDE
INVOKE printf, cfm$("%d", 10), EAX
MOV AX, int_const3
MOV _b_f2_main, AX
CALL f2_main
MOV AX, _ret_value_f2_main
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

f1_f1_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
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
MOV _d_f1_f1_main, AX
MOV EAX, c_f1_f1_main_data
MOV AX, [EAX]
MOV _f_lambda0_f1_main, AX
MOV EAX, c_f1_f1_main_pointer
CALL EAX
MOV AX, _d_f1_f1_main
MOV _ret_value_f1_f1_main, AX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

lambda0_f1_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV AX, _f_lambda0_f1_main
MOV DX, int_const8
ADD AX, DX
MOV AuxVar8, AX
MOV AX, AuxVar8
MOV _f_lambda0_f1_main, AX
MOV AX, _f_lambda0_f1_main
CWDE
INVOKE printf, cfm$("%d", 10), EAX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

f1_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV AX, _a_f1_main
CMP AX, _b_f1_main
JG L52
MOV AX, int_const1
MOV _d_f1_main, AX
L20:
MOV AX, _d_f1_main
CMP AX, int_const2
JGE L49
MOV AX, _d_f1_main
CMP AX, int_const3
JG L35
MOV AX, _d_f1_main
CWDE
INVOKE printf, cfm$("%d", 10), EAX
JMP L41
L35:
MOV AX, _a_f1_main
MOV DX, _d_f1_main
ADD AX, DX
MOV AuxVar4, AX
MOV AX, AuxVar4
MOV _a_f1_main, AX
L41:
MOV AX, _d_f1_main
MOV DX, int_const4
ADD AX, DX
MOV AuxVar5, AX
MOV AX, AuxVar5
MOV _d_f1_main, AX
JMP L20
L49:
JMP L73
L52:
CMP int_const7, 0
JE error_div_cero
MOV AX, int_const6
CWD
IDIV int_const7
MOV AuxVar6, AX
MOV AX, int_const5
MOV DX, AuxVar6
ADD AX, DX
MOV AuxVar7, AX
MOV AX, AuxVar7
MOV _d_f1_f1_main, AX
MOV c_f1_f1_main_pointer, OFFSET lambda0_f1_main
MOV c_f1_f1_main_data, OFFSET _d_f1_f1_main
CALL f1_f1_main
MOV AX, _ret_value_f1_f1_main
MOV _a_f1_main, AX
L73:
MOV AX, _a_f1_main
MOV DX, _b_f1_main
ADD AX, DX
MOV AuxVar9, AX
MOV AX, AuxVar9
MOV _ret_value_f1_main, AX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

f2_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV AX, int_const3
MOV _a_f2_main, AX
L87:
MOV AX, _a_f2_main
CMP AX, int_const0
JGE L124
MOV AX, int_const10
MOV _c_f2_main, AX
L96:
MOV AX, _c_f2_main
CMP AX, int_const3
JGE L116
MOV AX, _a_f2_main
MOV DX, _c_f2_main
ADD AX, DX
MOV AuxVar10, AX
MOV AX, AuxVar10
MOV DX, _var2_main
ADD AX, DX
MOV AuxVar11, AX
MOV AX, AuxVar11
MOV _b_f2_main, AX
MOV AX, _c_f2_main
MOV DX, int_const4
ADD AX, DX
MOV AuxVar12, AX
MOV AX, AuxVar12
MOV _c_f2_main, AX
JMP L96
L116:
MOV AX, _a_f2_main
MOV DX, int_const4
ADD AX, DX
MOV AuxVar13, AX
MOV AX, AuxVar13
MOV _a_f2_main, AX
JMP L87
L124:
MOV AX, _b_f2_main
MOV _ret_value_f2_main, AX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

END start
