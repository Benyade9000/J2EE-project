@echo off
setlocal
set "DIR=%~dp0"
pushd "%DIR%"
call mvnw.cmd -q spring-boot:run
popd
