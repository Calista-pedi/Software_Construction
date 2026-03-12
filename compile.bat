@echo off
chcp 65001
echo ====================================
echo 编译飞机大战项目
echo ====================================

if not exist "out" mkdir out
if not exist "out\production" mkdir out\production
if not exist "out\production\AircraftWar-new" mkdir out\production\AircraftWar-new

echo 正在编译Java源文件...
javac -encoding UTF-8 -d out\production\AircraftWar-new -sourcepath src src\edu\hitsz\application\Main.java

if %errorlevel% neq 0 (
    echo 编译失败！
    pause
    exit /b 1
)

echo 正在复制资源文件...
xcopy /E /I /Y src\images out\production\AircraftWar-new\images
xcopy /E /I /Y src\videos out\production\AircraftWar-new\videos

echo ====================================
echo 编译成功！
echo ====================================
pause


