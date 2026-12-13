@echo off
rem Runs the name sorter on Windows.
rem Usage: name-sorter input-file [output-file]
rem Build it first: in the NameSorterProject folder, run mvnw package
setlocal
set "JAR=%~dp0NameSorterProject\target\name-sorter.jar"

if exist "%JAR%" goto run
echo name-sorter: "%JAR%" not found; build it with "cd NameSorterProject && mvnw package" 1>&2
exit /b 1

:run
java -jar "%JAR%" %*
exit /b %ERRORLEVEL%
