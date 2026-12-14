@echo off
rem Runs the name sorter on Windows.
rem Usage: name-sorter [--locale language] input-file [output-file]
rem Give - as the input file to read standard input: type names.txt | name-sorter -
rem Build it first with: mvnw package
setlocal
set "JAR=%~dp0target\name-sorter.jar"

if exist "%JAR%" goto run
echo name-sorter: "%JAR%" not found; build it with "mvnw package" 1>&2
exit /b 1

:run
java -jar "%JAR%" %*
exit /b %ERRORLEVEL%
