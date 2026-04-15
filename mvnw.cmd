@echo off
SETLOCAL

set MAVEN_PROJECTBASEDIR=%~dp0
set MAVEN_WRAPPER_HOME=%MAVEN_PROJECTBASEDIR%.mvn\wrapper
set MAVEN_WRAPPER_JAR=%MAVEN_WRAPPER_HOME%\maven-wrapper.jar
set MAVEN_WRAPPER_PROPERTIES=%MAVEN_WRAPPER_HOME%\maven-wrapper.properties

if not exist "%MAVEN_WRAPPER_JAR%" (
  echo Maven wrapper JAR não encontrado.
  exit /b 1
)

if not exist "%MAVEN_WRAPPER_PROPERTIES%" (
  echo Maven wrapper properties não encontrado.
  exit /b 1
)

java -jar "%MAVEN_WRAPPER_JAR%" "%MAVEN_WRAPPER_PROPERTIES%" %*
