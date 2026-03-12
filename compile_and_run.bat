@echo off
chcp 65001
echo ====================================
echo 编译并运行飞机大战游戏
echo ====================================

call compile.bat
if %errorlevel% neq 0 (
    echo 编译失败，无法运行
    exit /b 1
)

echo.
echo ====================================
echo 正在启动游戏...
echo ====================================
echo.

cd out\production\AircraftWar-new
java edu.hitsz.application.Main
cd ..\..\..


