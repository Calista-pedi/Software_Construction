#!/bin/bash

echo "===================================="
echo "运行飞机大战游戏"
echo "===================================="

if [ ! -d "out/production/AircraftWar-new" ]; then
    echo "项目尚未编译，请先运行 ./compile.sh"
    exit 1
fi

cd out/production/AircraftWar-new
java edu.hitsz.application.Main
cd ../../..


