include \masm32\include\masm32rt.inc
includelib \masm32\lib\kernel32.lib
includelib \masm32\lib\masm32.lib
printf PROTO C : VARARG

.DATA
msg_div_zero DB "Error: division por cero", 0
msg_overflow DB "Error: overflow en operacion de multiplicacion", 0
msg_lost_info DB "Error: ha habido perdida de informacion en la conversion de una constante flotante a una constante entera", 0
_a_lambda0_main DW ?
_ret_value_f5_main DW ?
_b_f5_main DW ?
_ret_value_f4_main DW ?
a_f3_main_data DD ?
a_f1_main_data DD ?
_ret_value_f1_main DW ?
_a_lambda1_main DW ?
_a_lambda4_main DW ?
_ret_value_f6_main DW ?
fl_const0 DD 225.0
a_f4_main_data DD ?
fl_const1 DD -225.0
_var1_main DW ?
int_const2 DW -22
int_const1 DW 22
int_const0 DW 1
_a_lambda3_main DW ?
a_f2_main_data DD ?
_ret_value_f3_main DW ?
a_f5_main_data DD ?
AuxVar5 DW ?
AuxVar4 DW ?
a_f6_main_data DD ?
AuxVar3 DW ?
a_f2_main_pointer DD ?
AuxVar2 DW ?
_a_lambda5_main DW ?
a_f3_main_pointer DD ?
AuxVar1 DW ?
_a_lambda2_main DW ?
AuxVar0 DW ?
a_f4_main_pointer DD ?
a_f1_main_pointer DD ?
_ret_value_f2_main DW ?
a_f6_main_pointer DD ?
a_f5_main_pointer DD ?
buffer DB 4 DUP(?)
.CODE
start:
MOV a_f1_main_pointer, OFFSET lambda0_main
MOV a_f1_main_data, OFFSET int_const1
CALL f1_main
MOV AX, _ret_value_f1_main
MOV _var1_main, AX
MOV a_f2_main_pointer, OFFSET lambda1_main
MOV a_f2_main_data, OFFSET int_const2
CALL f2_main
MOV AX, _ret_value_f2_main
MOV _var1_main, AX
MOV a_f3_main_pointer, OFFSET lambda2_main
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
MOV a_f3_main_data, OFFSET AuxVar0
CALL f3_main
MOV AX, _ret_value_f3_main
MOV _var1_main, AX
MOV a_f4_main_pointer, OFFSET lambda3_main
FLD fl_const1
FLD ST(0)
FISTP AuxVar4
FILD AuxVar4
FCOM ST(1)
FSTSW AuxVar5
MOV AX, AuxVar5
SAHF
JNE error_perdida_info
MOV AX, AuxVar4
MOV AuxVar3, AX
FSTP ST(0)
MOV a_f4_main_data, OFFSET AuxVar3
CALL f4_main
MOV AX, _ret_value_f4_main
MOV _var1_main, AX
MOV AX, int_const1
MOV _b_f5_main, AX
MOV a_f5_main_pointer, OFFSET lambda4_main
MOV a_f5_main_data, OFFSET _b_f5_main
CALL f5_main
MOV AX, _ret_value_f5_main
MOV _var1_main, AX
MOV a_f6_main_pointer, OFFSET lambda5_main
MOV a_f6_main_data, OFFSET _var1_main
CALL f6_main
MOV AX, _ret_value_f6_main
MOV _var1_main, AX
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
MOV EAX, a_f1_main_data
MOV AX, [EAX]
MOV _a_lambda0_main, AX
MOV EAX, a_f1_main_pointer
CALL EAX
MOV AX, int_const0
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
MOV EAX, a_f2_main_data
MOV AX, [EAX]
MOV _a_lambda1_main, AX
MOV EAX, a_f2_main_pointer
CALL EAX
MOV AX, int_const0
MOV _ret_value_f2_main, AX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

f3_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV EAX, a_f3_main_data
MOV AX, [EAX]
MOV _a_lambda2_main, AX
MOV EAX, a_f3_main_pointer
CALL EAX
MOV AX, int_const0
MOV _ret_value_f3_main, AX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

f4_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV EAX, a_f4_main_data
MOV AX, [EAX]
MOV _a_lambda3_main, AX
MOV EAX, a_f4_main_pointer
CALL EAX
MOV AX, int_const0
MOV _ret_value_f4_main, AX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

f5_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV EAX, a_f5_main_data
MOV AX, [EAX]
MOV _a_lambda4_main, AX
MOV EAX, a_f5_main_pointer
CALL EAX
MOV AX, _b_f5_main
MOV _ret_value_f5_main, AX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

f6_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV EAX, a_f6_main_data
MOV AX, [EAX]
MOV _a_lambda5_main, AX
MOV EAX, a_f6_main_pointer
CALL EAX
MOV AX, int_const0
MOV _ret_value_f6_main, AX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

lambda0_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV AX, _a_lambda0_main
CWDE
INVOKE printf, cfm$("%d", 10), EAX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

lambda1_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV AX, _a_lambda1_main
CWDE
INVOKE printf, cfm$("%d", 10), EAX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

lambda2_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV AX, _a_lambda2_main
CWDE
INVOKE printf, cfm$("%d", 10), EAX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

lambda3_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV AX, _a_lambda3_main
CWDE
INVOKE printf, cfm$("%d", 10), EAX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

lambda4_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV AX, _a_lambda4_main
CWDE
INVOKE printf, cfm$("%d", 10), EAX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

lambda5_main:
PUSH EBP
MOV EBP, ESP
SUB ESP, 4
PUSH EDI
PUSH ESI
MOV AX, _a_lambda5_main
CWDE
INVOKE printf, cfm$("%d", 10), EAX
POP ESI
POP EDI
MOV ESP, EBP
POP EBP
RET

END start
