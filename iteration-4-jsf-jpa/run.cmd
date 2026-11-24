@echo off
setlocal
set "DIR=%~dp0"
pushd "%DIR%"
call mvnw.cmd -q -DskipTests package
if errorlevel 1 goto :error
call mvnw.cmd -q exec:java
popd
exit /b 0
:error
popd
exit /b 1
