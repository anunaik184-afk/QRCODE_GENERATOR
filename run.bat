@echo off
set "JAVA=C:\Users\DELL\AppData\Local\Programs\Eclipse Adoptium\jdk-21.0.12.101-hotspot\bin"
"%JAVA%\javac.exe" --release 21 -cp "zxing-core.jar;zxing-javase.jar" -d build src\main\java\QRCodeGenerator.java
if errorlevel 1 goto error
"%JAVA%\java.exe" -cp "build;zxing-core.jar;zxing-javase.jar" QRCodeGenerator
goto end
:error
echo Compilation failed!
pause
:end
