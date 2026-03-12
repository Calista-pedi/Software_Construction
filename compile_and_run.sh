#!/bin/bash

echo "===================================="
echo "编译并运行飞机大战游戏"
echo "===================================="

./compile.sh
if [ $? -ne 0 ]; then
    echo "编译失败，无法运行"
    exit 1
fi

echo ""
echo "===================================="
echo "正在启动游戏..."
echo "===================================="
echo ""

cd out/production/AircraftWar-new
java edu.hitsz.application.Main
cd ../../..


