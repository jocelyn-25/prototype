@echo off
rem Compila el codigo principal y ejecuta la demostracion del patron Prototype (Windows).
chcp 65001 >nul
cd /d "%~dp0.."
if exist out\main rmdir /s /q out\main
mkdir out\main
dir /s /b src\main\java\*.java > out\fuentes-main.txt
javac -encoding UTF-8 -d out\main @out\fuentes-main.txt
if errorlevel 1 exit /b 1
java -Dfile.encoding=UTF-8 -Dstdout.encoding=UTF-8 -cp out\main universidad.prototipo.Demostracion
