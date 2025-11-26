# Pasos para ejecutar compilacion de codigo

## Utilizando ejecutable (.jar):

1. Luego de haber clonado el repositorio, acceder al directorio principal de este
2. Abrir CLI
3. Ejecutar el siguiente comando: ***java -jar compilador_grupo12.jar /path/to/file.txt***

## Utilizando los archivos compilados (.class):

1. Luego de haber clonado el repositorio, acceder al directorio /build dentro del mismo (ProyectoCompiladores/build)
2. Abrir CLI
3. Ejecutar el siguiente comando: ***java Main /path/to/file.txt***


# Pasos para ejecutar archivo assembler (.asm)
Dada la generacion de codigo assembler, este se ubica en */ProyectoCompiladores/build/asmCode*
<br>**Aclaracion**: Antes de poder ejecutar el codigo, asegurese de tener instalada la version de MASM brindada por la catedra
<br>Ahora si, los pasos:
1. Abrir CLI en la ubicacion indicada anteriormente
2. Ejecutar el siguiente comando para generar el archivo .obj del programa: ***\masm32\bin\ml /c /Zd /coff program.asm***
3. Ejecutar el siguiente comando para generar el archivo .exe del programa: ***\masm32\bin\link program.obj***
4. Ejecutar el siguiente comando para ejecutar el archivo .exe: ***programa.exe***
