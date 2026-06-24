@echo off
echo Instalando fonte Inter...
copy /Y "src\fonts\Inter-Regular.ttf"  "%SystemRoot%\Fonts\" >nul
copy /Y "src\fonts\Inter-Bold.ttf"     "%SystemRoot%\Fonts\" >nul
copy /Y "src\fonts\Inter-Medium.ttf"   "%SystemRoot%\Fonts\" >nul
copy /Y "src\fonts\Inter-SemiBold.ttf" "%SystemRoot%\Fonts\" >nul
reg add "HKLM\SOFTWARE\Microsoft\Windows NT\CurrentVersion\Fonts" /v "Inter Regular (TrueType)"  /t REG_SZ /d "Inter-Regular.ttf"  /f >nul
reg add "HKLM\SOFTWARE\Microsoft\Windows NT\CurrentVersion\Fonts" /v "Inter Bold (TrueType)"     /t REG_SZ /d "Inter-Bold.ttf"     /f >nul
reg add "HKLM\SOFTWARE\Microsoft\Windows NT\CurrentVersion\Fonts" /v "Inter Medium (TrueType)"   /t REG_SZ /d "Inter-Medium.ttf"   /f >nul
reg add "HKLM\SOFTWARE\Microsoft\Windows NT\CurrentVersion\Fonts" /v "Inter SemiBold (TrueType)" /t REG_SZ /d "Inter-SemiBold.ttf" /f >nul
echo Fonte instalada com sucesso!
pause
