@echo off
rem Compila el codigo principal y las pruebas, y ejecuta todas las pruebas automatizadas (Windows).
chcp 65001 >nul
cd /d "%~dp0.."
if exist out rmdir /s /q out
mkdir out\main out\test
dir /s /b src\main\java\*.java > out\fuentes-main.txt
dir /s /b src\test\java\*.java > out\fuentes-test.txt
javac -encoding UTF-8 -d out\main @out\fuentes-main.txt
if errorlevel 1 exit /b 1
javac -encoding UTF-8 -cp out\main -d out\test @out\fuentes-test.txt
if errorlevel 1 exit /b 1
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out\main;out\test universidad.prototipo.pruebas.marco.EjecutorPruebas
