@echo off
setlocal
set "DIR=%~dp0"
pushd "%DIR%"
if not defined JAVA_HOME (
  if exist "%ProgramFiles%\Eclipse Adoptium\jdk-17.0.21.1+2" set "JAVA_HOME=%ProgramFiles%\Eclipse Adoptium\jdk-17.0.21.1+2"
)
call mvnw.cmd -q -DskipTests compile exec:java
popd
