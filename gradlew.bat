@echo off

set DIRNAME=%~dp0
if "%DIRNAME%" == "" set DIRNAME=.
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%

set JVM_OPTS=-Xmx64m -Xms64m

set CLASSPATH=%APP_HOME%\gradle\wrapper\gradle-wrapper.jar

if not defined JAVA_HOME (
	rem Fallback to developer JDK when JAVA_HOME is missing.
	set "JAVA_HOME=C:\Users\SHREYA\.jdks\jdk-17.0.16"
)

if exist "%CLASSPATH%" goto findJavaHome

if not exist "%APP_HOME%\gradle\wrapper" mkdir "%APP_HOME%\gradle\wrapper"
set WRAPPER_URL=https://repo.gradle.org/gradle/libs-releases-local/org/gradle/gradle-wrapper/8.10/gradle-wrapper-8.10.jar
powershell -NoProfile -Command "try { Invoke-WebRequest -Uri '%WRAPPER_URL%' -OutFile '%CLASSPATH%' -UseBasicParsing } catch { exit 1 }"
if not exist "%CLASSPATH%" (
	echo.
	echo ERROR: Failed to download Gradle wrapper jar. Ensure PowerShell can access %WRAPPER_URL%.
	exit /b 1
)

if defined JAVA_HOME goto findJavaHome

echo.
echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
exit /b 1

:findJavaHome
set JAVACMD=%JAVA_HOME%\bin\java.exe
if exist "%JAVACMD%" goto execute

echo.
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
exit /b 1

:execute
"%JAVACMD%" %JVM_OPTS% %GRADLE_OPTS% "-Dorg.gradle.appname=%APP_BASE_NAME%" -classpath "%CLASSPATH%" org.gradle.wrapper.GradleWrapperMain %*
