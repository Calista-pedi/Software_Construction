#!/bin/bash

echo "===================================="
echo "编译飞机大战项目"
echo "===================================="

# 创建输出目录
mkdir -p out/production/AircraftWar-new

echo "正在编译Java源文件..."
javac -encoding UTF-8 -d out/production/AircraftWar-new -sourcepath src src/edu/hitsz/application/Main.java

if [ $? -ne 0 ]; then
    echo "编译失败！"
    exit 1
fi

echo "正在复制资源文件..."
cp -r src/images out/production/AircraftWar-new/
cp -r src/videos out/production/AircraftWar-new/

echo "===================================="
echo "编译成功！"
echo "===================================="


