@echo off
setlocal

REM 设置项目路径
set PROJECT_DIR=D:\JAVA\Project1\untitled\system_analysis_design
set JAVA_HOME=D:\JAVA

REM 设置类路径
set CP=%PROJECT_DIR%\target\classes
set CP=%CP%;%PROJECT_DIR%\target\test-classes
set CP=%CP%;D:\Program Files\Eclipse\apache-maven-3.9.11\repository\com\mysql\mysql-connector-j\8.0.33\mysql-connector-j-8.0.33.jar
set CP=%CP%;D:\Program Files\Eclipse\apache-maven-3.9.11\repository\com\google\protobuf\protobuf-java\3.21.9\protobuf-java-3.21.9.jar

echo ========================================
echo Database Connection Test
echo ========================================
echo.
echo Classpath:
echo %CP%
echo.
echo ========================================
echo Running test...
echo ========================================

"%JAVA_HOME%\bin\java.exe" -cp "%CP%" com.smartaccount.test.DatabaseConnectionTest

echo.
echo ========================================
echo Test completed
echo ========================================

pause
