@echo off
setlocal
cd /d "%~dp0"

set MODE=%1
if "%MODE%"=="" set MODE=--app

echo ================================================================================
echo   Day 32: Books API (MySQL, Spring Data JPA, Derived Queries, @Query ^& Flyway)
echo   Target: %MODE%
echo ================================================================================

if "%MODE%"=="--test" (
    echo Running Maven Unit ^& Integration Tests...
    call mvn test
) else if "%MODE%"=="--mysql" (
    echo Running against local MySQL 8 using profile 'mysql'...
    call mvn spring-boot:run -Dspring-boot.run.profiles=mysql
) else (
    call mvn -q compile exec:java
)

echo.
echo ================================================================================
echo                     EXECUTION COMPLETED
echo ================================================================================
endlocal
