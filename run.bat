@echo off
chcp 65001
echo ====================================
echo 运行飞机大战游戏
echo ====================================

if not exist "out\production\AircraftWar-new" (
    echo 项目尚未编译，请先运行 compile.bat
    pause
    exit /b 1
)

cd out\production\AircraftWar-new
java edu.hitsz.application.Main
cd ..\..\..

pause


