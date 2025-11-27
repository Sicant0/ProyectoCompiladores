include \masm32\include\masm32rt.inc
includelib \masm32\lib\kernel32.lib
includelib \masm32\lib\masm32.lib
printf PROTO C : VARARG

.DATA
msg_div_zero DB "Error: division por cero", 0
msg_overflow DB "Error: overflow en operacion de multiplicacion", 0
msg_lost_info DB "Error: ha habido perdida de informacion en la conversion de una constante flotante a una constante entera", 0
int_const1 DW -22
int_const0 DW 22
fl_const0 DD 2.25E-21
fl_const1 DD -22500.0
string_seq0 DB "&esto es una cadena de caracteres&", 0
Aux_Print_Float DQ ?

.CODE
start:
SUB ESP, 8
FLD fl_const0
FSTP qword ptr [esp]
INVOKE printf, cfm$("%f\n")
ADD ESP, 8
SUB ESP, 8
FLD fl_const1
FSTP qword ptr [esp]
INVOKE printf, cfm$("%f\n")
ADD ESP, 8
MOV AX, int_const0
CWDE
INVOKE printf, cfm$("%d", 10), EAX
MOV AX, int_const1
CWDE
INVOKE printf, cfm$("%d", 10), EAX
INVOKE printf, ADDR string_seq0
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
