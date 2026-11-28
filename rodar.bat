@echo off
cd /d "%~dp0"
if not exist bin mkdir bin
dir /s /b src\*.java > fontes.txt
javac -encoding UTF-8 -d bin @fontes.txt && java -cp bin visao.Main
del fontes.txt
pause
